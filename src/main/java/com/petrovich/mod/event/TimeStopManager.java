package com.petrovich.mod.event;

import com.petrovich.mod.network.ModPacketHandler;
import com.petrovich.mod.network.PacketTimeStopSync;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;

import java.util.*;

public class TimeStopManager {
    public static final TimeStopManager INSTANCE = new TimeStopManager();

    private final List<TimeStopZone> activeZones = new ArrayList<>();
    private final Map<UUID, Float> stasisDamage = new HashMap<>();

    public void activate(World world, EntityPlayer owner, double radius, int durationTicks) {
        if (world.isRemote) {
            return;
        }
        TimeStopZone zone = new TimeStopZone(world.provider.getDimension(), owner.getUniqueID(),
                owner.posX, owner.posY, owner.posZ, radius, durationTicks);

        AxisAlignedBB box = owner.getEntityBoundingBox().grow(radius);
        List<Entity> entities = world.getEntitiesWithinAABBExcludingEntity(owner, box);
        for (Entity entity : entities) {
            if (entity instanceof EntityPlayer && entity.getUniqueID().equals(owner.getUniqueID())) {
                continue;
            }
            SavedEntityState state = new SavedEntityState(entity);
            zone.frozenEntities.put(entity.getUniqueID(), state);
            freezeEntity(entity);
        }
        activeZones.add(zone);

        ModPacketHandler.INSTANCE.sendToAllAround(
                new PacketTimeStopSync(true, owner.posX, owner.posY, owner.posZ, (float) radius, durationTicks),
                new NetworkRegistry.TargetPoint(world.provider.getDimension(), owner.posX, owner.posY, owner.posZ, 96.0D)
        );
        owner.sendMessage(new TextComponentTranslation("message.unclepetrovich.timestop_start"));
    }

    public boolean isEntityFrozen(Entity entity) {
        UUID id = entity.getUniqueID();
        for (TimeStopZone zone : activeZones) {
            if (zone.frozenEntities.containsKey(id)) {
                return true;
            }
        }
        return false;
    }

    public void addStasisDamage(Entity entity, float amount) {
        UUID id = entity.getUniqueID();
        stasisDamage.put(id, stasisDamage.getOrDefault(id, 0.0F) + amount);
    }

    private void freezeEntity(Entity entity) {
        entity.motionX = 0;
        entity.motionY = 0;
        entity.motionZ = 0;
        entity.velocityChanged = true;
        entity.setNoGravity(true);
        if (entity instanceof EntityLiving) {
            ((EntityLiving) entity).setNoAI(true);
        }
    }

    private void unfreezeEntity(World world, Entity entity, SavedEntityState state, EntityPlayer owner) {
        entity.setNoGravity(state.noGravity);
        if (entity instanceof EntityLiving) {
            ((EntityLiving) entity).setNoAI(state.noAI);
        }
        entity.motionX = state.motionX;
        entity.motionY = state.motionY;
        entity.motionZ = state.motionZ;
        entity.velocityChanged = true;

        Float accumulated = stasisDamage.remove(entity.getUniqueID());
        if (accumulated != null && accumulated > 0.0F && entity instanceof EntityLivingBase && entity.isEntityAlive()) {
            DamageSource src = (owner != null) ? DamageSource.causePlayerDamage(owner) : DamageSource.MAGIC;
            entity.attackEntityFrom(src, accumulated);
            // Massive knockback burst
            double kx = (owner != null) ? (entity.posX - owner.posX) : 0.5D;
            double kz = (owner != null) ? (entity.posZ - owner.posZ) : 0.5D;
            double len = Math.max(0.1D, Math.sqrt(kx * kx + kz * kz));
            entity.addVelocity((kx / len) * 1.6D, 0.7D, (kz / len) * 1.6D);
            entity.velocityChanged = true;
            if (world instanceof WorldServer) {
                ((WorldServer) world).spawnParticle(EnumParticleTypes.EXPLOSION_LARGE,
                        entity.posX, entity.posY + entity.height * 0.5D, entity.posZ, 3, 0.3D, 0.3D, 0.3D, 0.05D);
            }
        }
    }

    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.world.isRemote || activeZones.isEmpty()) {
            return;
        }
        World world = event.world;
        int dim = world.provider.getDimension();
        Iterator<TimeStopZone> it = activeZones.iterator();
        while (it.hasNext()) {
            TimeStopZone zone = it.next();
            if (zone.dimension != dim) {
                continue;
            }
            zone.ticksRemaining--;
            EntityPlayer owner = world.getPlayerEntityByUUID(zone.ownerUUID);

            // Also freeze newly spawned projectiles (e.g., arrows shot by the owner during time stop)
            AxisAlignedBB box = new AxisAlignedBB(
                    zone.originX - zone.radius, zone.originY - zone.radius, zone.originZ - zone.radius,
                    zone.originX + zone.radius, zone.originY + zone.radius, zone.originZ + zone.radius
            );
            for (Entity nearby : world.getEntitiesWithinAABB(Entity.class, box)) {
                if ((nearby instanceof IProjectile || nearby instanceof EntityFireball)
                        && !zone.frozenEntities.containsKey(nearby.getUniqueID())) {
                    double distSq = owner != null ? nearby.getDistanceSq(owner) : 100.0D;
                    if (distSq > 4.0D) {
                        zone.frozenEntities.put(nearby.getUniqueID(), new SavedEntityState(nearby));
                        freezeEntity(nearby);
                    }
                }
            }

            if (zone.ticksRemaining <= 0) {
                // Clear zone first so unfreeze damage isn't re-intercepted as stasis
                Map<UUID, SavedEntityState> toRelease = new HashMap<>(zone.frozenEntities);
                it.remove();

                for (Map.Entry<UUID, SavedEntityState> entry : toRelease.entrySet()) {
                    Entity entity = findEntityByUUID(world, entry.getKey());
                    if (entity != null) {
                        unfreezeEntity(world, entity, entry.getValue(), owner);
                    } else {
                        stasisDamage.remove(entry.getKey());
                    }
                }
                world.playSound(null, zone.originX, zone.originY, zone.originZ,
                        SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 1.2F, 0.7F);
                ModPacketHandler.INSTANCE.sendToAllAround(
                        new PacketTimeStopSync(false, zone.originX, zone.originY, zone.originZ, (float) zone.radius, 0),
                        new NetworkRegistry.TargetPoint(dim, zone.originX, zone.originY, zone.originZ, 96.0D)
                );
                if (owner != null) {
                    owner.sendMessage(new TextComponentTranslation("message.unclepetrovich.timestop_end"));
                }
            } else {
                for (Map.Entry<UUID, SavedEntityState> entry : zone.frozenEntities.entrySet()) {
                    Entity entity = findEntityByUUID(world, entry.getKey());
                    if (entity != null && entity.isEntityAlive()) {
                        SavedEntityState s = entry.getValue();
                        entity.motionX = 0;
                        entity.motionY = 0;
                        entity.motionZ = 0;
                        entity.posX = s.posX;
                        entity.posY = s.posY;
                        entity.posZ = s.posZ;
                        entity.prevPosX = s.posX;
                        entity.prevPosY = s.posY;
                        entity.prevPosZ = s.posZ;
                        entity.rotationYaw = s.yaw;
                        entity.prevRotationYaw = s.yaw;
                        entity.rotationPitch = s.pitch;
                        entity.prevRotationPitch = s.pitch;
                        entity.velocityChanged = true;
                    }
                }
                if (zone.ticksRemaining % 8 == 0 && world instanceof WorldServer) {
                    ((WorldServer) world).spawnParticle(EnumParticleTypes.CRIT_MAGIC,
                            zone.originX, zone.originY + 1.0D, zone.originZ, 12, zone.radius * 0.35D, 2.0D, zone.radius * 0.35D, 0.02D);
                }
            }
        }
    }

    private Entity findEntityByUUID(World world, UUID uuid) {
        for (Entity entity : world.loadedEntityList) {
            if (entity.getUniqueID().equals(uuid)) {
                return entity;
            }
        }
        return null;
    }

    public void clearAll() {
        activeZones.clear();
        stasisDamage.clear();
    }

    private static class TimeStopZone {
        final int dimension;
        final UUID ownerUUID;
        final double originX, originY, originZ;
        final double radius;
        int ticksRemaining;
        final Map<UUID, SavedEntityState> frozenEntities = new HashMap<>();

        TimeStopZone(int dimension, UUID ownerUUID, double x, double y, double z, double radius, int ticksRemaining) {
            this.dimension = dimension;
            this.ownerUUID = ownerUUID;
            this.originX = x;
            this.originY = y;
            this.originZ = z;
            this.radius = radius;
            this.ticksRemaining = ticksRemaining;
        }
    }

    private static class SavedEntityState {
        final double posX, posY, posZ;
        final float yaw, pitch;
        final double motionX, motionY, motionZ;
        final boolean noGravity;
        final boolean noAI;

        SavedEntityState(Entity entity) {
            this.posX = entity.posX;
            this.posY = entity.posY;
            this.posZ = entity.posZ;
            this.yaw = entity.rotationYaw;
            this.pitch = entity.rotationPitch;
            this.motionX = entity.motionX;
            this.motionY = entity.motionY;
            this.motionZ = entity.motionZ;
            this.noGravity = entity.hasNoGravity();
            this.noAI = (entity instanceof EntityLiving) && ((EntityLiving) entity).isAIDisabled();
        }
    }
}
