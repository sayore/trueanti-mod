package com.trueanti.compat.jade;

import com.trueanti.platform.TrueAntiPlatform;
import com.trueanti.block.AntiblockBlockEntity;
import com.trueanti.shader.AntiShaderType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum AntiblockJadeProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
    INSTANCE;

    private static final ResourceLocation UID =
            ResourceLocation.fromNamespaceAndPath(TrueAntiPlatform.MOD_ID, "antiblock_info");

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (accessor.getBlockEntity() instanceof AntiblockBlockEntity be) {
            data.putInt("ColorRgb", be.getColorRgb());
            data.putInt("ShaderId", be.getShaderId());
            data.putBoolean("Lit", be.isLit());
        }
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        int shaderId = data.contains("ShaderId") ? data.getInt("ShaderId") : 0;
        int colorRgb = data.contains("ColorRgb") ? data.getInt("ColorRgb") : 0xFFFFFF;
        boolean lit = !data.contains("Lit") || data.getBoolean("Lit");

        AntiShaderType shader = AntiShaderType.byId(shaderId);
        tooltip.add(Component.translatable("jade.trueanti.shader",
                shader.id(), shader.displayName(), shader.category().label()));
        tooltip.add(Component.translatable("jade.trueanti.color",
                String.format("#%06X", colorRgb)));
        tooltip.add(Component.translatable(lit ? "jade.trueanti.light_on" : "jade.trueanti.light_off"));
    }
}
