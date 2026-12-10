package com.trueanti.item;

import com.trueanti.platform.TrueAntiPlatform;
import com.trueanti.shader.AntiShaderType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ChromaWandItem extends Item {
    public ChromaWandItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        TrueAntiPlatform.WandSettings saved = TrueAntiPlatform.WandSettings.fromStack(stack);
        if (saved != null) {
            AntiShaderType shader = AntiShaderType.byId(saved.shaderId());
            tooltip.add(Component.literal(String.format("Shader: %s | #%06X | Light: %s",
                    shader.displayName(), saved.colorRgb(), saved.lit() ? "ON" : "OFF")));
        } else {
            tooltip.add(Component.translatable("tooltip.trueanti.chroma_wand"));
        }
    }
}
