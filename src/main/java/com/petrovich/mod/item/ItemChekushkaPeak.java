package com.petrovich.mod.item;

import com.petrovich.mod.Reference;
import com.petrovich.mod.UnclePetrovichMod;
import com.petrovich.mod.entity.EntityOrbitalBeam;
import com.petrovich.mod.event.TimeStopManager;
import com.petrovich.mod.init.ModItems;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

public class ItemChekushkaPeak extends Item {

    private static final String[] MODE_KEYS = {
            "mode.unclepetrovich.teleport",
            "mode.unclepetrovich.timestop",
            "mode.unclepetrovich.rewind",
            "mode.unclepetrovich.orbital"
    };

    public ItemChekushkaPeak() {
        this.setTranslationKey(Reference.MOD_ID + ".chekushka_peak");
        this.setRegistryName("chekushka_peak");
        this.setCreativeTab(UnclePetrovichMod.TAB);
        this.setMaxStackSize(1);
        ModItems.ITEMS.add(this);
    }

    private NBTTagCompound getOrCreateTag(ItemStack stack) {
        if (!stack.hasTagCompound()) {
            stack.setTagCompound(new NBTTagCompound());
        }
        return stack.getTagCompound();
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World worldIn, EntityPlayer playerIn, EnumHand handIn) {
        ItemStack stack = playerIn.getHeldItem(handIn);
        NBTTagCompound nbt = getOrCreateTag(stack);

        if (playerIn.isSneaking()) {
            if (!worldIn.isRemote) {
                int mode = (nbt.getInteger("Mode") + 1) % 4;
                nbt.setInteger("Mode", mode);
                playerIn.sendStatusMessage(new TextComponentTranslation(MODE_KEYS[mode]), true);
            }
            return new ActionResult<>(EnumActionResult.SUCCESS, stack);
        }

        if (!worldIn.isRemote) {
            int mode = nbt.getInteger("Mode");
            switch (mode) {
                case 0:
                    executeTeleport(worldIn, playerIn);
                    break;
                case 1:
                    executeTimeStop(worldIn, playerIn);
                    break;
                case 2:
                    executeRewind(worldIn, playerIn, nbt);
                    break;
                case 3:
                    executeOrbitalCannon(worldIn, playerIn);
                    break;
                default:
                    break;
            }
        }
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }

    private RayTraceResult rayTraceLook(World world, EntityPlayer player, double maxDist) {
        Vec3d start = player.getPositionEyes(1.0F);
        Vec3d look = player.getLookVec();
        Vec3d end = start.add(look.x * maxDist, look.y * maxDist, look.z * maxDist);
        return world.rayTraceBlocks(start, end, false, true, false);
    }

    private void executeTeleport(World world, EntityPlayer player) {
        double oldX = player.posX;
        double oldY = player.posY;
        double oldZ = player.posZ;

        RayTraceResult trace = rayTraceLook(world, player, 60.0D);
        double targetX, targetY, targetZ;
        if (trace != null && trace.typeOfHit == RayTraceResult.Type.BLOCK) {
            BlockPos pos = trace.getBlockPos().offset(trace.sideHit);
            targetX = pos.getX() + 0.5D;
            targetY = pos.getY();
            targetZ = pos.getZ() + 0.5D;
        } else {
            Vec3d look = player.getLookVec();
            targetX = oldX + look.x * 60.0D;
            targetY = oldY + look.y * 60.0D;
            targetZ = oldZ + look.z * 60.0D;
        }

        if (world instanceof WorldServer) {
            ((WorldServer) world).spawnParticle(EnumParticleTypes.SMOKE_LARGE, oldX, oldY + 1.0D, oldZ, 35, 0.8D, 0.8D, 0.8D, 0.05D);
        }

        AxisAlignedBB box = player.getEntityBoundingBox().grow(6.0D);
        List<EntityLivingBase> nearby = world.getEntitiesWithinAABB(EntityLivingBase.class, box);
        for (EntityLivingBase e : nearby) {
            if (e != player && e instanceof IMob) {
                e.addPotionEffect(new PotionEffect(MobEffects.BLINDNESS, 100, 0));
            }
        }

        player.setPositionAndUpdate(targetX, targetY, targetZ);
        player.fallDistance = 0.0F;
        world.playSound(null, targetX, targetY, targetZ, SoundEvents.ENTITY_ENDERMEN_TELEPORT, SoundCategory.PLAYERS, 1.0F, 1.0F);
        player.getCooldownTracker().setCooldown(this, 60);
    }

    private void executeTimeStop(World world, EntityPlayer player) {
        TimeStopManager.INSTANCE.activate(world, player, 40.0D, 160); // 40 blocks, 8 seconds
        world.playSound(null, player.posX, player.posY, player.posZ, SoundEvents.BLOCK_END_PORTAL_SPAWN, SoundCategory.PLAYERS, 1.4F, 1.3F);
        player.getCooldownTracker().setCooldown(this, 400); // 20s CD
    }

    private void executeRewind(World world, EntityPlayer player, NBTTagCompound nbt) {
        if (!nbt.getBoolean("HasSavedPoint")) {
            nbt.setBoolean("HasSavedPoint", true);
            nbt.setDouble("SavedX", player.posX);
            nbt.setDouble("SavedY", player.posY);
            nbt.setDouble("SavedZ", player.posZ);
            nbt.setInteger("SavedDim", player.dimension);
            nbt.setFloat("SavedHP", player.getHealth());
            player.sendMessage(new TextComponentTranslation("message.unclepetrovich.point_saved"));
            world.playSound(null, player.posX, player.posY, player.posZ, SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 1.0F, 1.2F);
        } else {
            int savedDim = nbt.getInteger("SavedDim");
            if (savedDim != player.dimension) {
                player.sendMessage(new TextComponentTranslation("message.unclepetrovich.wrong_dim"));
                return;
            }
            double x = nbt.getDouble("SavedX");
            double y = nbt.getDouble("SavedY");
            double z = nbt.getDouble("SavedZ");
            float hp = Math.min(player.getMaxHealth(), Math.max(1.0F, nbt.getFloat("SavedHP")));

            player.setPositionAndUpdate(x, y, z);
            player.setHealth(hp);
            player.fallDistance = 0.0F;
            nbt.setBoolean("HasSavedPoint", false);

            player.sendMessage(new TextComponentTranslation("message.unclepetrovich.point_restored"));
            world.playSound(null, x, y, z, SoundEvents.ENTITY_ENDERMEN_TELEPORT, SoundCategory.PLAYERS, 1.0F, 0.8F);
            player.getCooldownTracker().setCooldown(this, 300);
        }
    }

    private void executeOrbitalCannon(World world, EntityPlayer player) {
        RayTraceResult trace = rayTraceLook(world, player, 120.0D);
        double x, y, z;
        if (trace != null && trace.typeOfHit == RayTraceResult.Type.BLOCK) {
            BlockPos pos = trace.getBlockPos();
            x = pos.getX() + 0.5D;
            y = pos.getY() + 1.0D;
            z = pos.getZ() + 0.5D;
        } else {
            Vec3d look = player.getLookVec();
            x = player.posX + look.x * 50.0D;
            y = player.posY;
            z = player.posZ + look.z * 50.0D;
        }

        EntityOrbitalBeam beam = new EntityOrbitalBeam(world, x, y, z);
        world.spawnEntity(beam);
        player.sendMessage(new TextComponentTranslation("message.unclepetrovich.orbital_locked"));
        player.getCooldownTracker().setCooldown(this, 500); // 25s CD
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        int mode = stack.hasTagCompound() ? stack.getTagCompound().getInteger("Mode") : 0;
        if (mode < 0 || mode >= MODE_KEYS.length) mode = 0;
        tooltip.add(I18n.format("tooltip.unclepetrovich.chekushka_peak.mode", I18n.format(MODE_KEYS[mode])));
        tooltip.add(I18n.format("tooltip.unclepetrovich.chekushka_peak.hint"));
        if (stack.hasTagCompound() && stack.getTagCompound().getBoolean("HasSavedPoint")) {
            NBTTagCompound nbt = stack.getTagCompound();
            tooltip.add(I18n.format("tooltip.unclepetrovich.chekushka_peak.saved",
                    (int) nbt.getDouble("SavedX"), (int) nbt.getDouble("SavedY"), (int) nbt.getDouble("SavedZ"),
                    nbt.getInteger("SavedDim"), nbt.getFloat("SavedHP")));
        }
    }
}
