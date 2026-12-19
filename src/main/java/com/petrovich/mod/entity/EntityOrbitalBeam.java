package com.petrovich.mod.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import java.util.List;

public class EntityOrbitalBeam extends Entity {

    public static final int TARGETING_TICKS = 60; // 3 seconds targeting reticle
    public static final int FIRING_TICKS = 60;    // 3 seconds orbital beam
    public static final int TOTAL_TICKS = TARGETING_TICKS + FIRING_TICKS;

    private static final DataParameter<Integer> TIMER = EntityDataManager.createKey(EntityOrbitalBeam.class, DataSerializers.VARINT);

    public EntityOrbitalBeam(World worldIn) {
        super(worldIn);
        this.setSize(1.0F, 1.0F);
        this.noClip = true;
        this.ignoreFrustumCheck = true;
    }

    public EntityOrbitalBeam(World worldIn, double x, double y, double z) {
        this(worldIn);
        this.setPosition(x, y, z);
    }

    @Override
    protected void entityInit() {
        this.dataManager.register(TIMER, 0);
    }

    public int getTimer() {
        return this.dataManager.get(TIMER);
    }

    public boolean isFiring() {
        return getTimer() >= TARGETING_TICKS;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        int t = getTimer() + 1;
        this.dataManager.set(TIMER, t);

        if (this.world.isRemote) {
            return;
        }

        WorldServer ws = (WorldServer) this.world;

        if (t < TARGETING_TICKS) {
            // Shrinking red holographic reticle circle on the ground
            float progress = (float) t / (float) TARGETING_TICKS;
            double radius = 6.0D * (1.0D - progress * 0.8D);
            for (int i = 0; i < 24; i++) {
                double angle = (Math.PI * 2.0D / 24.0D) * i;
                double px = this.posX + Math.cos(angle) * radius;
                double pz = this.posZ + Math.sin(angle) * radius;
                ws.spawnParticle(EnumParticleTypes.REDSTONE, px, this.posY + 0.15D, pz, 0, 1.0D, 0.0D, 0.0D, 1.0D);
            }
            if (t == 1 || t == 20 || t == 40) {
                this.world.playSound(null, this.posX, this.posY, this.posZ,
                        SoundEvents.ENTITY_GUARDIAN_ATTACK, SoundCategory.PLAYERS, 2.5F, 0.5F + progress);
            }
        } else if (t <= TOTAL_TICKS) {
            int fireTick = t - TARGETING_TICKS;
            if (fireTick == 0) {
                this.world.playSound(null, this.posX, this.posY, this.posZ,
                        SoundEvents.ENTITY_ENDERDRAGON_GROWL, SoundCategory.PLAYERS, 3.0F, 0.5F);
            }

            // Carve deep crater up to 15 blocks deep and 10 wide (radius 5) without destroying drops
            if (fireTick % 10 == 0) {
                int depth = Math.min(15, (fireTick / 10 + 1) * 3);
                double expY = Math.max(2.0D, this.posY - depth + 2.0D);
                this.world.createExplosion(this, this.posX, expY, this.posZ, 5.2F, true);
            }

            // 150 pure armor-bypassing damage per second (7.5 dmg per tick)
            AxisAlignedBB dmgBox = new AxisAlignedBB(
                    this.posX - 5.5D, Math.max(0.0D, this.posY - 16.0D), this.posZ - 5.5D,
                    this.posX + 5.5D, 255.0D, this.posZ + 5.5D
            );
            List<EntityLivingBase> victims = this.world.getEntitiesWithinAABB(EntityLivingBase.class, dmgBox);
            DamageSource orbitalDamage = new DamageSource("orbital_beam").setDamageBypassesArmor().setDamageIsAbsolute();
            for (EntityLivingBase victim : victims) {
                if (!(victim instanceof EntityPlayer && ((EntityPlayer) victim).capabilities.isCreativeMode)) {
                    victim.attackEntityFrom(orbitalDamage, 7.5F);
                    victim.setFire(5);
                }
            }

            // Fire & smoke particles
            ws.spawnParticle(EnumParticleTypes.FLAME, this.posX, this.posY + 1.0D, this.posZ, 16, 2.5D, 1.5D, 2.5D, 0.08D);
            ws.spawnParticle(EnumParticleTypes.SMOKE_LARGE, this.posX, this.posY + 2.0D, this.posZ, 12, 3.0D, 3.0D, 3.0D, 0.06D);
        } else {
            this.setDead();
        }
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound compound) {
        this.dataManager.set(TIMER, compound.getInteger("Timer"));
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound compound) {
        compound.setInteger("Timer", getTimer());
    }
}
