package com.petrovich.mod.item;

import com.petrovich.mod.Reference;
import com.petrovich.mod.UnclePetrovichMod;
import com.petrovich.mod.init.ModItems;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

public class ItemChekushkaBasic extends Item {

    public ItemChekushkaBasic() {
        this.setTranslationKey(Reference.MOD_ID + ".chekushka_basic");
        this.setRegistryName("chekushka_basic");
        this.setCreativeTab(UnclePetrovichMod.TAB);
        this.setMaxStackSize(1);
        this.setMaxDamage(3);
        ModItems.ITEMS.add(this);
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.DRINK;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 32;
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World worldIn, EntityPlayer playerIn, EnumHand handIn) {
        playerIn.setActiveHand(handIn);
        return new ActionResult<>(EnumActionResult.SUCCESS, playerIn.getHeldItem(handIn));
    }

    @Override
    public ItemStack onItemUseFinish(ItemStack stack, World worldIn, EntityLivingBase entityLiving) {
        if (!worldIn.isRemote) {
            entityLiving.addPotionEffect(new PotionEffect(MobEffects.STRENGTH, 600, 3));
            entityLiving.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE, 600, 1));
            entityLiving.addPotionEffect(new PotionEffect(MobEffects.SPEED, 600, 1));
            entityLiving.addPotionEffect(new PotionEffect(MobEffects.NAUSEA, 200, 0));
            worldIn.playSound(null, entityLiving.posX, entityLiving.posY, entityLiving.posZ,
                    SoundEvents.ENTITY_PLAYER_BURP, entityLiving.getSoundCategory(), 0.8F, 0.9F);
        }
        if (entityLiving instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) entityLiving;
            if (!player.capabilities.isCreativeMode) {
                stack.damageItem(1, player);
            }
        }
        return stack;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        int left = stack.getMaxDamage() - stack.getItemDamage();
        tooltip.add(I18n.format("tooltip.unclepetrovich.chekushka_basic", left, stack.getMaxDamage()));
    }
}
