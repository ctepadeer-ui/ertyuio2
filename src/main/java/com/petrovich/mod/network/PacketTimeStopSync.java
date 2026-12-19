package com.petrovich.mod.network;

import com.petrovich.mod.client.ClientTimeStopRenderer;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class PacketTimeStopSync implements IMessage {
    private boolean active;
    private double x, y, z;
    private float radius;
    private int durationTicks;

    public PacketTimeStopSync() {
    }

    public PacketTimeStopSync(boolean active, double x, double y, double z, float radius, int durationTicks) {
        this.active = active;
        this.x = x;
        this.y = y;
        this.z = z;
        this.radius = radius;
        this.durationTicks = durationTicks;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.active = buf.readBoolean();
        this.x = buf.readDouble();
        this.y = buf.readDouble();
        this.z = buf.readDouble();
        this.radius = buf.readFloat();
        this.durationTicks = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeBoolean(this.active);
        buf.writeDouble(this.x);
        buf.writeDouble(this.y);
        buf.writeDouble(this.z);
        buf.writeFloat(this.radius);
        buf.writeInt(this.durationTicks);
    }

    public static class Handler implements IMessageHandler<PacketTimeStopSync, IMessage> {
        @Override
        @SideOnly(Side.CLIENT)
        public IMessage onMessage(PacketTimeStopSync message, MessageContext ctx) {
            Minecraft.getMinecraft().addScheduledTask(() -> {
                if (message.active) {
                    ClientTimeStopRenderer.INSTANCE.start(message.x, message.y, message.z, message.radius, message.durationTicks);
                } else {
                    ClientTimeStopRenderer.INSTANCE.stop();
                }
            });
            return null;
        }
    }
}
