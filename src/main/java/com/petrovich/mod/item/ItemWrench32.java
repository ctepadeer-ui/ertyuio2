package com.petrovich.mod.item;

import com.petrovich.mod.Reference;
import com.petrovich.mod.UnclePetrovichMod;
import com.petrovich.mod.init.ModItems;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.potion.PotionEffect;

public class ItemWrench32 extends ItemSword {

    public ItemWrench32() {
        super(ModItems.WRENCH_MATERIAL);
        this.setTranslationKey(Reference.MOD_ID + ".wrench_32");
        this.setRegistryName("wrench_32");
        this.setCreativeTab(UnclePetrovichMod.TAB);
        ModItems.ITEMS.add(this);
    }

    @Override
    public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
        target.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, 40, 9));
        target.addPotionEffect(new PotionEffect(MobEffects.WEAKNESS, 40, 0));
        return super.hitEntity(stack, target, attacker);
    }
}
