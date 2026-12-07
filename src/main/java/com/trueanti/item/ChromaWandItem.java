package com.trueanti.item;

import com.trueanti.TrueAntiMod;
import com.trueanti.shader.AntiShaderType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class ChromaWandItem extends Item {
    public ChromaWandItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        TrueAntiMod.WandSettings saved = stack.get(TrueAntiMod.WAND_SETTINGS.get());
        if (saved != null) {
            AntiShaderType shader = AntiShaderType.byId(saved.shaderId());
            tooltip.add(Component.literal(String.format("Shader: %s | #%06X | Light: %s",
                    shader.displayName(), saved.colorRgb(), saved.lit() ? "ON" : "OFF")));
        } else {
            tooltip.add(Component.translatable("tooltip.trueanti.chroma_wand"));
        }
    }
}
