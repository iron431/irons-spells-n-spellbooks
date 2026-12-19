package io.redspace.ironsspellbooks.jei;

import io.redspace.ironsspellbooks.config.ServerConfigs;
import io.redspace.ironsspellbooks.fluids.PotionFluid;
import io.redspace.ironsspellbooks.recipe_types.alchemist_cauldron.EmptyAlchemistCauldronRecipe;
import io.redspace.ironsspellbooks.recipe_types.alchemist_cauldron.FillAlchemistCauldronRecipe;
import io.redspace.ironsspellbooks.registries.RecipeRegistry;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.advanced.ISimpleRecipeManagerPlugin;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;
import java.util.Optional;

public class AlchemistCauldronAdvancedHandler implements ISimpleRecipeManagerPlugin<AlchemistCauldronJeiRecipe> {
    private RecipeManager recipeManager() {
        return AlchemistCauldronRecipeMaker.getRecipeManager();
    }

    @Override
    public boolean isHandledInput(ITypedIngredient<?> input) {
        ItemStack stack = input.getCastIngredient(VanillaTypes.ITEM_STACK);
        RecipeManager manager = recipeManager();
        if (stack == null || Minecraft.getInstance().level == null || manager == null) {
            return false;
        }
        if (AlchemistCauldronRecipeMaker.recipes.stream().anyMatch(recipe -> recipe.matchesItem(stack))) {
            return true;
        }
        if (ServerConfigs.ALLOW_CAULDRON_BREWING.get() && stack.has(DataComponents.POTION_CONTENTS)) {
            return true;
        }
        return manager.recipeMap().byType(RecipeRegistry.ALCHEMIST_CAULDRON_FILL_TYPE.get()).stream()
                .map(holder -> (FillAlchemistCauldronRecipe) holder.value())
                .anyMatch(recipe -> recipe.input().test(stack));
    }

    @Override
    public boolean isHandledOutput(ITypedIngredient<?> output) {
        ItemStack stack = output.getCastIngredient(VanillaTypes.ITEM_STACK);
        RecipeManager manager = recipeManager();
        if (stack == null || Minecraft.getInstance().level == null || manager == null) {
            return false;
        }
        if (AlchemistCauldronRecipeMaker.recipes.stream().anyMatch(recipe -> !recipe.resultByproduct().isEmpty()
                && ItemStack.isSameItemSameComponents(stack, recipe.resultByproduct()))) {
            return true;
        }
        if (ServerConfigs.ALLOW_CAULDRON_BREWING.get() && stack.has(DataComponents.POTION_CONTENTS)) {
            return true;
        }
        return manager.recipeMap().byType(RecipeRegistry.ALCHEMIST_CAULDRON_EMPTY_TYPE.get()).stream()
                .map(holder -> (EmptyAlchemistCauldronRecipe) holder.value())
                .anyMatch(recipe -> ItemStack.isSameItemSameComponents(stack, recipe.result()));
    }

    @Override
    public List<AlchemistCauldronJeiRecipe> getRecipesForInput(ITypedIngredient<?> input) {
        ItemStack stack = input.getCastIngredient(VanillaTypes.ITEM_STACK);
        RecipeManager manager = recipeManager();
        var level = Minecraft.getInstance().level;
        if (stack == null || level == null || manager == null) {
            return List.of();
        }
        List<AlchemistCauldronJeiRecipe> directRecipes = AlchemistCauldronRecipeMaker.recipes.stream()
                .filter(recipe -> recipe.matchesItem(stack))
                .toList();
        if (!directRecipes.isEmpty()) {
            return directRecipes;
        }
        Optional<FluidStack> fluidConversion = manager.recipeMap()
                .byType(RecipeRegistry.ALCHEMIST_CAULDRON_FILL_TYPE.get()).stream()
                .map(holder -> (FillAlchemistCauldronRecipe) holder.value())
                .filter(recipe -> recipe.input().test(stack))
                .map(FillAlchemistCauldronRecipe::result)
                .findFirst();
        if (fluidConversion.isEmpty()) {
            fluidConversion = Optional.of(PotionFluid.from(stack));
        }
        return fluidConversion.map(inputFluid -> AlchemistCauldronRecipeMaker.recipes.stream()
                        .filter(recipe -> FluidStack.isSameFluidSameComponents(recipe.fluidIn(), inputFluid)).toList())
                .orElse(List.of());
    }

    @Override
    public List<AlchemistCauldronJeiRecipe> getRecipesForOutput(ITypedIngredient<?> output) {
        ItemStack stack = output.getCastIngredient(VanillaTypes.ITEM_STACK);
        RecipeManager manager = recipeManager();
        if (stack == null || Minecraft.getInstance().level == null || manager == null) {
            return List.of();
        }
        Optional<FluidStack> fluidConversion = manager.recipeMap()
                .byType(RecipeRegistry.ALCHEMIST_CAULDRON_EMPTY_TYPE.get()).stream()
                .map(holder -> (EmptyAlchemistCauldronRecipe) holder.value())
                .filter(recipe -> ItemStack.isSameItemSameComponents(stack, recipe.result()))
                .map(EmptyAlchemistCauldronRecipe::fluid)
                .findFirst();
        if (fluidConversion.isEmpty() && ServerConfigs.ALLOW_CAULDRON_BREWING.get()) {
            FluidStack potionFluid = PotionFluid.from(stack);
            if (!potionFluid.isEmpty()) {
                fluidConversion = Optional.of(potionFluid);
            }
        }
        return fluidConversion.map(outputFluid -> AlchemistCauldronRecipeMaker.recipes.stream()
                        .filter(recipe -> recipe.results().stream()
                                .anyMatch(result -> FluidStack.isSameFluidSameComponents(result, outputFluid)))
                        .toList())
                .orElse(List.of());
    }

    @Override
    public List<AlchemistCauldronJeiRecipe> getAllRecipes() {
        return AlchemistCauldronRecipeMaker.recipes;
    }
}
