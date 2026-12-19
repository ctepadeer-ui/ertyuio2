package com.petrovich.mod.network;

import com.petrovich.mod.Reference;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

public class ModPacketHandler {
    public static final SimpleNetworkWrapper INSTANCE = NetworkRegistry.INSTANCE.newSimpleChannel(Reference.MOD_ID);
    private static int packetId = 0;

    public static void init() {
        INSTANCE.registerMessage(PacketCardAction.Handler.class, PacketCardAction.class, packetId++, Side.SERVER);
        INSTANCE.registerMessage(PacketCardState.Handler.class, PacketCardState.class, packetId++, Side.CLIENT);
        INSTANCE.registerMessage(PacketTimeStopSync.Handler.class, PacketTimeStopSync.class, packetId++, Side.CLIENT);
    }
}
