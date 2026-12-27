package com.mao.barbequesdelight.block;

import com.mao.barbequesdelight.BBQBlocks;
import com.mao.barbequesdelight.BBQRecipes;
import com.mao.barbequesdelight.recipe.SkeweringRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.Comparator;

/** Holds ingredients; a stick turns them into skewers. */
public class BasinBlockEntity extends StorageBlockEntity {
    public BasinBlockEntity(BlockPos pos, BlockState state) {
        super(BBQBlocks.BASIN_ENTITY, pos, state);
    }

    @Override
    public int slots() {
        return 2;
    }

    @Override
    public AABB area() {
        return BasinBlock.OUTER.bounds();
    }

    @Override
    public boolean useSpecially(Player player, InteractionHand hand, int slot) {
        if (hand != InteractionHand.MAIN_HAND || !(level instanceof ServerLevel server)) return false;
        ItemStack side = player.getOffhandItem();
        var input = new SkeweringRecipe.Input(player.getMainHandItem(), getItem(slot), side);
        SkeweringRecipe recipe = server.recipeAccess().getAllMatches(BBQRecipes.SKEWERING, input, server)
                .map(RecipeHolder::value).max(Comparator.comparingInt(SkeweringRecipe::sideCount)).orElse(null);
        if (recipe == null) return false;
        ItemStack skewer = recipe.assemble(input);
        removeItem(slot, recipe.count());
        if (recipe.side().isPresent()) side.consume(recipe.sideCount(), player);
        player.getMainHandItem().consume(1, player);
        if (player.getMainHandItem().isEmpty()) player.setItemInHand(InteractionHand.MAIN_HAND, skewer);
        else player.getInventory().placeItemBackInInventory(skewer, Prediction.SERVER_ONLY);
        return true;
    }
}
