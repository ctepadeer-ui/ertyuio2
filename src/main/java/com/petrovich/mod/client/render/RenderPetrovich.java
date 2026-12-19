package com.petrovich.mod.client.render;

import com.petrovich.mod.Reference;
import com.petrovich.mod.entity.EntityPetrovich;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class RenderPetrovich extends RenderLiving<EntityPetrovich> {

    private static final ResourceLocation TEXTURE = new ResourceLocation(Reference.MOD_ID, "textures/entity/petrovich.png");

    public RenderPetrovich(RenderManager manager) {
        super(manager, new ModelBiped(0.0F, 0.0F, 64, 64), 0.6F);
    }

    @Override
    protected void preRenderCallback(EntityPetrovich entity, float partialTickTime) {
        GlStateManager.scale(1.15F, 1.15F, 1.15F);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityPetrovich entity) {
        return TEXTURE;
    }
}
