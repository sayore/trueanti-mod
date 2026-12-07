package com.trueanti.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.trueanti.TrueAntiMod;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;

import java.io.IOException;

public final class TrueAntiShaders {
    private static ShaderInstance trueAntiShader;

    private TrueAntiShaders() {}

    public static void onRegisterShaders(RegisterShadersEvent event) throws IOException {
        event.registerShader(
                new ShaderInstance(
                        event.getResourceProvider(),
                        ResourceLocation.fromNamespaceAndPath(TrueAntiMod.MOD_ID, "rendertype_trueanti"),
                        DefaultVertexFormat.POSITION_TEX_COLOR
                ),
                instance -> trueAntiShader = instance
        );
    }

    public static ShaderInstance getShader() {
        return trueAntiShader;
    }
}
