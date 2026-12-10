package com.trueanti.compat.jei;

import com.trueanti.platform.TrueAntiPlatform;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

@JeiPlugin
public class TrueAntiJeiPlugin implements IModPlugin {
    private static final ResourceLocation UID =
            ResourceLocation.fromNamespaceAndPath(TrueAntiPlatform.MOD_ID, "jei_plugin");

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addIngredientInfo(
                TrueAntiPlatform.antiblockItem().getDefaultInstance(),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei.trueanti.antiblock.info")
        );
        registration.addIngredientInfo(
                TrueAntiPlatform.micronanoGlowstone().getDefaultInstance(),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei.trueanti.micronano_glowstone.info")
        );
        registration.addIngredientInfo(
                TrueAntiPlatform.chromaWand().getDefaultInstance(),
                VanillaTypes.ITEM_STACK,
                Component.translatable("jei.trueanti.chroma_wand.info")
        );
    }
}
