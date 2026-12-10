package com.trueanti.forge;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.trueanti.block.AntiblockBlock;
import com.trueanti.block.AntiblockBlockEntity;
import com.trueanti.client.AntiblockRenderer;
import com.trueanti.client.AntiblockScreen;
import com.trueanti.client.TrueAntiShaders;
import com.trueanti.command.GalleryCommand;
import com.trueanti.item.AntiblockBlockItem;
import com.trueanti.item.ChromaWandItem;
import com.trueanti.network.UpdateAntiblockPayload;
import com.trueanti.platform.TrueAntiClientHooks;
import com.trueanti.platform.TrueAntiPlatform;
import com.trueanti.recipe.AntiblockStonecuttingRecipe;
import com.trueanti.shader.AntiShaderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.io.IOException;
import java.util.Optional;

@Mod(TrueAntiPlatform.MOD_ID)
public class TrueAntiForge {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(TrueAntiPlatform.MOD_ID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, TrueAntiPlatform.MOD_ID);
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, TrueAntiPlatform.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, TrueAntiPlatform.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, TrueAntiPlatform.MOD_ID);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, TrueAntiPlatform.MOD_ID);

    public static final RegistryObject<AntiblockBlock> ANTIBLOCK = BLOCKS.register("antiblock", AntiblockBlock::new);
    public static final RegistryObject<BlockItem> ANTIBLOCK_ITEM = ITEMS.register(
            "antiblock", () -> new AntiblockBlockItem(ANTIBLOCK.get(), new Item.Properties())
    );
    public static final RegistryObject<Item> MICRONANO_GLOWSTONE = ITEMS.register(
            "micronano_glowstone", () -> new Item(new Item.Properties())
    );
    public static final RegistryObject<ChromaWandItem> CHROMA_WAND = ITEMS.register(
            "chroma_wand", () -> new ChromaWandItem(new Item.Properties().stacksTo(1))
    );
    public static final RegistryObject<BlockEntityType<AntiblockBlockEntity>> ANTIBLOCK_BE =
            BLOCK_ENTITIES.register("antiblock", () ->
                    BlockEntityType.Builder.of(AntiblockBlockEntity::new, ANTIBLOCK.get()).build(null)
            );
    public static final RegistryObject<RecipeSerializer<AntiblockStonecuttingRecipe>> STONECUTTING_SERIALIZER =
            RECIPE_SERIALIZERS.register("antiblock_stonecutting", AntiblockStonecuttingRecipe.Serializer::new);

    public static final RegistryObject<CreativeModeTab> TRUEANTI_TAB = CREATIVE_TABS.register(
            "trueanti_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.trueanti"))
                    .icon(() -> ANTIBLOCK_ITEM.get().getDefaultInstance())
                    .displayItems((params, output) -> {
                        output.accept(ANTIBLOCK_ITEM.get());
                        output.accept(MICRONANO_GLOWSTONE.get());
                        output.accept(CHROMA_WAND.get());
                        for (AntiShaderType type : AntiShaderType.values()) {
                            ItemStack preset = ANTIBLOCK_ITEM.get().getDefaultInstance();
                            TrueAntiPlatform.WandSettings.writeToStack(preset,
                                    new TrueAntiPlatform.WandSettings(type.defaultRgb(), type.id(), true));
                            output.accept(preset);
                        }
                    })
                    .build()
    );

    public TrueAntiForge() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        CREATIVE_TABS.register(modBus);
        RECIPE_SERIALIZERS.register(modBus);

        CHANNEL.registerMessage(
                0,
                UpdateAntiblockPayload.class,
                UpdateAntiblockPayload::encode,
                UpdateAntiblockPayload::decode,
                (msg, ctxSup) -> {
                    var ctx = ctxSup.get();
                    ctx.enqueueWork(() -> {
                        ServerPlayer sender = ctx.getSender();
                        if (sender != null) {
                            UpdateAntiblockPayload.handleOnServer(msg, sender);
                        }
                    });
                    ctx.setPacketHandled(true);
                },
                Optional.of(NetworkDirection.PLAY_TO_SERVER)
        );

        TrueAntiPlatform.init(
                ANTIBLOCK::get,
                ANTIBLOCK_ITEM::get,
                MICRONANO_GLOWSTONE::get,
                CHROMA_WAND::get,
                ANTIBLOCK_BE::get,
                STONECUTTING_SERIALIZER::get,
                new TrueAntiPlatform.Bridge() {
                    @Override
                    public void sendUpdateAntiblock(BlockPos pos, int colorRgb, int shaderId, boolean lit) {
                        CHANNEL.sendToServer(new UpdateAntiblockPayload(pos, colorRgb, shaderId, lit));
                    }

                    @Override
                    public DyeColor getDyeColor(ItemStack stack) {
                        return DyeColor.getColor(stack);
                    }
                }
        );

        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            TrueAntiClientHooks.setOpenScreenHandler(AntiblockScreen::openFor);
            modBus.addListener(TrueAntiForge::registerShaders);
            modBus.addListener(TrueAntiForge::registerRenderers);
            modBus.addListener(TrueAntiForge::registerItemColors);
        });

        MinecraftForge.EVENT_BUS.addListener(this::registerCommands);
    }

    private static void registerShaders(RegisterShadersEvent event) {
        try {
            event.registerShader(
                    new ShaderInstance(
                            event.getResourceProvider(),
                            new ResourceLocation(TrueAntiPlatform.MOD_ID, "rendertype_trueanti"),
                            DefaultVertexFormat.POSITION_TEX_COLOR
                    ),
                    TrueAntiShaders::setAntiblockShader
            );
        } catch (IOException e) {
            throw new RuntimeException("Failed to load TrueAnti core shader", e);
        }
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(TrueAntiPlatform.antiblockBe(), AntiblockRenderer::new);
    }

    private static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> {
            if (tintIndex != 0) return 0xFFFFFFFF;
            TrueAntiPlatform.WandSettings saved = TrueAntiPlatform.WandSettings.fromStack(stack);
            if (saved != null) {
                return 0xFF000000 | (saved.colorRgb() & 0xFFFFFF);
            }
            return 0xFFFFFFFF;
        }, TrueAntiPlatform.antiblockItem());
    }

    private void registerCommands(RegisterCommandsEvent event) {
        GalleryCommand.register(event.getDispatcher());
    }
}
