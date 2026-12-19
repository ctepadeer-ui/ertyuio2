package com.petrovich.mod.entity;

import com.petrovich.mod.init.ModItems;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

public class EntitySlipper extends EntityThrowable {

    private boolean returned = false;

    public EntitySlipper(World worldIn) {
        super(worldIn);
    }

    public EntitySlipper(World worldIn, EntityLivingBase throwerIn) {
        super(worldIn, throwerIn);
    }

    @Override
    protected void onImpact(RayTraceResult result) {
        if (this.world.isRemote || returned) {
            return;
        }
        EntityLivingBase thrower = this.getThrower();
        if (result.entityHit != null && result.entityHit != thrower) {
            result.entityHit.attackEntityFrom(DamageSource.causeThrownDamage(this, thrower), 12.0F);
            this.playSound(SoundEvents.ENTITY_PLAYER_ATTACK_STRONG, 1.0F, 1.1F);
        } else {
            this.playSound(SoundEvents.BLOCK_CLOTH_HIT, 0.9F, 1.0F);
        }

        returnToOwner(thrower);
        returned = true;
        this.setDead();
    }

    private void returnToOwner(EntityLivingBase thrower) {
        ItemStack slipper = new ItemStack(ModItems.PETROVICH_SLIPPER);
        if (thrower instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) thrower;
            if (!player.capabilities.isCreativeMode) {
                if (!player.inventory.addItemStackToInventory(slipper)) {
                    EntityItem drop = new EntityItem(this.world, player.posX, player.posY + 0.5D, player.posZ, slipper);
                    drop.setNoPickupDelay();
                    this.world.spawnEntity(drop);
                }
            }
        } else {
            EntityItem drop = new EntityItem(this.world, this.posX, this.posY, this.posZ, slipper);
            this.world.spawnEntity(drop);
        }
    }
}
