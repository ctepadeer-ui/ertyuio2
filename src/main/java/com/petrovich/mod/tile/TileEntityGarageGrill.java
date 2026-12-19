package com.petrovich.mod.tile;

import com.petrovich.mod.init.ModItems;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.util.ITickable;
import net.minecraft.util.NonNullList;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;

public class TileEntityGarageGrill extends TileEntity implements ITickable, IInventory {

    // 0: input, 1: fuel (optional for 5x speed), 2: output
    private final NonNullList<ItemStack> items = NonNullList.withSize(3, ItemStack.EMPTY);
    public int cookTime = 0;
    public int totalCookTime = 100; // base 5s without fuel, 1s (5x faster) with fuel
    public int burnTime = 0;
    public int currentItemBurnTime = 0;

    @Override
    public void update() {
        if (this.world.isRemote) {
            return;
        }
        boolean dirty = false;

        if (burnTime > 0) {
            burnTime--;
        }

        ItemStack input = items.get(0);
        ItemStack fuel = items.get(1);

        if (canCook()) {
            if (burnTime <= 0 && !fuel.isEmpty() && TileEntityFurnace.isItemFuel(fuel)) {
                burnTime = TileEntityFurnace.getItemBurnTime(fuel);
                currentItemBurnTime = burnTime;
                if (burnTime > 0) {
                    fuel.shrink(1);
                    dirty = true;
                }
            }

            // Without fuel: +1 per tick (100 ticks = 5s). With fuel: +5 per tick (20 ticks = 1s, 5x faster!)
            cookTime += (burnTime > 0) ? 5 : 1;
            if (cookTime >= totalCookTime) {
                cookTime = 0;
                finishCook();
                dirty = true;
            }
        } else {
            cookTime = 0;
        }

        if (dirty) {
            this.markDirty();
        }
    }

    private ItemStack getResultFor(ItemStack input) {
        if (input.isEmpty()) {
            return ItemStack.EMPTY;
        }
        Item item = input.getItem();
        if (item == Items.PORKCHOP || item == Items.BEEF || item == Items.CHICKEN
                || item == Items.MUTTON || item == Items.RABBIT) {
            return new ItemStack(ModItems.PETROVICH_SHASHLIK, 1);
        }
        return FurnaceRecipes.instance().getSmeltingResult(input);
    }

    private boolean canCook() {
        ItemStack input = items.get(0);
        if (input.isEmpty()) return false;
        ItemStack result = getResultFor(input);
        if (result.isEmpty()) return false;
        ItemStack output = items.get(2);
        if (output.isEmpty()) return true;
        if (!output.isItemEqual(result)) return false;
        return output.getCount() + result.getCount() <= output.getMaxStackSize();
    }

    private void finishCook() {
        ItemStack input = items.get(0);
        ItemStack result = getResultFor(input);
        ItemStack output = items.get(2);
        if (output.isEmpty()) {
            items.set(2, result.copy());
        } else if (output.isItemEqual(result)) {
            output.grow(result.getCount());
        }
        input.shrink(1);
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        items.clear();
        ItemStackHelper.loadAllItems(compound, items);
        cookTime = compound.getInteger("CookTime");
        burnTime = compound.getInteger("BurnTime");
        currentItemBurnTime = compound.getInteger("CurrentBurnTime");
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        ItemStackHelper.saveAllItems(compound, items);
        compound.setInteger("CookTime", cookTime);
        compound.setInteger("BurnTime", burnTime);
        compound.setInteger("CurrentBurnTime", currentItemBurnTime);
        return compound;
    }

    @Override
    public int getSizeInventory() {
        return items.size();
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack s : items) {
            if (!s.isEmpty()) return false;
        }
        return true;
    }

    @Override
    public ItemStack getStackInSlot(int index) {
        return items.get(index);
    }

    @Override
    public ItemStack decrStackSize(int index, int count) {
        return ItemStackHelper.getAndSplit(items, index, count);
    }

    @Override
    public ItemStack removeStackFromSlot(int index) {
        return ItemStackHelper.getAndRemove(items, index);
    }

    @Override
    public void setInventorySlotContents(int index, ItemStack stack) {
        items.set(index, stack);
        if (!stack.isEmpty() && stack.getCount() > getInventoryStackLimit()) {
            stack.setCount(getInventoryStackLimit());
        }
        markDirty();
    }

    @Override
    public int getInventoryStackLimit() {
        return 64;
    }

    @Override
    public boolean isUsableByPlayer(EntityPlayer player) {
        return this.world.getTileEntity(this.pos) == this
                && player.getDistanceSq(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5) <= 64.0;
    }

    @Override
    public void openInventory(EntityPlayer player) {
    }

    @Override
    public void closeInventory(EntityPlayer player) {
    }

    @Override
    public boolean isItemValidForSlot(int index, ItemStack stack) {
        if (index == 2) return false;
        if (index == 1) return TileEntityFurnace.isItemFuel(stack);
        return true;
    }

    @Override
    public int getField(int id) {
        switch (id) {
            case 0: return cookTime;
            case 1: return totalCookTime;
            case 2: return burnTime;
            case 3: return currentItemBurnTime;
            default: return 0;
        }
    }

    @Override
    public void setField(int id, int value) {
        switch (id) {
            case 0: cookTime = value; break;
            case 1: totalCookTime = value; break;
            case 2: burnTime = value; break;
            case 3: currentItemBurnTime = value; break;
            default: break;
        }
    }

    @Override
    public int getFieldCount() {
        return 4;
    }

    @Override
    public void clear() {
        items.clear();
    }

    @Override
    public String getName() {
        return "container.unclepetrovich.garage_grill";
    }

    @Override
    public boolean hasCustomName() {
        return false;
    }

    @Override
    public ITextComponent getDisplayName() {
        return new TextComponentTranslation(getName());
    }
}
