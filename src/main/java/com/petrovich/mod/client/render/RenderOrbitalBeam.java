package com.petrovich.mod.client.render;

import com.petrovich.mod.entity.EntityOrbitalBeam;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class RenderOrbitalBeam extends Render<EntityOrbitalBeam> {

    public RenderOrbitalBeam(RenderManager manager) {
        super(manager);
    }

    @Override
    public void doRender(EntityOrbitalBeam entity, double x, double y, double z, float entityYaw, float partialTicks) {
        if (!entity.isFiring()) {
            return;
        }
        float height = (float) Math.max(40.0D, 255.0D - entity.posY);
        float bottom = -16.0F;

        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.disableCull();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);

        // Outer translucent blue/cyan glow (radius 2.5 blocks)
        drawCylinder(2.5F, bottom, height, 0.1F, 0.75F, 1.0F, 0.45F);
        // Blinding white core inside
        drawCylinder(0.95F, bottom, height, 1.0F, 1.0F, 1.0F, 0.92F);

        GlStateManager.disableBlend();
        GlStateManager.enableCull();
        GlStateManager.enableLighting();
        GlStateManager.enableTexture2D();
        GlStateManager.popMatrix();
    }

    private void drawCylinder(float radius, float yMin, float yMax, float r, float g, float b, float a) {
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuffer();
        int segs = 16;
        buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        for (int i = 0; i < segs; i++) {
            double a0 = 2.0 * Math.PI * i / segs;
            double a1 = 2.0 * Math.PI * (i + 1) / segs;
            double x0 = Math.cos(a0) * radius;
            double z0 = Math.sin(a0) * radius;
            double x1 = Math.cos(a1) * radius;
            double z1 = Math.sin(a1) * radius;

            buf.pos(x0, yMin, z0).color(r, g, b, a).endVertex();
            buf.pos(x1, yMin, z1).color(r, g, b, a).endVertex();
            buf.pos(x1, yMax, z1).color(r, g, b, a * 0.6F).endVertex();
            buf.pos(x0, yMax, z0).color(r, g, b, a * 0.6F).endVertex();
        }
        tess.draw();
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityOrbitalBeam entity) {
        return null;
    }
}
