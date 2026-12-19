package com.petrovich.mod.item;

import com.petrovich.mod.Reference;
import com.petrovich.mod.UnclePetrovichMod;
import com.petrovich.mod.init.ModItems;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class ItemZhiguliKeys extends Item {

    public ItemZhiguliKeys() {
        this.setTranslationKey(Reference.MOD_ID + ".zhiguli_keys");
        this.setRegistryName("zhiguli_keys");
        this.setCreativeTab(UnclePetrovichMod.TAB);
        this.setMaxStackSize(1);
        ModItems.ITEMS.add(this);
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World worldIn, EntityPlayer playerIn, EnumHand handIn) {
        ItemStack stack = playerIn.getHeldItem(handIn);
        if (!worldIn.isRemote) {
            Vec3d start = playerIn.getPositionEyes(1.0F);
            Vec3d look = playerIn.getLookVec();
            Vec3d horiz = new Vec3d(look.x, 0.0D, look.z).normalize();
            Vec3d end = start.add(horiz.x * 25.0D, 0.0D, horiz.z * 25.0D);
            RayTraceResult trace = worldIn.rayTraceBlocks(start, end, false, true, false);
            double dashDist = (trace != null && trace.hitVec != null) ? Math.max(1.0D, start.distanceTo(trace.hitVec) - 1.0D) : 25.0D;

            WorldServer ws = (WorldServer) worldIn;
            Set<UUID> hit = new HashSet<>();
            for (double d = 1.0D; d <= dashDist; d += 1.0D) {
                double px = playerIn.posX + horiz.x * d;
                double py = playerIn.posY;
                double pz = playerIn.posZ + horiz.z * d;
                ws.spawnParticle(EnumParticleTypes.SMOKE_LARGE, px, py + 0.3D, pz, 2, 0.2D, 0.1D, 0.2D, 0.02D);
                AxisAlignedBB box = new AxisAlignedBB(px - 1.8, py - 0.5, pz - 1.8, px + 1.8, py + 2.2, pz + 1.8);
                List<EntityLivingBase> entities = worldIn.getEntitiesWithinAABB(EntityLivingBase.class, box);
                for (EntityLivingBase e : entities) {
                    if (e != playerIn && hit.add(e.getUniqueID())) {
                        e.attackEntityFrom(DamageSource.causePlayerDamage(playerIn), 10.0F);
                        e.addVelocity(horiz.x * 1.2D, 0.9D, horiz.z * 1.2D);
                        e.velocityChanged = true;
                    }
                }
            }

            double finalX = playerIn.posX + horiz.x * dashDist;
            double finalZ = playerIn.posZ + horiz.z * dashDist;
            playerIn.setPositionAndUpdate(finalX, playerIn.posY + 0.3D, finalZ);
            playerIn.fallDistance = 0.0F;

            worldIn.playSound(null, finalX, playerIn.posY, finalZ,
                    SoundEvents.ENTITY_ENDERDRAGON_GROWL, SoundCategory.PLAYERS, 1.0F, 1.8F);
            playerIn.getCooldownTracker().setCooldown(this, 100); // 5s cooldown
        }
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        tooltip.add(I18n.format("tooltip.unclepetrovich.zhiguli_keys"));
    }
}
