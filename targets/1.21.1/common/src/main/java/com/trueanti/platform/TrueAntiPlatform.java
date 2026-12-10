package com.trueanti.platform;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.trueanti.block.AntiblockBlock;
import com.trueanti.block.AntiblockBlockEntity;
import com.trueanti.item.ChromaWandItem;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public final class TrueAntiPlatform {
    public static final String MOD_ID = "trueanti";

    public record WandSettings(int colorRgb, int shaderId, boolean lit) {
        public static final Codec<WandSettings> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                Codec.INT.fieldOf("color_rgb").forGetter(WandSettings::colorRgb),
                Codec.INT.fieldOf("shader_id").forGetter(WandSettings::shaderId),
                Codec.BOOL.fieldOf("lit").forGetter(WandSettings::lit)
        ).apply(inst, WandSettings::new));

        public static final StreamCodec<ByteBuf, WandSettings> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.INT, WandSettings::colorRgb,
                ByteBufCodecs.INT, WandSettings::shaderId,
                ByteBufCodecs.BOOL, WandSettings::lit,
                WandSettings::new
        );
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
    private static Supplier<DataComponentType<WandSettings>> wandSettings;
    private static Bridge bridge;

    private TrueAntiPlatform() {}

    public static void init(
            Supplier<AntiblockBlock> antiblockSup,
            Supplier<BlockItem> antiblockItemSup,
            Supplier<Item> micronanoSup,
            Supplier<ChromaWandItem> chromaWandSup,
            Supplier<BlockEntityType<AntiblockBlockEntity>> antiblockBeSup,
            Supplier<DataComponentType<WandSettings>> wandSettingsSup,
            Bridge platformBridge
    ) {
        antiblock = antiblockSup;
        antiblockItem = antiblockItemSup;
        micronanoGlowstone = micronanoSup;
        chromaWand = chromaWandSup;
        antiblockBe = antiblockBeSup;
        wandSettings = wandSettingsSup;
        bridge = platformBridge;
    }

    public static AntiblockBlock antiblock() { return antiblock.get(); }
    public static BlockItem antiblockItem() { return antiblockItem.get(); }
    public static Item micronanoGlowstone() { return micronanoGlowstone.get(); }
    public static ChromaWandItem chromaWand() { return chromaWand.get(); }
    public static BlockEntityType<AntiblockBlockEntity> antiblockBe() { return antiblockBe.get(); }
    public static DataComponentType<WandSettings> wandSettingsType() { return wandSettings.get(); }

    public static void sendUpdateAntiblock(BlockPos pos, int colorRgb, int shaderId, boolean lit) {
        if (bridge != null) bridge.sendUpdateAntiblock(pos, colorRgb, shaderId, lit);
    }

    @Nullable
    public static DyeColor getDyeColor(ItemStack stack) {
        if (bridge != null) return bridge.getDyeColor(stack);
        return stack.getItem() instanceof DyeItem d ? d.getDyeColor() : null;
    }
}
