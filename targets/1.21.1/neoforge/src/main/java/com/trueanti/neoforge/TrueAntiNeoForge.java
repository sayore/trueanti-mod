package com.trueanti.neoforge;

import com.trueanti.block.AntiblockBlock;
import com.trueanti.block.AntiblockBlockEntity;
import com.trueanti.command.GalleryCommand;
import com.trueanti.item.AntiblockBlockItem;
import com.trueanti.item.ChromaWandItem;
import com.trueanti.network.UpdateAntiblockPayload;
import com.trueanti.platform.TrueAntiPlatform;
import com.trueanti.shader.AntiShaderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(TrueAntiPlatform.MOD_ID)
public class TrueAntiNeoForge {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(TrueAntiPlatform.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(TrueAntiPlatform.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, TrueAntiPlatform.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, TrueAntiPlatform.MOD_ID);
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, TrueAntiPlatform.MOD_ID);

    public static final DeferredBlock<AntiblockBlock> ANTIBLOCK = BLOCKS.register("antiblock", AntiblockBlock::new);
    public static final DeferredItem<BlockItem> ANTIBLOCK_ITEM = ITEMS.register(
            "antiblock", () -> new AntiblockBlockItem(ANTIBLOCK.get(), new Item.Properties())
    );
    public static final DeferredItem<Item> MICRONANO_GLOWSTONE = ITEMS.registerSimpleItem(
            "micronano_glowstone", new Item.Properties()
    );
    public static final DeferredItem<ChromaWandItem> CHROMA_WAND = ITEMS.register(
            "chroma_wand", () -> new ChromaWandItem(new Item.Properties().stacksTo(1))
    );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AntiblockBlockEntity>> ANTIBLOCK_BE =
            BLOCK_ENTITIES.register("antiblock", () ->
                    BlockEntityType.Builder.of(AntiblockBlockEntity::new, ANTIBLOCK.get()).build(null)
            );
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<TrueAntiPlatform.WandSettings>> WAND_SETTINGS =
            DATA_COMPONENTS.register("wand_settings", () ->
                    DataComponentType.<TrueAntiPlatform.WandSettings>builder()
                            .persistent(TrueAntiPlatform.WandSettings.CODEC)
                            .networkSynchronized(TrueAntiPlatform.WandSettings.STREAM_CODEC)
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
                        for (AntiShaderType type : AntiShaderType.values()) {
                            ItemStack preset = ANTIBLOCK_ITEM.get().getDefaultInstance();
                            preset.set(WAND_SETTINGS.get(), new TrueAntiPlatform.WandSettings(
                                    type.defaultRgb(), type.id(), true));
                            output.accept(preset);
                        }
                    })
                    .build()
            );

    public TrueAntiNeoForge(IEventBus modEventBus) {
        TrueAntiPlatform.init(
                ANTIBLOCK::get,
                ANTIBLOCK_ITEM::get,
                MICRONANO_GLOWSTONE::get,
                CHROMA_WAND::get,
                ANTIBLOCK_BE::get,
                WAND_SETTINGS::get,
                new TrueAntiPlatform.Bridge() {
                    @Override
                    public void sendUpdateAntiblock(BlockPos pos, int colorRgb, int shaderId, boolean lit) {
                        PacketDistributor.sendToServer(new UpdateAntiblockPayload(pos, colorRgb, shaderId, lit));
                    }

                    @Override
                    public DyeColor getDyeColor(ItemStack stack) {
                        return DyeColor.getColor(stack);
                    }
                }
        );

        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        CREATIVE_TABS.register(modEventBus);
        DATA_COMPONENTS.register(modEventBus);

        modEventBus.addListener(this::registerPayloads);
        NeoForge.EVENT_BUS.addListener(this::registerCommands);
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(
                UpdateAntiblockPayload.TYPE,
                UpdateAntiblockPayload.STREAM_CODEC,
                (payload, ctx) -> ctx.enqueueWork(() -> {
                    if (ctx.player() instanceof ServerPlayer sp) {
                        UpdateAntiblockPayload.handleOnServer(payload, sp);
                    }
                })
        );
    }

    private void registerCommands(RegisterCommandsEvent event) {
        GalleryCommand.register(event.getDispatcher());
    }
}
