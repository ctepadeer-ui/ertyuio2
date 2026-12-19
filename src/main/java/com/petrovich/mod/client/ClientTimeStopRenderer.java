package com.petrovich.mod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class ClientTimeStopRenderer {

    public static final ClientTimeStopRenderer INSTANCE = new ClientTimeStopRenderer();

    private boolean active = false;
    private double originX, originY, originZ;
    private float maxRadius = 40.0F;
    private int ticksElapsed = 0;
    private int totalTicks = 160;
    private long frozenWorldTime = -1;

    public void start(double x, double y, double z, float radius, int durationTicks) {
        this.active = true;
        this.originX = x;
        this.originY = y;
        this.originZ = z;
        this.maxRadius = radius;
        this.ticksElapsed = 0;
        this.totalTicks = durationTicks;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.world != null) {
            this.frozenWorldTime = mc.world.getWorldTime();
        }
    }

    public void stop() {
        this.active = false;
        this.frozenWorldTime = -1;
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (!active || event.phase != TickEvent.Phase.END) return;
        ticksElapsed++;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.world != null && frozenWorldTime >= 0) {
            mc.world.setWorldTime(frozenWorldTime);
        }
        if (ticksElapsed >= totalTicks) {
            stop();
        }
    }

    @SubscribeEvent
    public void onFogColor(EntityViewRenderEvent.FogColors event) {
        if (!active) return;
        event.setRed(0.08F);
        event.setGreen(0.14F);
        event.setBlue(0.35F);
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (!active || event.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        ScaledResolution sr = event.getResolution();
        GlStateManager.enableBlend();
        // Cinematic dark-blue/indigo freeze tint
        Gui.drawRect(0, 0, sr.getScaledWidth(), sr.getScaledHeight(), 0x3A0A1B4D);
        GlStateManager.disableBlend();
    }

    @SubscribeEvent
    public void onRenderWorldLast(RenderWorldLastEvent event) {
        if (!active) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null) return;

        float pt = event.getPartialTicks();
        double camX = mc.player.lastTickPosX + (mc.player.posX - mc.player.lastTickPosX) * pt;
        double camY = mc.player.lastTickPosY + (mc.player.posY - mc.player.lastTickPosY) * pt;
        double camZ = mc.player.lastTickPosZ + (mc.player.posZ - mc.player.lastTickPosZ) * pt;

        float expandProgress = Math.min(1.0F, (ticksElapsed + pt) / 20.0F);
        float radius = maxRadius * expandProgress;

        GlStateManager.pushMatrix();
        GlStateManager.translate(originX - camX, originY - camY, originZ - camZ);
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.disableCull();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);

        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuffer();
        int slices = 24;
        int stacks = 12;
        buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        for (int i = 0; i < stacks; i++) {
            double phi0 = Math.PI * ((double) i / stacks - 0.5);
            double phi1 = Math.PI * ((double) (i + 1) / stacks - 0.5);
            for (int j = 0; j < slices; j++) {
                double th0 = 2.0 * Math.PI * j / slices;
                double th1 = 2.0 * Math.PI * (j + 1) / slices;

                addSphereVertex(buf, radius, phi0, th0);
                addSphereVertex(buf, radius, phi0, th1);
                addSphereVertex(buf, radius, phi1, th1);
                addSphereVertex(buf, radius, phi1, th0);
            }
        }
        tess.draw();

        GlStateManager.disableBlend();
        GlStateManager.enableCull();
        GlStateManager.enableLighting();
        GlStateManager.enableTexture2D();
        GlStateManager.popMatrix();
    }

    private void addSphereVertex(BufferBuilder buf, float r, double phi, double theta) {
        double x = r * Math.cos(phi) * Math.cos(theta);
        double y = r * Math.sin(phi);
        double z = r * Math.cos(phi) * Math.sin(theta);
        buf.pos(x, y, z).color(0.35F, 0.55F, 1.0F, 0.14F).endVertex();
    }
}
