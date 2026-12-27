package com.mao.barbequesdelight.client;

import com.mao.barbequesdelight.BBQBlocks;
import com.mao.barbequesdelight.BBQRecipes;
import com.mao.barbequesdelight.BarbequesDelight;
import com.mao.barbequesdelight.recipe.GrillingRecipe;
import com.mao.barbequesdelight.recipe.SkeweringRecipe;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeHolderType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.List;

@JeiPlugin
public class BBQJeiPlugin implements IModPlugin {
    private static final IRecipeHolderType<GrillingRecipe> GRILLING = IRecipeHolderType.create(BBQRecipes.GRILLING);
    private static final IRecipeHolderType<SkeweringRecipe> SKEWERING = IRecipeHolderType.create(BBQRecipes.SKEWERING);

    @Override
    public Identifier getPluginUid() {
        return BarbequesDelight.id("jei");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper gui = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new Skewering(gui), new Grilling(gui));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        if (Minecraft.getInstance().level == null) return;
        var recipes = Minecraft.getInstance().level.recipeAccess().getSynchronizedRecipes();
        registration.addRecipes(SKEWERING, List.copyOf(recipes.getAllOfType(BBQRecipes.SKEWERING)));
        registration.addRecipes(GRILLING, List.copyOf(recipes.getAllOfType(BBQRecipes.GRILLING)));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addCraftingStation(SKEWERING, BBQBlocks.BASIN);
        registration.addCraftingStation(GRILLING, BBQBlocks.GRILL);
    }

    private static Component tr(String key, Object... args) {
        return Component.translatable("barbequesdelight.jei." + key, args);
    }

    private static List<ItemStack> stacks(Ingredient ingredient, int count) {
        return ingredient.items().map(item -> new ItemStack(item, count)).toList();
    }

    private static final class Skewering extends AbstractRecipeCategory<RecipeHolder<SkeweringRecipe>> {
        Skewering(IGuiHelper gui) {
            super(SKEWERING, tr("skewering"), gui.createDrawableItemLike(BBQBlocks.BASIN), 118, 44);
        }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<SkeweringRecipe> holder, IFocusGroup focuses) {
            SkeweringRecipe recipe = holder.value();
            builder.addSlot(RecipeIngredientRole.INPUT, 6, 4).setStandardSlotBackground().add(recipe.tool())
                    .addRichTooltipCallback((view, tooltip) -> tooltip.add(tr("mainhand")));
            var side = builder.addSlot(RecipeIngredientRole.INPUT, 6, 24).setStandardSlotBackground();
            if (recipe.side().isPresent()) side.addItemStacks(stacks(recipe.side().get(), recipe.sideCount()));
            side.addRichTooltipCallback((view, tooltip) -> tooltip.add(tr("offhand")));
            builder.addSlot(RecipeIngredientRole.INPUT, 32, 14).setStandardSlotBackground().addItemStacks(stacks(recipe.ingredient(), recipe.count()))
                    .addRichTooltipCallback((view, tooltip) -> tooltip.add(tr("item_basin")));
            builder.addSlot(RecipeIngredientRole.OUTPUT, 92, 14).setOutputSlotBackground().add(recipe.result());
        }

        @Override
        public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<SkeweringRecipe> recipe, IFocusGroup focuses) {
            builder.addRecipeArrow().setPosition(57, 14);
        }
    }

    private static final class Grilling extends AbstractRecipeCategory<RecipeHolder<GrillingRecipe>> {
        Grilling(IGuiHelper gui) {
            super(GRILLING, tr("grilling"), gui.createDrawableItemLike(BBQBlocks.GRILL), 118, 40);
        }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<GrillingRecipe> holder, IFocusGroup focuses) {
            GrillingRecipe recipe = holder.value();
            builder.addSlot(RecipeIngredientRole.INPUT, 16, 4).setStandardSlotBackground().add(recipe.ingredient());
            builder.addSlot(RecipeIngredientRole.OUTPUT, 86, 4).setOutputSlotBackground().add(recipe.result());
        }

        @Override
        public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<GrillingRecipe> holder, IFocusGroup focuses) {
            builder.addAnimatedRecipeArrow(holder.value().time()).setPosition(46, 4);
            builder.addText(tr("time", holder.value().time() / 40), 118, 12).setPosition(0, 28).setColor(0xFF707070);
        }
    }
}
