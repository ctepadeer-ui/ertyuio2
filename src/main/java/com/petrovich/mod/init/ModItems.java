package com.petrovich.mod.init;

import com.petrovich.mod.Reference;
import com.petrovich.mod.item.*;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraftforge.common.util.EnumHelper;

import java.util.ArrayList;
import java.util.List;

public class ModItems {
    public static final List<Item> ITEMS = new ArrayList<>();

    public static final ArmorMaterial ABIBAS_ARMOR_MATERIAL = EnumHelper.addArmorMaterial(
            "abibas_armor",
            Reference.MOD_ID + ":abibas",
            28,
            new int[]{3, 6, 8, 3},
            15,
            SoundEvents.ITEM_ARMOR_EQUIP_LEATHER,
            1.5F
    );

    public static final Item.ToolMaterial WRENCH_MATERIAL = EnumHelper.addToolMaterial(
            "wrench_32",
            3,
            750,
            7.0F,
            10.0F,
            12
    );

    // Chekushka line
    public static final Item CHEKUSHKA_BASIC = new ItemChekushkaBasic();
    public static final Item CHEKUSHKA_UPGRADED = new ItemChekushkaUpgraded();
    public static final Item CHEKUSHKA_PEAK = new ItemChekushkaPeak();

    // Weapons & tools
    public static final Item WRENCH_32 = new ItemWrench32();
    public static final Item PETROVICH_SLIPPER = new ItemPetrovichSlipper();
    public static final Item WELDING_GUN = new ItemWeldingGun();

    // Utility & artifacts
    public static final Item AVOSKA_BAG = new ItemAvoskaBag();
    public static final Item FOLDING_TABLE = new ItemFoldingTable();
    public static final Item GREASY_CARDS = new ItemGreasyCards();
    public static final Item ZHIGULI_KEYS = new ItemZhiguliKeys();
    public static final Item DASHBOARD_ICON = new ItemDashboardIcon();

    // Armor
    public static final Item ABIBAS_HELMET = new ItemAbibasArmor("abibas_helmet", EntityEquipmentSlot.HEAD, 1);
    public static final Item ABIBAS_CHESTPLATE = new ItemAbibasArmor("abibas_chestplate", EntityEquipmentSlot.CHEST, 1);
    public static final Item ABIBAS_LEGGINGS = new ItemAbibasArmor("abibas_leggings", EntityEquipmentSlot.LEGS, 2);
    public static final Item ABIBAS_BOOTS = new ItemAbibasArmor("abibas_boots", EntityEquipmentSlot.FEET, 1);

    // Food & materials
    public static final Item PICKLED_CUCUMBER = new ItemPickledCucumber();
    public static final Item SALO_GARLIC = new ItemSaloGarlic();
    public static final Item KHOLODETS = new ItemKholodets();
    public static final Item PETROVICH_SHASHLIK = new ItemPetrovichShashlik();

    public static final Item METAL_BOLT = new ItemMaterialBase("metal_bolt");
    public static final Item GARAGE_HEART = new ItemMaterialBase("garage_heart");
}
