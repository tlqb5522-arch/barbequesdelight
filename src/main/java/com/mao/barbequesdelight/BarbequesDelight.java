package com.mao.barbequesdelight;

import com.mao.barbequesdelight.item.SeasoningItem;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization;
import net.minecraft.resources.Identifier;

public class BarbequesDelight implements ModInitializer {
    public static final String MOD_ID = "barbequesdelight";

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        BBQBlocks.init();
        BBQItems.init();
        BBQRecipes.init();
        // JEI reads the grill and basin recipes on the client.
        RecipeSynchronization.synchronizeRecipeSerializer(BBQRecipes.GRILLING_SERIALIZER);
        RecipeSynchronization.synchronizeRecipeSerializer(BBQRecipes.SKEWERING_SERIALIZER);
        UseBlockCallback.EVENT.register(SeasoningItem::useOnCuttingBoard);
    }
}
