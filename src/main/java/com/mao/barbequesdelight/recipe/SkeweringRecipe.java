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
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import java.util.Optional;

/**
 * Threading a stick through what lies in the basin, with an optional garnish from the
 * other hand. The basin tries recipes with a garnish first, so that holding one never
 * makes the plain skewer instead.
 */
public record SkeweringRecipe(Ingredient tool, Ingredient ingredient, int count, Optional<Ingredient> side, int sideCount,
                              ItemStackTemplate result) implements Recipe<SkeweringRecipe.Input> {
    public static final MapCodec<SkeweringRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Ingredient.CODEC.fieldOf("tool").forGetter(SkeweringRecipe::tool),
            Ingredient.CODEC.fieldOf("ingredient").forGetter(SkeweringRecipe::ingredient),
            Codec.intRange(1, 64).optionalFieldOf("count", 1).forGetter(SkeweringRecipe::count),
            Ingredient.CODEC.optionalFieldOf("side").forGetter(SkeweringRecipe::side),
            Codec.intRange(0, 64).optionalFieldOf("side_count", 0).forGetter(SkeweringRecipe::sideCount),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(SkeweringRecipe::result)
    ).apply(i, SkeweringRecipe::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, SkeweringRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, SkeweringRecipe::tool,
            Ingredient.CONTENTS_STREAM_CODEC, SkeweringRecipe::ingredient,
            ByteBufCodecs.VAR_INT, SkeweringRecipe::count,
            ByteBufCodecs.optional(Ingredient.CONTENTS_STREAM_CODEC), SkeweringRecipe::side,
            ByteBufCodecs.VAR_INT, SkeweringRecipe::sideCount,
            ItemStackTemplate.STREAM_CODEC, SkeweringRecipe::result,
            SkeweringRecipe::new);

    public record Input(ItemStack stick, ItemStack ingredient, ItemStack side) implements RecipeInput {
        @Override
        public ItemStack getItem(int index) {
            return switch (index) {
                case 0 -> stick;
                case 1 -> ingredient;
                default -> side;
            };
        }

        @Override
        public int size() {
            return 3;
        }
    }

    @Override
    public boolean matches(Input input, Level level) {
        return tool.test(input.stick()) && ingredient.test(input.ingredient()) && input.ingredient().getCount() >= count
                && (side.isEmpty() || side.get().test(input.side()) && input.side().getCount() >= sideCount);
    }

    @Override
    public ItemStack assemble(Input input) {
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
    public RecipeSerializer<SkeweringRecipe> getSerializer() {
        return BBQRecipes.SKEWERING_SERIALIZER;
    }

    @Override
    public RecipeType<SkeweringRecipe> getType() {
        return BBQRecipes.SKEWERING;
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
