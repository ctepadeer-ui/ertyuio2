package com.petrovich.mod.gui;

import com.petrovich.mod.tile.TileEntityGarageGrill;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IContainerListener;
import net.minecraft.inventory.Slot;
import net.minecraft.inventory.SlotFurnaceFuel;
import net.minecraft.inventory.SlotFurnaceOutput;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class ContainerGarageGrill extends Container {

    private final TileEntityGarageGrill tile;
    private int cookTime, totalCookTime, burnTime, currentItemBurnTime;

    public ContainerGarageGrill(InventoryPlayer playerInv, TileEntityGarageGrill tile) {
        this.tile = tile;
        this.addSlotToContainer(new Slot(tile, 0, 56, 17));
        this.addSlotToContainer(new SlotFurnaceFuel(tile, 1, 56, 53));
        this.addSlotToContainer(new SlotFurnaceOutput(playerInv.player, tile, 2, 116, 35));

        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                this.addSlotToContainer(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));

        for (int col = 0; col < 9; col++)
            this.addSlotToContainer(new Slot(playerInv, col, 8 + col * 18, 142));
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        for (IContainerListener listener : this.listeners) {
            if (cookTime != tile.getField(0)) listener.sendWindowProperty(this, 0, tile.getField(0));
            if (totalCookTime != tile.getField(1)) listener.sendWindowProperty(this, 1, tile.getField(1));
            if (burnTime != tile.getField(2)) listener.sendWindowProperty(this, 2, tile.getField(2));
            if (currentItemBurnTime != tile.getField(3)) listener.sendWindowProperty(this, 3, tile.getField(3));
        }
        cookTime = tile.getField(0);
        totalCookTime = tile.getField(1);
        burnTime = tile.getField(2);
        currentItemBurnTime = tile.getField(3);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void updateProgressBar(int id, int data) {
        this.tile.setField(id, data);
    }

    @Override
    public boolean canInteractWith(EntityPlayer playerIn) {
        return tile.isUsableByPlayer(playerIn);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer playerIn, int index) {
        ItemStack copy = ItemStack.EMPTY;
        Slot slot = this.inventorySlots.get(index);
        if (slot != null && slot.getHasStack()) {
            ItemStack current = slot.getStack();
            copy = current.copy();
            if (index == 2) {
                if (!this.mergeItemStack(current, 3, 39, true)) return ItemStack.EMPTY;
            } else if (index >= 3) {
                if (!this.mergeItemStack(current, 0, 2, false)) return ItemStack.EMPTY;
            } else if (!this.mergeItemStack(current, 3, 39, false)) {
                return ItemStack.EMPTY;
            }
            if (current.isEmpty()) slot.putStack(ItemStack.EMPTY);
            else slot.onSlotChanged();
        }
        return copy;
    }
}
