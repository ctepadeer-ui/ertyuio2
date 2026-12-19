package com.petrovich.mod.gui;

import com.petrovich.mod.network.ModPacketHandler;
import com.petrovich.mod.network.PacketCardState;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ContainerCardGame extends Container {

    private static final String[] RANKS = {"2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K", "A"};
    private static final int[] VALUES = {2, 3, 4, 5, 6, 7, 8, 9, 10, 10, 10, 10, 11};
    private static final String[] SUITS = {"♠", "♥", "♦", "♣"};

    private final InventoryBasic betInventory = new InventoryBasic("Bet", false, 1);
    private final List<Integer> playerCards = new ArrayList<>();
    private final List<Integer> mishaCards = new ArrayList<>();
    private final Random random = new Random();
    private ItemStack lockedBet = ItemStack.EMPTY;
    private boolean roundActive = false;

    public ContainerCardGame(InventoryPlayer playerInv) {
        // Slot 0: Any-item Bet slot
        this.addSlotToContainer(new Slot(betInventory, 0, 80, 18) {
            @Override
            public boolean canTakeStack(EntityPlayer playerIn) {
                return !roundActive;
            }
        });

        // Player inventory
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                this.addSlotToContainer(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 110 + row * 18));

        // Hotbar
        for (int col = 0; col < 9; col++)
            this.addSlotToContainer(new Slot(playerInv, col, 8 + col * 18, 168));
    }

    @Override
    public boolean canInteractWith(EntityPlayer playerIn) {
        return true;
    }

    private int drawCard() {
        return random.nextInt(52);
    }

    private int calcScore(List<Integer> hand) {
        int sum = 0;
        int aces = 0;
        for (int c : hand) {
            int r = c % 13;
            sum += VALUES[r];
            if (r == 12) aces++;
        }
        while (sum > 21 && aces > 0) {
            sum -= 10;
            aces--;
        }
        return sum;
    }

    private String formatHand(List<Integer> hand, boolean hideSecond) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < hand.size(); i++) {
            if (i > 0) sb.append(" ");
            if (hideSecond && i == 1) {
                sb.append("[?]");
            } else {
                int c = hand.get(i);
                sb.append("[").append(RANKS[c % 13]).append(SUITS[c / 13]).append("]");
            }
        }
        return sb.toString();
    }

    public void startRound(EntityPlayerMP player) {
        if (roundActive) return;
        ItemStack bet = betInventory.getStackInSlot(0);
        if (bet.isEmpty()) {
            ModPacketHandler.INSTANCE.sendTo(new PacketCardState("", "", 0, 0, "gui.unclepetrovich.card.no_bet", false), player);
            return;
        }
        lockedBet = bet.copy();
        betInventory.setInventorySlotContents(0, ItemStack.EMPTY);
        playerCards.clear();
        mishaCards.clear();
        playerCards.add(drawCard());
        playerCards.add(drawCard());
        mishaCards.add(drawCard());
        mishaCards.add(drawCard());
        roundActive = true;

        int pScore = calcScore(playerCards);
        if (pScore == 21) {
            finishRound(player, true);
        } else {
            syncState(player, "gui.unclepetrovich.card.playing", true, true);
        }
    }

    public void playerHit(EntityPlayerMP player) {
        if (!roundActive) return;
        playerCards.add(drawCard());
        int pScore = calcScore(playerCards);
        if (pScore > 21) {
            finishRound(player, false);
        } else if (pScore == 21) {
            playerStand(player);
        } else {
            syncState(player, "gui.unclepetrovich.card.playing", true, true);
        }
    }

    public void playerStand(EntityPlayerMP player) {
        if (!roundActive) return;
        while (calcScore(mishaCards) < 17) {
            mishaCards.add(drawCard());
        }
        int pScore = calcScore(playerCards);
        int mScore = calcScore(mishaCards);
        if (mScore > 21 || pScore > mScore) {
            finishRound(player, true);
        } else if (pScore < mScore) {
            finishRound(player, false);
        } else {
            // Draw: return bet
            giveItem(player, lockedBet.copy());
            lockedBet = ItemStack.EMPTY;
            roundActive = false;
            syncState(player, "gui.unclepetrovich.card.draw", false, false);
        }
    }

    private void finishRound(EntityPlayerMP player, boolean win) {
        if (win) {
            // Return original bet + exact clone (x2 total, full NBT preserved)
            giveItem(player, lockedBet.copy());
            giveItem(player, lockedBet.copy());
            syncState(player, "gui.unclepetrovich.card.win", false, false);
        } else {
            syncState(player, "gui.unclepetrovich.card.lose", false, false);
        }
        lockedBet = ItemStack.EMPTY;
        roundActive = false;
    }

    private void giveItem(EntityPlayer player, ItemStack stack) {
        if (stack.isEmpty()) return;
        if (!player.inventory.addItemStackToInventory(stack)) {
            EntityItem drop = new EntityItem(player.world, player.posX, player.posY + 0.5D, player.posZ, stack);
            drop.setNoPickupDelay();
            player.world.spawnEntity(drop);
        }
    }

    private void syncState(EntityPlayerMP player, String statusKey, boolean active, boolean hideDealer) {
        int pScore = calcScore(playerCards);
        int mScore = hideDealer && !mishaCards.isEmpty() ? VALUES[mishaCards.get(0) % 13] : calcScore(mishaCards);
        ModPacketHandler.INSTANCE.sendTo(new PacketCardState(
                formatHand(playerCards, false),
                formatHand(mishaCards, hideDealer),
                pScore,
                mScore,
                statusKey,
                active
        ), player);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer playerIn, int index) {
        ItemStack copy = ItemStack.EMPTY;
        Slot slot = this.inventorySlots.get(index);
        if (slot != null && slot.getHasStack()) {
            ItemStack current = slot.getStack();
            copy = current.copy();
            if (index == 0) {
                if (roundActive || !this.mergeItemStack(current, 1, 37, true)) return ItemStack.EMPTY;
            } else {
                if (roundActive || !this.mergeItemStack(current, 0, 1, false)) return ItemStack.EMPTY;
            }
            if (current.isEmpty()) slot.putStack(ItemStack.EMPTY);
            else slot.onSlotChanged();
        }
        return copy;
    }

    @Override
    public void onContainerClosed(EntityPlayer playerIn) {
        super.onContainerClosed(playerIn);
        if (!playerIn.world.isRemote) {
            if (!roundActive) {
                ItemStack remaining = betInventory.removeStackFromSlot(0);
                if (!remaining.isEmpty()) {
                    giveItem(playerIn, remaining);
                }
            } else if (!lockedBet.isEmpty()) {
                // Closing mid-round safely returns bet
                giveItem(playerIn, lockedBet.copy());
                lockedBet = ItemStack.EMPTY;
                roundActive = false;
            }
        }
    }
}
