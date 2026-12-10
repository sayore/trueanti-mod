package com.trueanti.item;

import com.trueanti.platform.TrueAntiPlatform;
import com.trueanti.shader.AntiShaderType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class AntiblockBlockItem extends BlockItem {
    public AntiblockBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        TrueAntiPlatform.WandSettings saved = TrueAntiPlatform.WandSettings.fromStack(stack);
        if (saved != null) {
            AntiShaderType shader = AntiShaderType.byId(saved.shaderId());
            return Component.literal("True Antiblock — " + shader.displayName());
        }
        return super.getName(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        TrueAntiPlatform.WandSettings saved = TrueAntiPlatform.WandSettings.fromStack(stack);
        if (saved != null) {
            AntiShaderType shader = AntiShaderType.byId(saved.shaderId());
            tooltip.add(Component.literal(String.format("Shader: %s | #%06X | Light: %s",
                    shader.displayName(), saved.colorRgb(), saved.lit() ? "ON" : "OFF")));
        }
    }
}
