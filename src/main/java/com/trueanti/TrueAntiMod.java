package com.trueanti;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.trueanti.block.AntiblockBlock;
import com.trueanti.block.AntiblockBlockEntity;
import com.trueanti.command.GalleryCommand;
import com.trueanti.item.AntiblockBlockItem;
import com.trueanti.item.ChromaWandItem;
import com.trueanti.network.UpdateAntiblockPayload;
import com.trueanti.shader.AntiShaderType;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(TrueAntiMod.MOD_ID)
public class TrueAntiMod {
    public static final String MOD_ID = "trueanti";

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MOD_ID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, MOD_ID);

    public static final DeferredBlock<AntiblockBlock> ANTIBLOCK = BLOCKS.register(
            "antiblock",
            AntiblockBlock::new
    );

    public static final DeferredItem<BlockItem> ANTIBLOCK_ITEM = ITEMS.register(
            "antiblock",
            () -> new AntiblockBlockItem(ANTIBLOCK.get(), new Item.Properties())
    );

    public static final DeferredItem<Item> MICRONANO_GLOWSTONE = ITEMS.registerSimpleItem(
            "micronano_glowstone",
            new Item.Properties()
    );

    public static final DeferredItem<ChromaWandItem> CHROMA_WAND = ITEMS.register(
            "chroma_wand",
            () -> new ChromaWandItem(new Item.Properties().stacksTo(1))
    );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AntiblockBlockEntity>> ANTIBLOCK_BE =
            BLOCK_ENTITIES.register("antiblock", () ->
                    BlockEntityType.Builder.of(AntiblockBlockEntity::new, ANTIBLOCK.get()).build(null)
            );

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

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<WandSettings>> WAND_SETTINGS =
            DATA_COMPONENTS.register("wand_settings", () ->
                    DataComponentType.<WandSettings>builder()
                            .persistent(WandSettings.CODEC)
                            .networkSynchronized(WandSettings.STREAM_CODEC)
                            .build()
            );

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TRUEANTI_TAB =
            CREATIVE_TABS.register("trueanti_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.trueanti"))
                    .icon(() -> ANTIBLOCK_ITEM.get().getDefaultInstance())
                    .displayItems((params, output) -> {
                        output.accept(ANTIBLOCK_ITEM.get());
                        output.accept(MICRONANO_GLOWSTONE.get());
                        output.accept(CHROMA_WAND.get());
                        for (AntiShaderType st : AntiShaderType.values()) {
                            var stack = ANTIBLOCK_ITEM.get().getDefaultInstance();
                            stack.set(WAND_SETTINGS.get(), new WandSettings(st.defaultRgb(), st.id(), true));
                            output.accept(stack);
                        }
                    })
                    .build()
            );

    public TrueAntiMod(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        CREATIVE_TABS.register(modEventBus);
        DATA_COMPONENTS.register(modEventBus);

        modEventBus.addListener(this::registerPayloads);
        NeoForge.EVENT_BUS.addListener(this::registerCommands);
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar(MOD_ID);
        registrar.playToServer(
                UpdateAntiblockPayload.TYPE,
                UpdateAntiblockPayload.STREAM_CODEC,
                UpdateAntiblockPayload::handleServer
        );
    }

    private void registerCommands(RegisterCommandsEvent event) {
        GalleryCommand.register(event.getDispatcher());
    }
}
