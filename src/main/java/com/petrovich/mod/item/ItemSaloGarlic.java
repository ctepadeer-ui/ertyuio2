package com.petrovich.mod.item;

import com.petrovich.mod.Reference;
import com.petrovich.mod.UnclePetrovichMod;
import com.petrovich.mod.init.ModItems;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

public class ItemSaloGarlic extends ItemFood {

    public ItemSaloGarlic() {
        super(8, 0.9F, false);
        this.setTranslationKey(Reference.MOD_ID + ".salo_garlic");
        this.setRegistryName("salo_garlic");
        this.setCreativeTab(UnclePetrovichMod.TAB);
        this.setAlwaysEdible();
        ModItems.ITEMS.add(this);
    }

    @Override
    protected void onFoodEaten(ItemStack stack, World worldIn, EntityPlayer player) {
        super.onFoodEaten(stack, worldIn, player);
        if (!worldIn.isRemote) {
            player.addPotionEffect(new PotionEffect(MobEffects.ABSORPTION, 2400, 1));
        }
    }
}
