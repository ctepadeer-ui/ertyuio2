package com.petrovich.mod.network;

import com.petrovich.mod.gui.GuiCardGame;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class PacketCardState implements IMessage {
    public String playerCards = "";
    public String mishaCards = "";
    public int playerScore = 0;
    public int mishaScore = 0;
    public String statusKey = "gui.unclepetrovich.card.waiting";
    public boolean active = false;

    public PacketCardState() {
    }

    public PacketCardState(String playerCards, String mishaCards, int playerScore, int mishaScore, String statusKey, boolean active) {
        this.playerCards = playerCards;
        this.mishaCards = mishaCards;
        this.playerScore = playerScore;
        this.mishaScore = mishaScore;
        this.statusKey = statusKey;
        this.active = active;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.playerCards = ByteBufUtils.readUTF8String(buf);
        this.mishaCards = ByteBufUtils.readUTF8String(buf);
        this.playerScore = buf.readInt();
        this.mishaScore = buf.readInt();
        this.statusKey = ByteBufUtils.readUTF8String(buf);
        this.active = buf.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        ByteBufUtils.writeUTF8String(buf, this.playerCards);
        ByteBufUtils.writeUTF8String(buf, this.mishaCards);
        buf.writeInt(this.playerScore);
        buf.writeInt(this.mishaScore);
        ByteBufUtils.writeUTF8String(buf, this.statusKey);
        buf.writeBoolean(this.active);
    }

    public static class Handler implements IMessageHandler<PacketCardState, IMessage> {
        @Override
        @SideOnly(Side.CLIENT)
        public IMessage onMessage(PacketCardState message, MessageContext ctx) {
            Minecraft.getMinecraft().addScheduledTask(() -> {
                if (Minecraft.getMinecraft().currentScreen instanceof GuiCardGame) {
                    GuiCardGame gui = (GuiCardGame) Minecraft.getMinecraft().currentScreen;
                    gui.updateState(message.playerCards, message.mishaCards, message.playerScore, message.mishaScore, message.statusKey, message.active);
                }
            });
            return null;
        }
    }
}
