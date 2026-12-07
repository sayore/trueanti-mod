package com.trueanti.client;

import com.trueanti.TrueAntiMod;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.io.IOException;

@Mod(value = TrueAntiMod.MOD_ID, dist = Dist.CLIENT)
public class TrueAntiClientMod {
    public TrueAntiClientMod(IEventBus modEventBus) {
        modEventBus.addListener(this::registerShaders);
        modEventBus.addListener(this::registerRenderers);
        modEventBus.addListener(this::registerItemColors);

        if (Boolean.getBoolean("trueanti.visualTest")) {
            NeoForge.EVENT_BUS.register(new VisualTestRunner());
        }
    }

    private void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((ItemStack stack, int tintIndex) -> {
            if (tintIndex != 0) return 0xFFFFFFFF;
            TrueAntiMod.WandSettings saved = stack.get(TrueAntiMod.WAND_SETTINGS.get());
            return saved != null ? (0xFF000000 | saved.colorRgb()) : 0xFFFFFFFF;
        }, TrueAntiMod.ANTIBLOCK_ITEM.get());
    }

    private void registerShaders(RegisterShadersEvent event) {
        try {
            TrueAntiShaders.onRegisterShaders(event);
        } catch (IOException e) {
            throw new RuntimeException("Failed to register TrueAnti core shader", e);
        }
    }

    private void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(TrueAntiMod.ANTIBLOCK_BE.get(), AntiblockRenderer::new);
    }
}
