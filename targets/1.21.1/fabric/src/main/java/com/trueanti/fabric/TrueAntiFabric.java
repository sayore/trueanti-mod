package com.trueanti.fabric;

import com.trueanti.block.AntiblockBlock;
import com.trueanti.block.AntiblockBlockEntity;
import com.trueanti.command.GalleryCommand;
import com.trueanti.item.AntiblockBlockItem;
import com.trueanti.item.ChromaWandItem;
import com.trueanti.network.UpdateAntiblockPayload;
import com.trueanti.platform.TrueAntiPlatform;
import com.trueanti.shader.AntiShaderType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.function.Consumer;

public class TrueAntiFabric implements ModInitializer {
    public static AntiblockBlock ANTIBLOCK;
    public static BlockItem ANTIBLOCK_ITEM;
    public static Item MICRONANO_GLOWSTONE;
    public static ChromaWandItem CHROMA_WAND;
    public static BlockEntityType<AntiblockBlockEntity> ANTIBLOCK_BE;
    public static DataComponentType<TrueAntiPlatform.WandSettings> WAND_SETTINGS;

    private static Consumer<UpdateAntiblockPayload> clientSender = p -> {};

    public static void setClientSender(Consumer<UpdateAntiblockPayload> sender) {
        clientSender = sender;
    }

    @Override
    public void onInitialize() {
        ANTIBLOCK = Registry.register(
                BuiltInRegistries.BLOCK,
                ResourceLocation.fromNamespaceAndPath(TrueAntiPlatform.MOD_ID, "antiblock"),
                new AntiblockBlock()
        );
        ANTIBLOCK_ITEM = Registry.register(
                BuiltInRegistries.ITEM,
                ResourceLocation.fromNamespaceAndPath(TrueAntiPlatform.MOD_ID, "antiblock"),
                new AntiblockBlockItem(ANTIBLOCK, new Item.Properties())
        );
        MICRONANO_GLOWSTONE = Registry.register(
                BuiltInRegistries.ITEM,
                ResourceLocation.fromNamespaceAndPath(TrueAntiPlatform.MOD_ID, "micronano_glowstone"),
                new Item(new Item.Properties())
        );
        CHROMA_WAND = Registry.register(
                BuiltInRegistries.ITEM,
                ResourceLocation.fromNamespaceAndPath(TrueAntiPlatform.MOD_ID, "chroma_wand"),
                new ChromaWandItem(new Item.Properties().stacksTo(1))
        );
        ANTIBLOCK_BE = Registry.register(
                BuiltInRegistries.BLOCK_ENTITY_TYPE,
                ResourceLocation.fromNamespaceAndPath(TrueAntiPlatform.MOD_ID, "antiblock"),
                BlockEntityType.Builder.of(AntiblockBlockEntity::new, ANTIBLOCK).build(null)
        );
        WAND_SETTINGS = Registry.register(
                BuiltInRegistries.DATA_COMPONENT_TYPE,
                ResourceLocation.fromNamespaceAndPath(TrueAntiPlatform.MOD_ID, "wand_settings"),
                DataComponentType.<TrueAntiPlatform.WandSettings>builder()
                        .persistent(TrueAntiPlatform.WandSettings.CODEC)
                        .networkSynchronized(TrueAntiPlatform.WandSettings.STREAM_CODEC)
                        .build()
        );

        Registry.register(
                BuiltInRegistries.CREATIVE_MODE_TAB,
                ResourceLocation.fromNamespaceAndPath(TrueAntiPlatform.MOD_ID, "trueanti_tab"),
                FabricItemGroup.builder()
                        .title(Component.translatable("itemGroup.trueanti"))
                        .icon(() -> ANTIBLOCK_ITEM.getDefaultInstance())
                        .displayItems((params, output) -> {
                            output.accept(ANTIBLOCK_ITEM);
                            output.accept(MICRONANO_GLOWSTONE);
                            output.accept(CHROMA_WAND);
                            for (AntiShaderType type : AntiShaderType.values()) {
                                ItemStack preset = ANTIBLOCK_ITEM.getDefaultInstance();
                                preset.set(WAND_SETTINGS, new TrueAntiPlatform.WandSettings(
                                        type.defaultRgb(), type.id(), true));
                                output.accept(preset);
                            }
                        })
                        .build()
        );

        TrueAntiPlatform.init(
                () -> ANTIBLOCK,
                () -> ANTIBLOCK_ITEM,
                () -> MICRONANO_GLOWSTONE,
                () -> CHROMA_WAND,
                () -> ANTIBLOCK_BE,
                () -> WAND_SETTINGS,
                new TrueAntiPlatform.Bridge() {
                    @Override
                    public void sendUpdateAntiblock(BlockPos pos, int colorRgb, int shaderId, boolean lit) {
                        clientSender.accept(new UpdateAntiblockPayload(pos, colorRgb, shaderId, lit));
                    }

                    @Override
                    public DyeColor getDyeColor(ItemStack stack) {
                        return stack.getItem() instanceof DyeItem d ? d.getDyeColor() : null;
                    }
                }
        );

        PayloadTypeRegistry.playC2S().register(UpdateAntiblockPayload.TYPE, UpdateAntiblockPayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(UpdateAntiblockPayload.TYPE, (payload, ctx) ->
                ctx.server().execute(() -> UpdateAntiblockPayload.handleOnServer(payload, ctx.player()))
        );

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, env) ->
                GalleryCommand.register(dispatcher)
        );
    }
}
