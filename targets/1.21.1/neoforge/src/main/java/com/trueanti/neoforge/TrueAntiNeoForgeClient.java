package com.trueanti.neoforge;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.trueanti.client.AntiblockRenderer;
import com.trueanti.client.AntiblockScreen;
import com.trueanti.client.TrueAntiShaders;
import com.trueanti.platform.TrueAntiClientHooks;
import com.trueanti.platform.TrueAntiPlatform;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.io.IOException;

@Mod(value = TrueAntiPlatform.MOD_ID, dist = Dist.CLIENT)
public class TrueAntiNeoForgeClient {
    public TrueAntiNeoForgeClient(IEventBus modEventBus) {
        TrueAntiClientHooks.setOpenScreenHandler(AntiblockScreen::openFor);
        modEventBus.addListener(this::registerShaders);
        modEventBus.addListener(this::registerRenderers);
        modEventBus.addListener(this::registerItemColors);
        if (Boolean.getBoolean("trueanti.visualTest")) {
            NeoForge.EVENT_BUS.register(new VisualTestRunner());
        }
    }

    private void registerShaders(RegisterShadersEvent event) {
        try {
            event.registerShader(
                    new ShaderInstance(
                            event.getResourceProvider(),
                            ResourceLocation.fromNamespaceAndPath(TrueAntiPlatform.MOD_ID, "rendertype_trueanti"),
                            DefaultVertexFormat.POSITION_TEX_COLOR
                    ),
                    TrueAntiShaders::setAntiblockShader
            );
        } catch (IOException e) {
            throw new RuntimeException("Failed to load TrueAnti core shader", e);
        }
    }

    private void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(TrueAntiPlatform.antiblockBe(), AntiblockRenderer::new);
    }

    private void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> {
            if (tintIndex != 0) return 0xFFFFFFFF;
            TrueAntiPlatform.WandSettings saved = stack.get(TrueAntiPlatform.wandSettingsType());
            if (saved != null) {
                return 0xFF000000 | (saved.colorRgb() & 0xFFFFFF);
            }
            return 0xFFFFFFFF;
        }, TrueAntiPlatform.antiblockItem());
    }
}
