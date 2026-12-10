package com.trueanti.platform;

import com.trueanti.block.AntiblockBlock;
import com.trueanti.block.AntiblockBlockEntity;
import com.trueanti.item.ChromaWandItem;
import com.trueanti.recipe.AntiblockStonecuttingRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public final class TrueAntiPlatform {
    public static final String MOD_ID = "trueanti";
    public static final String NBT_SETTINGS_KEY = "TrueAntiSettings";

    public record WandSettings(int colorRgb, int shaderId, boolean lit) {
        public CompoundTag toTag() {
            CompoundTag tag = new CompoundTag();
            tag.putInt("ColorRgb", colorRgb);
            tag.putInt("ShaderId", shaderId);
            tag.putBoolean("Lit", lit);
            return tag;
        }

        public static @Nullable WandSettings fromStack(ItemStack stack) {
            CompoundTag tag = stack.getTag();
            if (tag == null || !tag.contains(NBT_SETTINGS_KEY)) return null;
            CompoundTag s = tag.getCompound(NBT_SETTINGS_KEY);
            return new WandSettings(
                    s.contains("ColorRgb") ? s.getInt("ColorRgb") : 0xFFFFFF,
                    s.getInt("ShaderId"),
                    !s.contains("Lit") || s.getBoolean("Lit")
            );
        }

        public static void writeToStack(ItemStack stack, WandSettings settings) {
            stack.getOrCreateTag().put(NBT_SETTINGS_KEY, settings.toTag());
        }
    }

    public interface Bridge {
        void sendUpdateAntiblock(BlockPos pos, int colorRgb, int shaderId, boolean lit);
        @Nullable DyeColor getDyeColor(ItemStack stack);
    }

    private static Supplier<AntiblockBlock> antiblock;
    private static Supplier<BlockItem> antiblockItem;
    private static Supplier<Item> micronanoGlowstone;
    private static Supplier<ChromaWandItem> chromaWand;
    private static Supplier<BlockEntityType<AntiblockBlockEntity>> antiblockBe;
    private static Supplier<RecipeSerializer<AntiblockStonecuttingRecipe>> stonecuttingSerializer;
    private static Bridge bridge;

    private TrueAntiPlatform() {}

    public static void init(
            Supplier<AntiblockBlock> antiblockSup,
            Supplier<BlockItem> antiblockItemSup,
            Supplier<Item> micronanoSup,
            Supplier<ChromaWandItem> chromaWandSup,
            Supplier<BlockEntityType<AntiblockBlockEntity>> antiblockBeSup,
            Supplier<RecipeSerializer<AntiblockStonecuttingRecipe>> stonecuttingSup,
            Bridge platformBridge
    ) {
        antiblock = antiblockSup;
        antiblockItem = antiblockItemSup;
        micronanoGlowstone = micronanoSup;
        chromaWand = chromaWandSup;
        antiblockBe = antiblockBeSup;
        stonecuttingSerializer = stonecuttingSup;
        bridge = platformBridge;
    }

    public static AntiblockBlock antiblock() { return antiblock.get(); }
    public static BlockItem antiblockItem() { return antiblockItem.get(); }
    public static Item micronanoGlowstone() { return micronanoGlowstone.get(); }
    public static ChromaWandItem chromaWand() { return chromaWand.get(); }
    public static BlockEntityType<AntiblockBlockEntity> antiblockBe() { return antiblockBe.get(); }
    public static RecipeSerializer<AntiblockStonecuttingRecipe> stonecuttingSerializer() { return stonecuttingSerializer.get(); }

    public static void sendUpdateAntiblock(BlockPos pos, int colorRgb, int shaderId, boolean lit) {
        if (bridge != null) bridge.sendUpdateAntiblock(pos, colorRgb, shaderId, lit);
    }

    @Nullable
    public static DyeColor getDyeColor(ItemStack stack) {
        if (bridge != null) return bridge.getDyeColor(stack);
        return stack.getItem() instanceof DyeItem d ? d.getDyeColor() : null;
    }

    public static int dyeColorToRgb(DyeColor dye) {
        float[] c = dye.getTextureDiffuseColors();
        int r = Math.min(255, Math.max(0, Math.round(c[0] * 255.0f)));
        int g = Math.min(255, Math.max(0, Math.round(c[1] * 255.0f)));
        int b = Math.min(255, Math.max(0, Math.round(c[2] * 255.0f)));
        return (r << 16) | (g << 8) | b;
    }
}
