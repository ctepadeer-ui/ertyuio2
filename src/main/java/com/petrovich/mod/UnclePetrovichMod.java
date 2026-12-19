package com.petrovich.mod;

import com.petrovich.mod.event.ModEventHandler;
import com.petrovich.mod.event.TimeStopManager;
import com.petrovich.mod.gui.GuiHandler;
import com.petrovich.mod.init.ModCreativeTab;
import com.petrovich.mod.network.ModPacketHandler;
import com.petrovich.mod.proxy.CommonProxy;
import com.petrovich.mod.tile.TileEntityGarageGrill;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.Mod.Instance;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStoppingEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.registry.GameRegistry;

@Mod(modid = Reference.MOD_ID, name = Reference.NAME, version = Reference.VERSION, acceptedMinecraftVersions = Reference.ACCEPTED_VERSIONS)
public class UnclePetrovichMod {

    @Instance(Reference.MOD_ID)
    public static UnclePetrovichMod instance;

    @SidedProxy(clientSide = Reference.CLIENT_PROXY, serverSide = Reference.SERVER_PROXY)
    public static CommonProxy proxy;

    public static final CreativeTabs TAB = new ModCreativeTab();

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        ModPacketHandler.init();
        GameRegistry.registerTileEntity(TileEntityGarageGrill.class, new ResourceLocation(Reference.MOD_ID, "garage_grill"));
        proxy.preInit(event);
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {
        NetworkRegistry.INSTANCE.registerGuiHandler(instance, new GuiHandler());
        MinecraftForge.EVENT_BUS.register(new ModEventHandler());
        MinecraftForge.EVENT_BUS.register(TimeStopManager.INSTANCE);
        proxy.init(event);
    }

    @EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        proxy.postInit(event);
    }

    @EventHandler
    public void serverStopping(FMLServerStoppingEvent event) {
        TimeStopManager.INSTANCE.clearAll();
    }
}
