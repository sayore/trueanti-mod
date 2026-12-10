package com.trueanti.client;

import net.minecraft.client.renderer.ShaderInstance;
import org.jetbrains.annotations.Nullable;

public final class TrueAntiShaders {
    private static @Nullable ShaderInstance antiblockShader;

    private TrueAntiShaders() {}

    public static void setAntiblockShader(@Nullable ShaderInstance shader) {
        antiblockShader = shader;
    }

    public static @Nullable ShaderInstance getAntiblockShader() {
        return antiblockShader;
    }

    public static @Nullable ShaderInstance getShader() {
        return antiblockShader;
    }
}
