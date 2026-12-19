package com.petrovich.mod.item;

import com.petrovich.mod.Reference;
import com.petrovich.mod.UnclePetrovichMod;
import com.petrovich.mod.init.ModItems;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

public class ItemPickledCucumber extends ItemFood {

    public ItemPickledCucumber() {
        super(4, 0.5F, false);
        this.setTranslationKey(Reference.MOD_ID + ".pickled_cucumber");
        this.setRegistryName("pickled_cucumber");
        this.setCreativeTab(UnclePetrovichMod.TAB);
        this.setAlwaysEdible();
        ModItems.ITEMS.add(this);
    }

    @Override
    protected void onFoodEaten(ItemStack stack, World worldIn, EntityPlayer player) {
        super.onFoodEaten(stack, worldIn, player);
        if (!worldIn.isRemote) {
            List<PotionEffect> effects = new ArrayList<>(player.getActivePotionEffects());
            for (PotionEffect effect : effects) {
                if (effect.getPotion().isBadEffect()) {
                    player.removePotionEffect(effect.getPotion());
                }
            }
        }
    }
}
