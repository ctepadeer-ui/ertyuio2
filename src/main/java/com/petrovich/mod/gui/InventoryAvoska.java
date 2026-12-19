package com.petrovich.mod.gui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.NonNullList;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;

public class InventoryAvoska implements IInventory {

    private final ItemStack bagStack;
    private final NonNullList<ItemStack> items = NonNullList.withSize(27, ItemStack.EMPTY);

    public InventoryAvoska(ItemStack bagStack) {
        this.bagStack = bagStack;
        if (bagStack.hasTagCompound()) {
            ItemStackHelper.loadAllItems(bagStack.getTagCompound(), items);
        }
    }

    public void save() {
        if (!bagStack.hasTagCompound()) {
            bagStack.setTagCompound(new NBTTagCompound());
        }
        ItemStackHelper.saveAllItems(bagStack.getTagCompound(), items, true);
    }

    @Override public int getSizeInventory() { return items.size(); }
    @Override public boolean isEmpty() { for (ItemStack s : items) if (!s.isEmpty()) return false; return true; }
    @Override public ItemStack getStackInSlot(int index) { return items.get(index); }
    @Override public ItemStack decrStackSize(int index, int count) { ItemStack r = ItemStackHelper.getAndSplit(items, index, count); if (!r.isEmpty()) markDirty(); return r; }
    @Override public ItemStack removeStackFromSlot(int index) { return ItemStackHelper.getAndRemove(items, index); }
    @Override public void setInventorySlotContents(int index, ItemStack stack) { items.set(index, stack); if (!stack.isEmpty() && stack.getCount() > getInventoryStackLimit()) stack.setCount(getInventoryStackLimit()); markDirty(); }
    @Override public int getInventoryStackLimit() { return 64; }
    @Override public void markDirty() { save(); }
    @Override public boolean isUsableByPlayer(EntityPlayer player) { return true; }
    @Override public void openInventory(EntityPlayer player) {}
    @Override public void closeInventory(EntityPlayer player) { save(); }
    @Override public boolean isItemValidForSlot(int index, ItemStack stack) { return stack.getItem() != bagStack.getItem(); }
    @Override public int getField(int id) { return 0; }
    @Override public void setField(int id, int value) {}
    @Override public int getFieldCount() { return 0; }
    @Override public void clear() { items.clear(); }
    @Override public String getName() { return "container.unclepetrovich.avoska"; }
    @Override public boolean hasCustomName() { return false; }
    @Override public ITextComponent getDisplayName() { return new TextComponentTranslation(getName()); }
}
