package com.trueanti.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.trueanti.block.AntiblockBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class AntiblockRenderer implements BlockEntityRenderer<AntiblockBlockEntity> {
    public AntiblockRenderer(BlockEntityRendererProvider.Context ctx) {}

    @Override
    public int getViewDistance() {
        return 128;
    }

    @Override
    public void render(AntiblockBlockEntity be, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        Level level = be.getLevel();
        if (level == null) return;

        ShaderInstance shader = TrueAntiShaders.getAntiblockShader();
        if (shader != null) {
            var camUniform = shader.getUniform("CamPos");
            if (camUniform != null) {
                Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
                camUniform.set((float) cam.x, (float) cam.y, (float) cam.z);
            }
        }

        int rgb = be.getColorRgb();
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        float shaderU = (be.getShaderId() + 0.5f) / 32.0f;

        Matrix4f mat = poseStack.last().pose();
        VertexConsumer vc = bufferSource.getBuffer(TrueAntiRenderTypes.TRUEANTI_BLOCK);
        BlockPos pos = be.getBlockPos();

        if (shouldRenderFace(level, pos, Direction.UP, be)) {
            quad(vc, mat, 0, 1, 0, 0, 1, 1, 1, 1, 1, 1, 1, 0, r, g, b, shaderU);
        }
        if (shouldRenderFace(level, pos, Direction.DOWN, be)) {
            quad(vc, mat, 0, 0, 1, 0, 0, 0, 1, 0, 0, 1, 0, 1, r, g, b, shaderU);
        }
        if (shouldRenderFace(level, pos, Direction.NORTH, be)) {
            quad(vc, mat, 1, 1, 0, 1, 0, 0, 0, 0, 0, 0, 1, 0, r, g, b, shaderU);
        }
        if (shouldRenderFace(level, pos, Direction.SOUTH, be)) {
            quad(vc, mat, 0, 1, 1, 0, 0, 1, 1, 0, 1, 1, 1, 1, r, g, b, shaderU);
        }
        if (shouldRenderFace(level, pos, Direction.WEST, be)) {
            quad(vc, mat, 0, 1, 0, 0, 0, 0, 0, 0, 1, 0, 1, 1, r, g, b, shaderU);
        }
        if (shouldRenderFace(level, pos, Direction.EAST, be)) {
            quad(vc, mat, 1, 1, 1, 1, 0, 1, 1, 0, 0, 1, 1, 0, r, g, b, shaderU);
        }
    }

    private static boolean shouldRenderFace(Level level, BlockPos pos, Direction dir, AntiblockBlockEntity self) {
        BlockPos neighbor = pos.relative(dir);
        if (level.getBlockEntity(neighbor) instanceof AntiblockBlockEntity other) {
            return other.getShaderId() != self.getShaderId() || other.getColorRgb() != self.getColorRgb();
        }
        return true;
    }

    private static void quad(VertexConsumer vc, Matrix4f mat,
                             float x0, float y0, float z0,
                             float x1, float y1, float z1,
                             float x2, float y2, float z2,
                             float x3, float y3, float z3,
                             int r, int g, int b, float u) {
        // Strict POSITION_TEX_COLOR order for 1.20.1 BufferBuilder!
        vc.vertex(mat, x0, y0, z0).uv(u, 0f).color(r, g, b, 255).endVertex();
        vc.vertex(mat, x1, y1, z1).uv(u, 1f).color(r, g, b, 255).endVertex();
        vc.vertex(mat, x2, y2, z2).uv(u, 1f).color(r, g, b, 255).endVertex();
        vc.vertex(mat, x3, y3, z3).uv(u, 0f).color(r, g, b, 255).endVertex();
    }
}
