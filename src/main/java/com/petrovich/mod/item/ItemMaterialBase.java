package com.petrovich.mod.item;

import com.petrovich.mod.Reference;
import com.petrovich.mod.UnclePetrovichMod;
import com.petrovich.mod.init.ModItems;
import net.minecraft.item.Item;

public class ItemMaterialBase extends Item {
    public ItemMaterialBase(String name) {
        this.setTranslationKey(Reference.MOD_ID + "." + name);
        this.setRegistryName(name);
        this.setCreativeTab(UnclePetrovichMod.TAB);
        ModItems.ITEMS.add(this);
    }
}
