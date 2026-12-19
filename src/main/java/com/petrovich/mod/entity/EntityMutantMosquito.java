package com.petrovich.mod.entity;

import com.petrovich.mod.init.ModItems;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.World;

public class EntityMutantMosquito extends EntityMob {

    public EntityMutantMosquito(World worldIn) {
        super(worldIn);
        this.setSize(0.7F, 0.7F);
        this.experienceValue = 12;
        this.setNoGravity(true);
    }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(1, new EntityAIAttackMelee(this, 1.35D, true));
        this.tasks.addTask(5, new EntityAIWanderAvoidWater(this, 1.0D));
        this.tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 16.0F));
        this.tasks.addTask(7, new EntityAILookIdle(this));

        this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        this.targetTasks.addTask(2, new EntityAINearestAttackableTarget<>(this, EntityPlayer.class, true));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(24.0D);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.42D);
        this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(5.0D);
        this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(28.0D);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (!this.world.isRemote && this.isEntityAlive()) {
            EntityLivingBase target = this.getAttackTarget();
            if (target != null) {
                double dx = target.posX - this.posX;
                double dy = (target.posY + target.getEyeHeight() * 0.7D) - this.posY;
                double dz = target.posZ - this.posZ;
                double dist = Math.max(0.1D, Math.sqrt(dx * dx + dy * dy + dz * dz));
                this.motionX += (dx / dist) * 0.04D;
                this.motionY += (dy / dist) * 0.04D;
                this.motionZ += (dz / dist) * 0.04D;
                double speed = Math.sqrt(motionX * motionX + motionY * motionY + motionZ * motionZ);
                if (speed > 0.36D) {
                    this.motionX = (this.motionX / speed) * 0.36D;
                    this.motionY = (this.motionY / speed) * 0.36D;
                    this.motionZ = (this.motionZ / speed) * 0.36D;
                }
            } else {
                this.motionY *= 0.85D;
                this.motionY += Math.sin(this.ticksExisted * 0.15D) * 0.02D;
            }
        }
    }

    @Override
    public boolean attackEntityAsMob(Entity entityIn) {
        boolean hit = super.attackEntityAsMob(entityIn);
        if (hit && !this.world.isRemote) {
            this.heal(4.0F); // Lifesteal
            this.playSound(SoundEvents.ENTITY_GENERIC_DRINK, 0.8F, 1.8F);
        }
        return hit;
    }

    @Override
    public void fall(float distance, float damageMultiplier) {
    }

    @Override
    protected void dropFewItems(boolean wasRecentlyHit, int lootingModifier) {
        this.dropItem(ModItems.METAL_BOLT, 1 + this.rand.nextInt(2));
        if (this.rand.nextFloat() < 0.5F) {
            this.dropItem(Items.SPIDER_EYE, 1);
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_BAT_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
        return SoundEvents.ENTITY_SPIDER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_SPIDER_DEATH;
    }
}
