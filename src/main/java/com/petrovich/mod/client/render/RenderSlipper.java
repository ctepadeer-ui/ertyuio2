package com.petrovich.mod.client.render;

import com.petrovich.mod.entity.EntitySlipper;
import com.petrovich.mod.init.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderSnowball;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class RenderSlipper extends RenderSnowball<EntitySlipper> {
    public RenderSlipper(RenderManager manager) {
        super(manager, ModItems.PETROVICH_SLIPPER, Minecraft.getMinecraft().getRenderItem());
    }
}
