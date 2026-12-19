package com.petrovich.mod.item;

import com.petrovich.mod.Reference;
import com.petrovich.mod.UnclePetrovichMod;
import com.petrovich.mod.init.ModItems;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

public class ItemChekushkaUpgraded extends Item {

    public ItemChekushkaUpgraded() {
        this.setTranslationKey(Reference.MOD_ID + ".chekushka_upgraded");
        this.setRegistryName("chekushka_upgraded");
        this.setCreativeTab(UnclePetrovichMod.TAB);
        this.setMaxStackSize(1);
        ModItems.ITEMS.add(this);
    }

    @Override
    public void onUpdate(ItemStack stack, World worldIn, Entity entityIn, int itemSlot, boolean isSelected) {
        if (!worldIn.isRemote && entityIn instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) entityIn;
            if (player.isPotionActive(MobEffects.POISON)) {
                player.removePotionEffect(MobEffects.POISON);
            }
            if (player.isBurning()) {
                player.extinguish();
            }
        }
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World worldIn, EntityPlayer playerIn, EnumHand handIn) {
        ItemStack stack = playerIn.getHeldItem(handIn);
        if (!worldIn.isRemote) {
            double radius = 8.0D;
            AxisAlignedBB box = playerIn.getEntityBoundingBox().grow(radius);
            List<EntityLivingBase> entities = worldIn.getEntitiesWithinAABB(EntityLivingBase.class, box);
            for (EntityLivingBase entity : entities) {
                if (entity != playerIn && entity instanceof IMob) {
                    double dx = entity.posX - playerIn.posX;
                    double dz = entity.posZ - playerIn.posZ;
                    double dist = Math.max(0.1D, Math.sqrt(dx * dx + dz * dz));
                    entity.addVelocity((dx / dist) * 1.8D, 0.6D, (dz / dist) * 1.8D);
                    entity.velocityChanged = true;
                    entity.attackEntityFrom(DamageSource.causePlayerDamage(playerIn), 15.0F);
                }
            }
            if (worldIn instanceof WorldServer) {
                WorldServer ws = (WorldServer) worldIn;
                for (int i = 0; i < 36; i++) {
                    double angle = Math.toRadians(i * 10);
                    double px = playerIn.posX + Math.cos(angle) * 3.0D;
                    double pz = playerIn.posZ + Math.sin(angle) * 3.0D;
                    ws.spawnParticle(EnumParticleTypes.EXPLOSION_NORMAL, px, playerIn.posY + 0.8D, pz, 2,
                            Math.cos(angle) * 0.4D, 0.05D, Math.sin(angle) * 0.4D, 0.1D);
                }
            }
            worldIn.playSound(null, playerIn.posX, playerIn.posY, playerIn.posZ,
                    SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 1.0F, 1.3F);
            playerIn.getCooldownTracker().setCooldown(this, 160);
        }
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        tooltip.add(I18n.format("tooltip.unclepetrovich.chekushka_upgraded"));
    }
}
