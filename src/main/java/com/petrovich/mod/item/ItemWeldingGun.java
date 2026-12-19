package com.petrovich.mod.item;

import com.petrovich.mod.Reference;
import com.petrovich.mod.UnclePetrovichMod;
import com.petrovich.mod.init.ModItems;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ActionResult;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

public class ItemWeldingGun extends Item {

    public ItemWeldingGun() {
        this.setTranslationKey(Reference.MOD_ID + ".welding_gun");
        this.setRegistryName("welding_gun");
        this.setCreativeTab(UnclePetrovichMod.TAB);
        this.setMaxStackSize(1);
        ModItems.ITEMS.add(this);
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.BOW;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World worldIn, EntityPlayer playerIn, EnumHand handIn) {
        if (!playerIn.capabilities.isCreativeMode && !hasFuel(playerIn)) {
            if (!worldIn.isRemote) {
                playerIn.sendStatusMessage(new TextComponentTranslation("message.unclepetrovich.no_fuel"), true);
            }
            return new ActionResult<>(EnumActionResult.FAIL, playerIn.getHeldItem(handIn));
        }
        playerIn.setActiveHand(handIn);
        return new ActionResult<>(EnumActionResult.SUCCESS, playerIn.getHeldItem(handIn));
    }

    @Override
    public void onUsingTick(ItemStack stack, EntityLivingBase entity, int count) {
        if (!(entity instanceof EntityPlayer) || entity.world.isRemote) {
            return;
        }
        EntityPlayer player = (EntityPlayer) entity;
        World world = player.world;
        int used = getMaxItemUseDuration(stack) - count;

        // Consume 1 coal or redstone every 20 ticks (1s)
        if (used % 20 == 0 && !player.capabilities.isCreativeMode) {
            if (!consumeFuel(player)) {
                player.stopActiveHand();
                player.sendStatusMessage(new TextComponentTranslation("message.unclepetrovich.no_fuel"), true);
                return;
            }
        }

        // Fire electric welding beam 12 blocks every 4 ticks (0.2s)
        if (used % 4 == 0) {
            Vec3d start = player.getPositionEyes(1.0F);
            Vec3d look = player.getLookVec();
            WorldServer ws = (WorldServer) world;

            for (double d = 1.0D; d <= 12.0D; d += 0.7D) {
                double px = start.x + look.x * d;
                double py = start.y + look.y * d;
                double pz = start.z + look.z * d;
                ws.spawnParticle(EnumParticleTypes.CRIT_MAGIC, px, py, pz, 1, 0.05D, 0.05D, 0.05D, 0.02D);
                if (d % 2.1D < 0.7D) {
                    ws.spawnParticle(EnumParticleTypes.FLAME, px, py, pz, 1, 0.02D, 0.02D, 0.02D, 0.01D);
                }

                AxisAlignedBB hitBox = new AxisAlignedBB(px - 0.5, py - 0.5, pz - 0.5, px + 0.5, py + 0.5, pz + 0.5);
                List<EntityLivingBase> targets = world.getEntitiesWithinAABB(EntityLivingBase.class, hitBox);
                for (EntityLivingBase target : targets) {
                    if (target != player) {
                        target.attackEntityFrom(DamageSource.causePlayerDamage(player), 4.0F);
                        target.setFire(3);
                        target.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, 30, 4)); // Slowness V
                    }
                }
            }
            world.playSound(null, player.posX, player.posY, player.posZ,
                    SoundEvents.BLOCK_FIRE_EXTINGUISH, SoundCategory.PLAYERS, 0.35F, 2.0F);
        }
    }

    private boolean hasFuel(EntityPlayer player) {
        for (int i = 0; i < player.inventory.getSizeInventory(); i++) {
            ItemStack s = player.inventory.getStackInSlot(i);
            if (!s.isEmpty() && (s.getItem() == Items.COAL || s.getItem() == Items.REDSTONE)) {
                return true;
            }
        }
        return false;
    }

    private boolean consumeFuel(EntityPlayer player) {
        for (int i = 0; i < player.inventory.getSizeInventory(); i++) {
            ItemStack s = player.inventory.getStackInSlot(i);
            if (!s.isEmpty() && (s.getItem() == Items.COAL || s.getItem() == Items.REDSTONE)) {
                s.shrink(1);
                return true;
            }
        }
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        tooltip.add(I18n.format("tooltip.unclepetrovich.welding_gun"));
    }
}
