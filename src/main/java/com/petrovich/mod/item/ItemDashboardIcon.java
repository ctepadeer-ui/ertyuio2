package com.petrovich.mod.item;

import com.petrovich.mod.Reference;
import com.petrovich.mod.UnclePetrovichMod;
import com.petrovich.mod.init.ModItems;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

public class ItemDashboardIcon extends Item {

    public ItemDashboardIcon() {
        this.setTranslationKey(Reference.MOD_ID + ".dashboard_icon");
        this.setRegistryName("dashboard_icon");
        this.setCreativeTab(UnclePetrovichMod.TAB);
        this.setMaxStackSize(1);
        this.setMaxDamage(3);
        ModItems.ITEMS.add(this);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        int left = stack.getMaxDamage() - stack.getItemDamage();
        tooltip.add(I18n.format("tooltip.unclepetrovich.dashboard_icon", left, stack.getMaxDamage()));
    }
}
