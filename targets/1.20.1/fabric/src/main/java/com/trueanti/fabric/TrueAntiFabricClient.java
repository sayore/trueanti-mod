package com.trueanti.fabric;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.trueanti.client.AntiblockRenderer;
import com.trueanti.client.AntiblockScreen;
import com.trueanti.client.TrueAntiShaders;
import com.trueanti.network.UpdateAntiblockPayload;
import com.trueanti.platform.TrueAntiClientHooks;
import com.trueanti.platform.TrueAntiPlatform;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.CoreShaderRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public class TrueAntiFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        TrueAntiClientHooks.setOpenScreenHandler(AntiblockScreen::openFor);
        TrueAntiFabric.setClientSender(payload -> {
            FriendlyByteBuf buf = PacketByteBufs.create();
            payload.encode(buf);
            ClientPlayNetworking.send(UpdateAntiblockPayload.ID, buf);
        });

        CoreShaderRegistrationCallback.EVENT.register(ctx -> ctx.register(
                new ResourceLocation(TrueAntiPlatform.MOD_ID, "rendertype_trueanti"),
                DefaultVertexFormat.POSITION_TEX_COLOR,
                TrueAntiShaders::setAntiblockShader
        ));

        BlockEntityRenderers.register(TrueAntiPlatform.antiblockBe(), AntiblockRenderer::new);

        ColorProviderRegistry.ITEM.register((stack, tintIndex) -> {
            if (tintIndex != 0) return 0xFFFFFFFF;
            TrueAntiPlatform.WandSettings saved = TrueAntiPlatform.WandSettings.fromStack(stack);
            if (saved != null) {
                return 0xFF000000 | (saved.colorRgb() & 0xFFFFFF);
            }
            return 0xFFFFFFFF;
        }, TrueAntiPlatform.antiblockItem());
    }
}
