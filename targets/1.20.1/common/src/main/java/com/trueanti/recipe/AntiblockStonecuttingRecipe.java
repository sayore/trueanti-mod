package com.trueanti.recipe;

import com.google.gson.JsonObject;
import com.trueanti.platform.TrueAntiPlatform;
import com.trueanti.shader.AntiShaderType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.StonecutterRecipe;

public class AntiblockStonecuttingRecipe extends StonecutterRecipe {
    private final int shaderId;

    public AntiblockStonecuttingRecipe(ResourceLocation id, String group, Ingredient ingredient, int shaderId, int count) {
        super(id, group, ingredient, createResult(shaderId, count));
        this.shaderId = shaderId;
    }

    private static ItemStack createResult(int shaderId, int count) {
        AntiShaderType type = AntiShaderType.byId(shaderId);
        ItemStack stack = new ItemStack(TrueAntiPlatform.antiblockItem(), Math.max(1, count));
        TrueAntiPlatform.WandSettings.writeToStack(stack,
                new TrueAntiPlatform.WandSettings(type.defaultRgb(), type.id(), true));
        return stack;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return TrueAntiPlatform.stonecuttingSerializer();
    }

    public static class Serializer implements RecipeSerializer<AntiblockStonecuttingRecipe> {
        @Override
        public AntiblockStonecuttingRecipe fromJson(ResourceLocation id, JsonObject json) {
            String group = GsonHelper.getAsString(json, "group", "");
            Ingredient ingredient = Ingredient.fromJson(json.get("ingredient"));
            int shaderId = GsonHelper.getAsInt(json, "shader_id", 0);
            int count = GsonHelper.getAsInt(json, "count", 1);
            return new AntiblockStonecuttingRecipe(id, group, ingredient, shaderId, count);
        }

        @Override
        public AntiblockStonecuttingRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            String group = buf.readUtf();
            Ingredient ingredient = Ingredient.fromNetwork(buf);
            int shaderId = buf.readVarInt();
            int count = buf.readVarInt();
            return new AntiblockStonecuttingRecipe(id, group, ingredient, shaderId, count);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, AntiblockStonecuttingRecipe recipe) {
            buf.writeUtf(recipe.getGroup());
            recipe.ingredient.toNetwork(buf);
            buf.writeVarInt(recipe.shaderId);
            buf.writeVarInt(recipe.result.getCount());
        }
    }
}
