package com.petrovich.mod.entity;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public class EntityEmptyBottle extends EntityThrowable {

    public EntityEmptyBottle(World worldIn) {
        super(worldIn);
    }

    public EntityEmptyBottle(World worldIn, EntityLivingBase throwerIn) {
        super(worldIn, throwerIn);
    }

    @Override
    protected void onImpact(RayTraceResult result) {
        if (!this.world.isRemote) {
            if (result.entityHit instanceof EntityLivingBase) {
                EntityLivingBase hit = (EntityLivingBase) result.entityHit;
                hit.attackEntityFrom(DamageSource.causeThrownDamage(this, this.getThrower()), 5.0F);
                hit.addPotionEffect(new PotionEffect(MobEffects.NAUSEA, 80, 1));
                hit.addPotionEffect(new PotionEffect(MobEffects.BLINDNESS, 80, 0));
            }
            if (this.world instanceof WorldServer) {
                ((WorldServer) this.world).spawnParticle(EnumParticleTypes.CRIT, this.posX, this.posY, this.posZ, 12, 0.2D, 0.2D, 0.2D, 0.1D);
            }
            this.playSound(SoundEvents.BLOCK_GLASS_BREAK, 1.0F, 1.0F);
            this.setDead();
        }
    }
}
