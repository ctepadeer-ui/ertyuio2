package com.petrovich.mod.gui;

import com.petrovich.mod.init.ModItems;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class SlotNoAvoska extends Slot {
    public SlotNoAvoska(IInventory inventoryIn, int index, int xPosition, int yPosition) {
        super(inventoryIn, index, xPosition, yPosition);
    }

    @Override
    public boolean isItemValid(ItemStack stack) {
        return stack.getItem() != ModItems.AVOSKA_BAG;
    }
}
