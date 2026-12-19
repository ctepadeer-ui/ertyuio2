package com.petrovich.mod.client.render;

import com.petrovich.mod.Reference;
import com.petrovich.mod.entity.EntityMutantMosquito;
import net.minecraft.client.model.ModelBat;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class RenderMutantMosquito extends RenderLiving<EntityMutantMosquito> {

    private static final ResourceLocation TEXTURE = new ResourceLocation(Reference.MOD_ID, "textures/entity/mutant_mosquito.png");

    public RenderMutantMosquito(RenderManager manager) {
        super(manager, new ModelBat(), 0.35F);
    }

    @Override
    protected void preRenderCallback(EntityMutantMosquito entity, float partialTickTime) {
        GlStateManager.scale(0.9F, 0.9F, 0.9F);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityMutantMosquito entity) {
        return TEXTURE;
    }
}
