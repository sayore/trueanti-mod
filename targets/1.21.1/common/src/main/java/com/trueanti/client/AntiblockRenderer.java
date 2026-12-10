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
    public AntiblockRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public int getViewDistance() {
        return 128;
    }

    @Override
    public void render(AntiblockBlockEntity be, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        ShaderInstance shader = TrueAntiShaders.getShader();
        if (shader != null) {
            Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
            var camUniform = shader.getUniform("CamPos");
            if (camUniform != null) {
                camUniform.set((float) (cam.x % 256.0), (float) (cam.y % 256.0), (float) (cam.z % 256.0));
            }
        }

        VertexConsumer vc = bufferSource.getBuffer(TrueAntiRenderTypes.TRUEANTI_BLOCK);
        Matrix4f mat = poseStack.last().pose();

        int rgb = be.getColorRgb();
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        float shaderU = (float) be.getShaderId();

        Level level = be.getLevel();
        BlockPos pos = be.getBlockPos();

        // Emit only visible faces (cull faces touching an identical antiblock)
        if (shouldRenderFace(level, pos, Direction.NORTH, be)) {
            quad(vc, mat, r, g, b, shaderU, 0,
                    1, 0, 0,  0, 0, 0,  0, 1, 0,  1, 1, 0);
        }
        if (shouldRenderFace(level, pos, Direction.SOUTH, be)) {
            quad(vc, mat, r, g, b, shaderU, 1,
                    0, 0, 1,  1, 0, 1,  1, 1, 1,  0, 1, 1);
        }
        if (shouldRenderFace(level, pos, Direction.WEST, be)) {
            quad(vc, mat, r, g, b, shaderU, 2,
                    0, 0, 0,  0, 0, 1,  0, 1, 1,  0, 1, 0);
        }
        if (shouldRenderFace(level, pos, Direction.EAST, be)) {
            quad(vc, mat, r, g, b, shaderU, 3,
                    1, 0, 1,  1, 0, 0,  1, 1, 0,  1, 1, 1);
        }
        if (shouldRenderFace(level, pos, Direction.DOWN, be)) {
            quad(vc, mat, r, g, b, shaderU, 4,
                    0, 0, 0,  1, 0, 0,  1, 0, 1,  0, 0, 1);
        }
        if (shouldRenderFace(level, pos, Direction.UP, be)) {
            quad(vc, mat, r, g, b, shaderU, 5,
                    0, 1, 1,  1, 1, 1,  1, 1, 0,  0, 1, 0);
        }
    }

    private static boolean shouldRenderFace(Level level, BlockPos pos, Direction dir, AntiblockBlockEntity self) {
        if (level == null) return true;
        BlockPos neighborPos = pos.relative(dir);
        if (level.getBlockEntity(neighborPos) instanceof AntiblockBlockEntity other) {
            return other.getShaderId() != self.getShaderId() || other.getColorRgb() != self.getColorRgb();
        }
        return true;
    }

    private static void quad(VertexConsumer vc, Matrix4f mat, int r, int g, int b, float u, float v,
                             float x0, float y0, float z0,
                             float x1, float y1, float z1,
                             float x2, float y2, float z2,
                             float x3, float y3, float z3) {
        vc.addVertex(mat, x0, y0, z0).setColor(r, g, b, 255).setUv(u, v);
        vc.addVertex(mat, x1, y1, z1).setColor(r, g, b, 255).setUv(u, v);
        vc.addVertex(mat, x2, y2, z2).setColor(r, g, b, 255).setUv(u, v);
        vc.addVertex(mat, x3, y3, z3).setColor(r, g, b, 255).setUv(u, v);
    }
}
