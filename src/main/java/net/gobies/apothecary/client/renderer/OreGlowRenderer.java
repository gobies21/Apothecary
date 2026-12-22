package net.gobies.apothecary.client.renderer;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.gobies.apothecary.Apothecary;
import net.gobies.apothecary.effect.Spelunker;
import net.gobies.apothecary.init.AEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

@EventBusSubscriber(modid = Apothecary.MOD_ID, value = Dist.CLIENT)
public class OreGlowRenderer {

    private static VertexBuffer buffer = null;

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (Spelunker.GLOWING_EDGES.isEmpty()) return;
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_CUTOUT_BLOCKS) return;

        Player player = Minecraft.getInstance().player;
        if (player == null || !player.hasEffect(AEffects.Spelunker)) {
            clearGlow();
            return;
        }

        if (Spelunker.DIRTY_BUFFER) {
            Spelunker.DIRTY_BUFFER = false;
            rebuildBuffer();
        }

        if (buffer != null) {
            drawBuffer(event);
        }
    }

    private static void clearGlow() {
        Spelunker.GLOWING_EDGES.clear();
        if (buffer != null) {
            buffer.close();
            buffer = null;
        }
    }

    private static void rebuildBuffer() {
        if (Spelunker.GLOWING_EDGES.isEmpty()) {
            clearGlow();
            return;
        }

        if (buffer == null) {
            buffer = new VertexBuffer(VertexBuffer.Usage.DYNAMIC);
        }

        BufferBuilder builder = Tesselator.getInstance().begin(VertexFormat.Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR);

        for (Spelunker.OutlineEdge edge : Spelunker.GLOWING_EDGES) {
            addEdges(builder, edge);
        }

        OreGlowRenderer.buffer.bind();
        OreGlowRenderer.buffer.upload(builder.buildOrThrow());
        VertexBuffer.unbind();
    }

    private static void addEdges(BufferBuilder builder, Spelunker.OutlineEdge edge) {
        int color = edge.color();
        int r = FastColor.ARGB32.red(color);
        int g = FastColor.ARGB32.green(color);
        int b = FastColor.ARGB32.blue(color);

        builder.addVertex(edge.x1(), edge.y1(), edge.z1()).setColor(r, g, b, 255);
        builder.addVertex(edge.x2(), edge.y2(), edge.z2()).setColor(r, g, b, 255);
    }

    private static void drawBuffer(RenderLevelStageEvent event) {
        PoseStack poseStack = event.getPoseStack();
        Vec3 cameraPos = event.getCamera().getPosition();

        poseStack.pushPose();
        poseStack.mulPose(event.getModelViewMatrix());
        poseStack.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);

        buffer.bind();
        if (GameRenderer.getPositionColorShader() != null) {
            buffer.drawWithShader(poseStack.last().pose(), event.getProjectionMatrix(), GameRenderer.getPositionColorShader());
        }
        VertexBuffer.unbind();

        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
        poseStack.popPose();
    }
}