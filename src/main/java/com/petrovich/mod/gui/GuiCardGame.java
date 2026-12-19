package com.petrovich.mod.gui;

import com.petrovich.mod.network.ModPacketHandler;
import com.petrovich.mod.network.PacketCardAction;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.io.IOException;

@SideOnly(Side.CLIENT)
public class GuiCardGame extends GuiContainer {

    private GuiButton btnBet;
    private GuiButton btnHit;
    private GuiButton btnStand;

    private String playerCards = "";
    private String mishaCards = "";
    private int playerScore = 0;
    private int mishaScore = 0;
    private String statusKey = "gui.unclepetrovich.card.waiting";
    private boolean roundActive = false;

    public GuiCardGame(InventoryPlayer playerInv) {
        super(new ContainerCardGame(playerInv));
        this.xSize = 176;
        this.ySize = 192;
    }

    @Override
    public void initGui() {
        super.initGui();
        int x = this.guiLeft;
        int y = this.guiTop;
        this.buttonList.clear();
        btnBet = this.addButton(new GuiButton(0, x + 28, y + 84, 120, 20, I18n.format("gui.unclepetrovich.card.bet")));
        btnHit = this.addButton(new GuiButton(1, x + 12, y + 84, 72, 20, I18n.format("gui.unclepetrovich.card.hit")));
        btnStand = this.addButton(new GuiButton(2, x + 92, y + 84, 72, 20, I18n.format("gui.unclepetrovich.card.stand")));
        updateButtons();
    }

    private void updateButtons() {
        btnBet.visible = !roundActive;
        btnHit.visible = roundActive;
        btnStand.visible = roundActive;
    }

    public void updateState(String pCards, String mCards, int pScore, int mScore, String status, boolean active) {
        this.playerCards = pCards;
        this.mishaCards = mCards;
        this.playerScore = pScore;
        this.mishaScore = mScore;
        this.statusKey = status;
        this.roundActive = active;
        updateButtons();
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 0) {
            ModPacketHandler.INSTANCE.sendToServer(new PacketCardAction(PacketCardAction.ACTION_DEAL));
        } else if (button.id == 1) {
            ModPacketHandler.INSTANCE.sendToServer(new PacketCardAction(PacketCardAction.ACTION_HIT));
        } else if (button.id == 2) {
            ModPacketHandler.INSTANCE.sendToServer(new PacketCardAction(PacketCardAction.ACTION_STAND));
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        this.renderHoveredToolTip(mouseX, mouseY);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        this.fontRenderer.drawString(I18n.format("container.unclepetrovich.card_game"), 8, 6, 0xFFD700);
        this.fontRenderer.drawString(I18n.format("gui.unclepetrovich.card.misha") + " (" + mishaScore + "): " + mishaCards, 10, 42, 0xFFFFFF);
        this.fontRenderer.drawString(I18n.format("gui.unclepetrovich.card.player") + " (" + playerScore + "): " + playerCards, 10, 56, 0x55FF55);
        this.fontRenderer.drawString(I18n.format(statusKey), 10, 70, 0xFFFF55);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        int i = this.guiLeft;
        int j = this.guiTop;
        // Felt green card table background
        drawRect(i, j, i + xSize, j + ySize, 0xFF1B5E20);
        drawRect(i + 2, j + 2, i + xSize - 2, j + ySize - 2, 0xFF2E7D32);
        // Bet slot frame
        drawRect(i + 79, j + 17, i + 97, j + 35, 0xFF000000);
        drawRect(i + 80, j + 18, i + 96, j + 34, 0xFF8B8B8B);
        // Player inventory grid background
        drawRect(i + 7, j + 109, i + 169, j + 186, 0xFFC6C6C6);
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                drawRect(i + 8 + col * 18, j + 110 + row * 18, i + 24 + col * 18, j + 126 + row * 18, 0xFF8B8B8B);
        for (int col = 0; col < 9; col++)
            drawRect(i + 8 + col * 18, j + 168, i + 24 + col * 18, j + 184, 0xFF8B8B8B);
    }
}
