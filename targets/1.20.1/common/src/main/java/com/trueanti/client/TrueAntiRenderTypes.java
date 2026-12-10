package com.trueanti.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;

import java.lang.reflect.Method;

public final class TrueAntiRenderTypes extends RenderType {
    private TrueAntiRenderTypes(String name, VertexFormat format, VertexFormat.Mode mode,
                                int bufferSize, boolean affectsCrumbling, boolean sortOnUpload,
                                Runnable setupState, Runnable clearState) {
        super(name, format, mode, bufferSize, affectsCrumbling, sortOnUpload, setupState, clearState);
    }

    private static final RenderStateShard.ShaderStateShard TRUEANTI_SHADER =
            new RenderStateShard.ShaderStateShard(TrueAntiShaders::getShader);

    public static final RenderType TRUEANTI_BLOCK = createSafe(
            "trueanti_block",
            DefaultVertexFormat.POSITION_TEX_COLOR,
            VertexFormat.Mode.QUADS,
            786432,
            false,
            false,
            CompositeState.builder()
                    .setShaderState(TRUEANTI_SHADER)
                    .setTransparencyState(NO_TRANSPARENCY)
                    .setLightmapState(NO_LIGHTMAP)
                    .setOverlayState(NO_OVERLAY)
                    .setCullState(CULL)
                    .createCompositeState(false)
    );

    private static RenderType createSafe(String name, VertexFormat format, VertexFormat.Mode mode,
                                         int bufferSize, boolean affectsCrumbling, boolean sortOnUpload,
                                         CompositeState state) {
        for (Method m : RenderType.class.getDeclaredMethods()) {
            if (m.getParameterCount() == 7
                    && m.getReturnType().isAssignableFrom(RenderType.class)
                    && m.getParameterTypes()[0] == String.class
                    && m.getParameterTypes()[1] == VertexFormat.class
                    && m.getParameterTypes()[6] == CompositeState.class) {
                try {
                    m.setAccessible(true);
                    return (RenderType) m.invoke(null, name, format, mode, bufferSize, affectsCrumbling, sortOnUpload, state);
                } catch (Exception e) {
                    throw new RuntimeException("Failed to create TrueAnti RenderType", e);
                }
            }
        }
        throw new IllegalStateException("Could not find RenderType.create(7 args)");
    }
}
