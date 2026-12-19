package com.petrovich.mod.item;

import com.petrovich.mod.Reference;
import com.petrovich.mod.UnclePetrovichMod;
import com.petrovich.mod.init.ModItems;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

public class ItemAbibasArmor extends ItemArmor {

    public ItemAbibasArmor(String name, EntityEquipmentSlot slot, int renderIndex) {
        super(ModItems.ABIBAS_ARMOR_MATERIAL, renderIndex, slot);
        this.setTranslationKey(Reference.MOD_ID + "." + name);
        this.setRegistryName(name);
        this.setCreativeTab(UnclePetrovichMod.TAB);
        ModItems.ITEMS.add(this);
    }

    @Override
    public void onArmorTick(World world, EntityPlayer player, ItemStack itemStack) {
        if (world.isRemote || this.armorType != EntityEquipmentSlot.CHEST) {
            return;
        }
        if (hasFullSet(player)) {
            player.addPotionEffect(new PotionEffect(MobEffects.SPEED, 40, 1, true, false));
            player.addPotionEffect(new PotionEffect(MobEffects.JUMP_BOOST, 40, 1, true, false));
            if (player.isSneaking()) {
                player.addPotionEffect(new PotionEffect(MobEffects.REGENERATION, 40, 1, true, false));
                player.addPotionEffect(new PotionEffect(MobEffects.SATURATION, 20, 0, true, false));
            }
        }
    }

    private boolean hasFullSet(EntityPlayer player) {
        return player.getItemStackFromSlot(EntityEquipmentSlot.HEAD).getItem() == ModItems.ABIBAS_HELMET
                && player.getItemStackFromSlot(EntityEquipmentSlot.CHEST).getItem() == ModItems.ABIBAS_CHESTPLATE
                && player.getItemStackFromSlot(EntityEquipmentSlot.LEGS).getItem() == ModItems.ABIBAS_LEGGINGS
                && player.getItemStackFromSlot(EntityEquipmentSlot.FEET).getItem() == ModItems.ABIBAS_BOOTS;
    }
}
