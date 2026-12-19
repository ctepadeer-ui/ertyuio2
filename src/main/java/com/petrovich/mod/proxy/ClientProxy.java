package com.petrovich.mod.proxy;

import com.petrovich.mod.client.ClientTimeStopRenderer;
import com.petrovich.mod.client.render.RenderEmptyBottle;
import com.petrovich.mod.client.render.RenderMutantMosquito;
import com.petrovich.mod.client.render.RenderOrbitalBeam;
import com.petrovich.mod.client.render.RenderPetrovich;
import com.petrovich.mod.client.render.RenderSlipper;
import com.petrovich.mod.client.render.RenderUncleMisha;
import com.petrovich.mod.entity.EntityEmptyBottle;
import com.petrovich.mod.entity.EntityMutantMosquito;
import com.petrovich.mod.entity.EntityOrbitalBeam;
import com.petrovich.mod.entity.EntityPetrovich;
import com.petrovich.mod.entity.EntitySlipper;
import com.petrovich.mod.entity.EntityUncleMisha;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

public class ClientProxy extends CommonProxy {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        RenderingRegistry.registerEntityRenderingHandler(EntityPetrovich.class, RenderPetrovich::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityUncleMisha.class, RenderUncleMisha::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityMutantMosquito.class, RenderMutantMosquito::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityEmptyBottle.class, RenderEmptyBottle::new);
        RenderingRegistry.registerEntityRenderingHandler(EntitySlipper.class, RenderSlipper::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityOrbitalBeam.class, RenderOrbitalBeam::new);
    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
        MinecraftForge.EVENT_BUS.register(ClientTimeStopRenderer.INSTANCE);
    }

    @Override
    public void registerItemRenderer(Item item, int meta, String id) {
        ModelLoader.setCustomModelResourceLocation(item, meta, new ModelResourceLocation(item.getRegistryName(), id));
    }
}
