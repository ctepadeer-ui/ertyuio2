package com.petrovich.mod.item;

import com.petrovich.mod.Reference;
import com.petrovich.mod.UnclePetrovichMod;
import com.petrovich.mod.init.ModItems;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;

public class ItemAvoskaBag extends Item {

    public ItemAvoskaBag() {
        this.setTranslationKey(Reference.MOD_ID + ".avoska_bag");
        this.setRegistryName("avoska_bag");
        this.setCreativeTab(UnclePetrovichMod.TAB);
        this.setMaxStackSize(1);
        ModItems.ITEMS.add(this);
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World worldIn, EntityPlayer playerIn, EnumHand handIn) {
        ItemStack stack = playerIn.getHeldItem(handIn);
        if (!worldIn.isRemote && handIn == EnumHand.MAIN_HAND) {
            playerIn.openGui(UnclePetrovichMod.instance, Reference.GUI_AVOSKA, worldIn, 0, 0, 0);
        }
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }
}
