package com.petrovich.mod.network;

import com.petrovich.mod.gui.ContainerCardGame;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketCardAction implements IMessage {
    public static final int ACTION_DEAL = 0;
    public static final int ACTION_HIT = 1;
    public static final int ACTION_STAND = 2;

    private int action;

    public PacketCardAction() {
    }

    public PacketCardAction(int action) {
        this.action = action;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.action = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.action);
    }

    public static class Handler implements IMessageHandler<PacketCardAction, IMessage> {
        @Override
        public IMessage onMessage(PacketCardAction message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> {
                if (player.openContainer instanceof ContainerCardGame) {
                    ContainerCardGame container = (ContainerCardGame) player.openContainer;
                    switch (message.action) {
                        case ACTION_DEAL:
                            container.startRound(player);
                            break;
                        case ACTION_HIT:
                            container.playerHit(player);
                            break;
                        case ACTION_STAND:
                            container.playerStand(player);
                            break;
                        default:
                            break;
                    }
                }
            });
            return null;
        }
    }
}
