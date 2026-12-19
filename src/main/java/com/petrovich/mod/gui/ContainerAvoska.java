package com.petrovich.mod.gui;

import com.petrovich.mod.init.ModItems;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ContainerAvoska extends Container {

    private final InventoryAvoska avoskaInv;
    private final int lockedSlotIndex;

    public ContainerAvoska(InventoryPlayer playerInv, ItemStack bagStack) {
        this.avoskaInv = new InventoryAvoska(bagStack);
        this.lockedSlotIndex = playerInv.currentItem;

        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                this.addSlotToContainer(new SlotNoAvoska(avoskaInv, col + row * 9, 8 + col * 18, 18 + row * 18));

        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                this.addSlotToContainer(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));

        for (int col = 0; col < 9; col++)
            this.addSlotToContainer(new Slot(playerInv, col, 8 + col * 18, 142));
    }

    @Override
    public boolean canInteractWith(EntityPlayer playerIn) {
        return playerIn.getHeldItemMainhand().getItem() == ModItems.AVOSKA_BAG;
    }

    @Override
    public ItemStack slotClick(int slotId, int dragType, ClickType clickTypeIn, EntityPlayer player) {
        if (slotId >= 0 && slotId < this.inventorySlots.size()) {
            Slot slot = this.inventorySlots.get(slotId);
            if (slot.inventory == player.inventory && slot.getSlotIndex() == lockedSlotIndex) {
                return ItemStack.EMPTY;
            }
        }
        return super.slotClick(slotId, dragType, clickTypeIn, player);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer playerIn, int index) {
        ItemStack copy = ItemStack.EMPTY;
        Slot slot = this.inventorySlots.get(index);
        if (slot != null && slot.getHasStack()) {
            ItemStack current = slot.getStack();
            if (current.getItem() == ModItems.AVOSKA_BAG) return ItemStack.EMPTY;
            copy = current.copy();
            if (index < 27) {
                if (!this.mergeItemStack(current, 27, 63, true)) return ItemStack.EMPTY;
            } else if (!this.mergeItemStack(current, 0, 27, false)) {
                return ItemStack.EMPTY;
            }
            if (current.isEmpty()) slot.putStack(ItemStack.EMPTY);
            else slot.onSlotChanged();
        }
        return copy;
    }

    @Override
    public void onContainerClosed(EntityPlayer playerIn) {
        super.onContainerClosed(playerIn);
        avoskaInv.save();
    }
}
