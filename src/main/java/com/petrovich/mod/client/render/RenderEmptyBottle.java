package com.petrovich.mod.client.render;

import com.petrovich.mod.entity.EntityEmptyBottle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderSnowball;
import net.minecraft.init.Items;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class RenderEmptyBottle extends RenderSnowball<EntityEmptyBottle> {
    public RenderEmptyBottle(RenderManager manager) {
        super(manager, Items.GLASS_BOTTLE, Minecraft.getMinecraft().getRenderItem());
    }
}
