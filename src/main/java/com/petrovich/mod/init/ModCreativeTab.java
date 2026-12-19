package com.petrovich.mod.init;

import com.petrovich.mod.Reference;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;

public class ModCreativeTab extends CreativeTabs {
    public ModCreativeTab() {
        super(Reference.MOD_ID);
    }

    @Override
    public ItemStack createIcon() {
        return new ItemStack(ModItems.CHEKUSHKA_PEAK);
    }
}
