package com.mao.barbequesdelight;

import com.mao.barbequesdelight.recipe.CombineRecipe;
import com.mao.barbequesdelight.recipe.GrillingRecipe;
import com.mao.barbequesdelight.recipe.SkeweringRecipe;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

public final class BBQRecipes {
    public static final RecipeType<GrillingRecipe> GRILLING = type("grilling");
    public static final RecipeType<SkeweringRecipe> SKEWERING = type("skewering");

    public static final RecipeSerializer<GrillingRecipe> GRILLING_SERIALIZER =
            serializer("grilling", new RecipeSerializer<>(GrillingRecipe.CODEC, GrillingRecipe.STREAM_CODEC));
    public static final RecipeSerializer<SkeweringRecipe> SKEWERING_SERIALIZER =
            serializer("skewering", new RecipeSerializer<>(SkeweringRecipe.CODEC, SkeweringRecipe.STREAM_CODEC));
    public static final RecipeSerializer<CombineRecipe> COMBINE_SERIALIZER =
            serializer("combine", new RecipeSerializer<>(CombineRecipe.CODEC, CombineRecipe.STREAM_CODEC));

    public static final RecipeBookCategory CATEGORY =
            Registry.register(BuiltInRegistries.RECIPE_BOOK_CATEGORY, BarbequesDelight.id("barbeque"), new RecipeBookCategory());

    private BBQRecipes() {
    }

    static void init() {
    }

    private static <T extends Recipe<?>> RecipeType<T> type(String name) {
        return Registry.register(BuiltInRegistries.RECIPE_TYPE, BarbequesDelight.id(name), new RecipeType<T>() {
            @Override
            public String toString() {
                return BarbequesDelight.MOD_ID + ":" + name;
            }
        });
    }

    private static <T extends Recipe<?>> RecipeSerializer<T> serializer(String name, RecipeSerializer<T> serializer) {
        return Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, BarbequesDelight.id(name), serializer);
    }
}
