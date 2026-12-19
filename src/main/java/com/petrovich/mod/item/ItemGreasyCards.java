package com.petrovich.mod.item;

import com.petrovich.mod.Reference;
import com.petrovich.mod.UnclePetrovichMod;
import com.petrovich.mod.init.ModItems;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

public class ItemGreasyCards extends Item {

    private static final String[] SUITS = {"♠", "♥", "♦", "♣"};

    public ItemGreasyCards() {
        this.setTranslationKey(Reference.MOD_ID + ".greasy_cards");
        this.setRegistryName("greasy_cards");
        this.setCreativeTab(UnclePetrovichMod.TAB);
        ModItems.ITEMS.add(this);
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World worldIn, EntityPlayer playerIn, EnumHand handIn) {
        ItemStack stack = playerIn.getHeldItem(handIn);
        if (!worldIn.isRemote) {
            int suit = worldIn.rand.nextInt(4);
            String label = SUITS[suit];
            switch (suit) {
                case 0: // Spades: Strength III
                    playerIn.addPotionEffect(new PotionEffect(MobEffects.STRENGTH, 200, 2));
                    break;
                case 1: // Hearts: Luck III
                    playerIn.addPotionEffect(new PotionEffect(MobEffects.LUCK, 400, 2));
                    break;
                case 2: // Diamonds: Speed III
                    playerIn.addPotionEffect(new PotionEffect(MobEffects.SPEED, 200, 2));
                    break;
                case 3: // Clubs: Blindness or Levitation (5s)
                default:
                    if (worldIn.rand.nextBoolean()) {
                        playerIn.addPotionEffect(new PotionEffect(MobEffects.BLINDNESS, 100, 0));
                    } else {
                        playerIn.addPotionEffect(new PotionEffect(MobEffects.LEVITATION, 100, 0));
                    }
                    break;
            }
            playerIn.sendMessage(new TextComponentTranslation("message.unclepetrovich.card_draw", label));
            worldIn.playSound(null, playerIn.posX, playerIn.posY, playerIn.posZ,
                    SoundEvents.ITEM_BOOK_PAGE_TURN, SoundCategory.PLAYERS, 1.0F, 1.0F);
            playerIn.getCooldownTracker().setCooldown(this, 60);
        }
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        tooltip.add(I18n.format("tooltip.unclepetrovich.greasy_cards"));
    }
}
