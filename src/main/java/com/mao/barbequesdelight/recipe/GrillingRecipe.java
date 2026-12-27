package com.mao.barbequesdelight.recipe;

import com.mao.barbequesdelight.BBQRecipes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/** What a skewer turns into on the grill. {@code time} covers both sides. */
public record GrillingRecipe(Ingredient ingredient, ItemStackTemplate result, int time) implements Recipe<SingleRecipeInput> {
    public static final MapCodec<GrillingRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Ingredient.CODEC.fieldOf("ingredient").forGetter(GrillingRecipe::ingredient),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(GrillingRecipe::result),
            Codec.intRange(2, 72000).fieldOf("time").forGetter(GrillingRecipe::time)
    ).apply(i, GrillingRecipe::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, GrillingRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, GrillingRecipe::ingredient,
            ItemStackTemplate.STREAM_CODEC, GrillingRecipe::result,
            ByteBufCodecs.VAR_INT, GrillingRecipe::time,
            GrillingRecipe::new);

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return ingredient.test(input.item());
    }

    @Override
    public ItemStack assemble(SingleRecipeInput input) {
        return result.create();
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public boolean showNotification() {
        return false;
    }

    @Override
    public String group() {
        return "";
    }

    @Override
    public RecipeSerializer<GrillingRecipe> getSerializer() {
        return BBQRecipes.GRILLING_SERIALIZER;
    }

    @Override
    public RecipeType<GrillingRecipe> getType() {
        return BBQRecipes.GRILLING;
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return BBQRecipes.CATEGORY;
    }
}
