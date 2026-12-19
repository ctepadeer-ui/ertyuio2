package com.petrovich.mod.client.render;

import com.petrovich.mod.Reference;
import com.petrovich.mod.entity.EntityUncleMisha;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class RenderUncleMisha extends RenderLiving<EntityUncleMisha> {

    private static final ResourceLocation TEXTURE = new ResourceLocation(Reference.MOD_ID, "textures/entity/uncle_misha.png");

    public RenderUncleMisha(RenderManager manager) {
        super(manager, new ModelBiped(0.0F, 0.0F, 64, 64), 0.5F);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityUncleMisha entity) {
        return TEXTURE;
    }
}
