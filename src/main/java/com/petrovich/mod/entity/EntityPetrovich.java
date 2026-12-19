package com.petrovich.mod.entity;

import com.petrovich.mod.init.ModItems;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.BossInfo;
import net.minecraft.world.BossInfoServer;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import java.util.List;

public class EntityPetrovich extends EntityMob {

    private final BossInfoServer bossInfo = new BossInfoServer(
            this.getDisplayName(),
            BossInfo.Color.PURPLE,
            BossInfo.Overlay.PROGRESS
    );

    private int bottleCooldown = 60;
    private int auraCooldown = 100;
    private int minionCooldown = 160;
    private int teleportCooldown = 120;
    private boolean phase2Announced = false;
    private boolean phase3Announced = false;

    public EntityPetrovich(World worldIn) {
        super(worldIn);
        this.setSize(0.8F, 2.0F);
        this.experienceValue = 150;
        this.isImmuneToFire = true;
    }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(2, new EntityAIAttackMelee(this, 1.15D, false));
        this.tasks.addTask(5, new EntityAIMoveTowardsRestriction(this, 1.0D));
        this.tasks.addTask(7, new EntityAIWanderAvoidWater(this, 0.9D));
        this.tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 16.0F));
        this.tasks.addTask(8, new EntityAILookIdle(this));

        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, true));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget<>(this, EntityPlayer.class, true));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(500.0D);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.32D);
        this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(12.0D);
        this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(40.0D);
        this.getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).setBaseValue(0.65D);
    }

    @Override
    public boolean isNonBoss() {
        return false;
    }

    @Override
    public void addTrackingPlayer(EntityPlayerMP player) {
        super.addTrackingPlayer(player);
        this.bossInfo.addPlayer(player);
    }

    @Override
    public void removeTrackingPlayer(EntityPlayerMP player) {
        super.removeTrackingPlayer(player);
        this.bossInfo.removePlayer(player);
    }

    @Override
    protected void updateAITasks() {
        super.updateAITasks();
        this.bossInfo.setPercent(this.getHealth() / this.getMaxHealth());
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.world.isRemote || !this.isEntityAlive()) {
            return;
        }

        float healthRatio = this.getHealth() / this.getMaxHealth();
        EntityLivingBase target = this.getAttackTarget();

        if (healthRatio > 0.5F) {
            if (target != null && --bottleCooldown <= 0) {
                throwEmptyBottle(target);
                bottleCooldown = 70 + this.rand.nextInt(40);
            }
        } else if (healthRatio > 0.2F) {
            if (!phase2Announced) {
                phase2Announced = true;
                announce("message.unclepetrovich.boss_phase2");
                spawnMinions();
            }
            if (--auraCooldown <= 0) {
                triggerHangoverAura();
                auraCooldown = 100;
            }
            if (--minionCooldown <= 0) {
                spawnMinions();
                minionCooldown = 260;
            }
        } else {
            if (!phase3Announced) {
                phase3Announced = true;
                announce("message.unclepetrovich.boss_phase3");
            }
            if (target != null && --teleportCooldown <= 0) {
                teleportAndStrike(target);
                teleportCooldown = 120;
            }
        }
    }

    private void throwEmptyBottle(EntityLivingBase target) {
        EntityEmptyBottle bottle = new EntityEmptyBottle(this.world, this);
        double dX = target.posX - this.posX;
        double dY = target.posY + target.getEyeHeight() - 1.1D - bottle.posY;
        double dZ = target.posZ - this.posZ;
        double dist = Math.sqrt(dX * dX + dZ * dZ);
        bottle.shoot(dX, dY + dist * 0.2D, dZ, 1.35F, 4.0F);
        this.playSound(SoundEvents.ENTITY_SNOWBALL_THROW, 1.0F, 0.7F);
        this.world.spawnEntity(bottle);
    }

    private void triggerHangoverAura() {
        double radius = 5.0D;
        AxisAlignedBB box = this.getEntityBoundingBox().grow(radius);
        List<EntityPlayer> players = this.world.getEntitiesWithinAABB(EntityPlayer.class, box);
        for (EntityPlayer p : players) {
            double dx = p.posX - this.posX;
            double dz = p.posZ - this.posZ;
            double len = Math.max(0.1D, Math.sqrt(dx * dx + dz * dz));
            p.addVelocity((dx / len) * 1.4D, 0.5D, (dz / len) * 1.4D);
            p.velocityChanged = true;
            p.setFire(4);
        }
        if (this.world instanceof WorldServer) {
            WorldServer ws = (WorldServer) this.world;
            ws.spawnParticle(EnumParticleTypes.FLAME, this.posX, this.posY + 1.0D, this.posZ, 30, 1.8D, 0.5D, 1.8D, 0.08D);
            ws.spawnParticle(EnumParticleTypes.SPELL_MOB, this.posX, this.posY + 1.0D, this.posZ, 20, 1.5D, 0.5D, 1.5D, 0.05D);
        }
        this.playSound(SoundEvents.ENTITY_BLAZE_SHOOT, 1.2F, 0.6F);
    }

    private void spawnMinions() {
        int count = 2 + this.rand.nextInt(2);
        for (int i = 0; i < count; i++) {
            EntitySkeleton minion = new EntitySkeleton(this.world);
            double offsetX = (this.rand.nextDouble() - 0.5D) * 4.0D;
            double offsetZ = (this.rand.nextDouble() - 0.5D) * 4.0D;
            minion.setLocationAndAngles(this.posX + offsetX, this.posY, this.posZ + offsetZ, this.rand.nextFloat() * 360.0F, 0.0F);
            minion.setItemStackToSlot(EntityEquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
            minion.setItemStackToSlot(EntityEquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
            minion.setDropChance(EntityEquipmentSlot.HEAD, 0.0F);
            this.world.spawnEntity(minion);
        }
    }

    private void teleportAndStrike(EntityLivingBase target) {
        double strikeX = target.posX;
        double strikeY = target.posY;
        double strikeZ = target.posZ;

        double lookX = -Math.sin(Math.toRadians(target.rotationYaw));
        double lookZ = Math.cos(Math.toRadians(target.rotationYaw));
        double newX = strikeX - lookX * 2.5D;
        double newZ = strikeZ - lookZ * 2.5D;
        BlockPos safePos = new BlockPos(newX, strikeY, newZ);

        if (this.world instanceof WorldServer) {
            ((WorldServer) this.world).spawnParticle(EnumParticleTypes.PORTAL, this.posX, this.posY + 1.0D, this.posZ, 30, 0.5D, 1.0D, 0.5D, 0.2D);
        }

        this.setPositionAndUpdate(safePos.getX() + 0.5D, safePos.getY(), safePos.getZ() + 0.5D);
        this.playSound(SoundEvents.ENTITY_ENDERMEN_TELEPORT, 1.2F, 0.8F);

        EntityLightningBolt bolt = new EntityLightningBolt(this.world, strikeX, strikeY, strikeZ, false);
        this.world.addWeatherEffect(bolt);
    }

    private void announce(String langKey) {
        for (EntityPlayer p : this.world.playerEntities) {
            if (p.getDistanceSq(this) < 64 * 64) {
                p.sendMessage(new TextComponentTranslation(langKey));
            }
        }
    }

    @Override
    protected void dropFewItems(boolean wasRecentlyHit, int lootingModifier) {
        this.dropItem(ModItems.CHEKUSHKA_BASIC, 1);
        int bolts = 2 + this.rand.nextInt(3);
        this.dropItem(ModItems.METAL_BOLT, bolts);
        this.dropItem(ModItems.GARAGE_HEART, 1);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        compound.setBoolean("Phase2Announced", phase2Announced);
        compound.setBoolean("Phase3Announced", phase3Announced);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        phase2Announced = compound.getBoolean("Phase2Announced");
        phase3Announced = compound.getBoolean("Phase3Announced");
        if (this.hasCustomName()) {
            this.bossInfo.setName(this.getDisplayName());
        }
    }

    @Override
    public void setCustomNameTag(String name) {
        super.setCustomNameTag(name);
        this.bossInfo.setName(this.getDisplayName());
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_VILLAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
        return SoundEvents.ENTITY_IRONGOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_WITHER_DEATH;
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }
}
