package com.petrovich.mod.event;

import com.petrovich.mod.entity.EntityMutantMosquito;
import com.petrovich.mod.entity.EntityOrbitalBeam;
import com.petrovich.mod.entity.EntityPetrovich;
import com.petrovich.mod.init.ModItems;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.ExplosionEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class ModEventHandler {

    @SubscribeEvent
    public void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        World world = event.getWorld();
        if (world.isRemote) {
            return;
        }
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty() || stack.getItem() != ModItems.PICKLED_CUCUMBER) {
            return;
        }

        BlockPos pos = event.getPos();
        Block block = world.getBlockState(pos).getBlock();
        if (block != Blocks.PUMPKIN && block != Blocks.LIT_PUMPKIN) {
            return;
        }

        BlockPos ironMid = pos.down();
        BlockPos ironBase = pos.down(2);
        if (world.getBlockState(ironMid).getBlock() == Blocks.IRON_BLOCK
                && world.getBlockState(ironBase).getBlock() == Blocks.IRON_BLOCK) {

            world.setBlockToAir(pos);
            world.setBlockToAir(ironMid);
            world.setBlockToAir(ironBase);

            if (world instanceof WorldServer) {
                WorldServer ws = (WorldServer) world;
                ws.spawnParticle(EnumParticleTypes.EXPLOSION_LARGE, ironMid.getX() + 0.5, ironMid.getY() + 0.5, ironMid.getZ() + 0.5, 6, 0.4, 0.8, 0.4, 0.1);
                ws.spawnParticle(EnumParticleTypes.SMOKE_LARGE, ironMid.getX() + 0.5, ironMid.getY() + 0.5, ironMid.getZ() + 0.5, 25, 0.5, 1.0, 0.5, 0.05);
            }

            EntityPetrovich boss = new EntityPetrovich(world);
            boss.setLocationAndAngles(ironBase.getX() + 0.5, ironBase.getY(), ironBase.getZ() + 0.5, world.rand.nextFloat() * 360.0F, 0.0F);
            world.spawnEntity(boss);

            world.playSound(null, ironBase, SoundEvents.ENTITY_WITHER_SPAWN, SoundCategory.HOSTILE, 1.2F, 0.9F);

            EntityPlayer player = event.getEntityPlayer();
            if (!player.capabilities.isCreativeMode) {
                stack.shrink(1);
            }
            for (EntityPlayer p : world.playerEntities) {
                if (p.getDistanceSq(ironBase) < 64 * 64) {
                    p.sendMessage(new TextComponentTranslation("message.unclepetrovich.boss_spawn"));
                }
            }
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onExplosionDetonate(ExplosionEvent.Detonate event) {
        if (((Entity) event.getExplosion().getExplosivePlacedBy()) instanceof EntityOrbitalBeam) {
            event.getAffectedEntities().removeIf(entity -> entity instanceof EntityItem);
        }
    }

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        EntityLivingBase target = event.getEntityLiving();
        if (target.world.isRemote) {
            return;
        }

        // Stasis damage accumulation during True Time Stop
        if (TimeStopManager.INSTANCE.isEntityFrozen(target)) {
            TimeStopManager.INSTANCE.addStasisDamage(target, event.getAmount());
            if (target.world instanceof WorldServer) {
                ((WorldServer) target.world).spawnParticle(EnumParticleTypes.CRIT_MAGIC,
                        target.posX, target.posY + target.height * 0.5D, target.posZ,
                        10, 0.3D, 0.3D, 0.3D, 0.05D);
            }
            event.setCanceled(true);
            return;
        }

        // Dashboard Icon: saves player from lethal damage (3 charges)
        if (target instanceof EntityPlayer && event.getAmount() >= target.getHealth()) {
            EntityPlayer player = (EntityPlayer) target;
            for (int i = 0; i < player.inventory.getSizeInventory(); i++) {
                ItemStack stack = player.inventory.getStackInSlot(i);
                if (!stack.isEmpty() && stack.getItem() == ModItems.DASHBOARD_ICON) {
                    event.setCanceled(true);
                    player.setHealth(4.0F);
                    player.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE, 200, 2)); // Resistance III, 10s
                    player.world.playSound(null, player.posX, player.posY, player.posZ,
                            SoundEvents.ITEM_TOTEM_USE, SoundCategory.PLAYERS, 1.0F, 1.0F);
                    if (player.world instanceof WorldServer) {
                        ((WorldServer) player.world).spawnParticle(EnumParticleTypes.TOTEM,
                                player.posX, player.posY + 1.0D, player.posZ, 30, 0.5D, 0.8D, 0.5D, 0.2D);
                    }
                    player.sendMessage(new TextComponentTranslation("message.unclepetrovich.icon_saved"));
                    stack.damageItem(1, player);
                    break;
                }
            }
        }
    }

    @SubscribeEvent
    public void onLivingDrops(LivingDropsEvent event) {
        EntityLivingBase entity = event.getEntityLiving();
        if (entity.world.isRemote) {
            return;
        }
        // Greasy Cards rare drop from zombies, skeletons, or mutant mosquitoes
        if (entity instanceof EntityZombie || entity instanceof EntitySkeleton || entity instanceof EntityMutantMosquito) {
            if (entity.world.rand.nextFloat() < 0.08F) {
                event.getDrops().add(new EntityItem(entity.world, entity.posX, entity.posY, entity.posZ,
                        new ItemStack(ModItems.GREASY_CARDS, 1)));
            }
        }
    }
}
