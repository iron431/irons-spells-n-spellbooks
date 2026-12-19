package io.redspace.ironsspellbooks.jei;

import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.item.Scroll;
import io.redspace.ironsspellbooks.registries.BlockRegistry;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.IFocus;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.advanced.IRecipeManagerPlugin;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.IntStream;

/**
 * Creates imbue recipes on lookup, as jei holding layouts for every item, spell, and level combination can exhaust the heap in large modpacks
 */
public class ArcaneAnvilImbueHandler implements IRecipeManagerPlugin {
    private Set<Item> imbueable = Set.of();
    private List<ItemStack> scrolls = List.of();
    private List<ArcaneAnvilJeiRecipe> exampleRecipes = List.of();

    void load(JeiPlugin.ItemFinder itemFinder) {
        var spells = SpellRegistry.getEnabledSpells();
        this.imbueable = itemFinder.imbueable;
        this.scrolls = spells.stream()
                .flatMap(spell -> IntStream.rangeClosed(spell.getMinLevel(), spell.getMaxLevel()).mapToObj(level -> ArcaneAnvilRecipeMaker.getScrollStack(spell, level)))
                .toList();
        var exampleScrolls = spells.stream().map(spell -> ArcaneAnvilRecipeMaker.getScrollStack(spell, spell.getMinLevel())).toList();
        this.exampleRecipes = imbueable.stream().map(item -> new ArcaneAnvilJeiRecipe(item, exampleScrolls)).toList();
    }

    @Override
    public <V> List<RecipeType<?>> getRecipeTypes(IFocus<V> focus) {
        var ingredient = focus.getTypedValue();
        boolean handled = isArcaneAnvil(ingredient) || switch (focus.getRole()) {
            case INPUT -> isHandledInput(ingredient);
            case OUTPUT -> isHandledOutput(ingredient);
            default -> false;
        };
        return handled ? List.of(ArcaneAnvilRecipeCategory.ARCANE_ANVIL_RECIPE_RECIPE_TYPE) : List.of();
    }

    @Override
    public <T, V> List<T> getRecipes(IRecipeCategory<T> recipeCategory, IFocus<V> focus) {
        if (!(recipeCategory instanceof ArcaneAnvilRecipeCategory)) {
            return List.of();
        }
        var ingredient = focus.getTypedValue();
        if (isArcaneAnvil(ingredient)) {
            // safe cast due to instanceof
            return (List<T>) exampleRecipes;
        }
        if (focus.getRole() == RecipeIngredientRole.INPUT) {
            if (isHandledInput(ingredient)) {
                // safe cast due to instanceof
                return (List<T>) getRecipesForInput(ingredient);
            }
        } else if (focus.getRole() == RecipeIngredientRole.OUTPUT) {
            if (isHandledOutput(ingredient)) {
                // safe cast due to instanceof
                return (List<T>) getRecipesForOutput(ingredient);
            }
        }
        return List.of();
    }

    @Override
    public <T> List<T> getRecipes(IRecipeCategory<T> recipeCategory) {
        if (recipeCategory instanceof ArcaneAnvilRecipeCategory) {
            // safe cast due to instanceof
            return (List<T>) exampleRecipes;
        }
        return List.of();
    }

    private boolean isHandledInput(ITypedIngredient<?> input) {
        return isImbueable(input) || findScroll(input).isPresent();
    }

    private boolean isHandledOutput(ITypedIngredient<?> output) {
        return isImbueable(output);
    }

    private List<ArcaneAnvilJeiRecipe> getRecipesForInput(ITypedIngredient<?> input) {
        var recipes = new ArrayList<>(getRecipesForOutput(input));
        findScroll(input).map(List::of).ifPresent(scroll -> imbueable.forEach(item -> recipes.add(new ArcaneAnvilJeiRecipe(item, scroll))));
        return recipes;
    }

    private List<ArcaneAnvilJeiRecipe> getRecipesForOutput(ITypedIngredient<?> output) {
        return isImbueable(output) ? List.of(new ArcaneAnvilJeiRecipe(output.getIngredient(VanillaTypes.ITEM_STACK).orElseThrow().getItem(), scrolls)) : List.of();
    }

    private boolean isArcaneAnvil(ITypedIngredient<?> ingredient) {
        var stack = ingredient.getIngredient(VanillaTypes.ITEM_STACK).orElse(null);
        return stack != null && stack.is(BlockRegistry.ARCANE_ANVIL_BLOCK.get().asItem());
    }

    private boolean isImbueable(ITypedIngredient<?> ingredient) {
        var stack = ingredient.getIngredient(VanillaTypes.ITEM_STACK).orElse(null);
        return stack != null && imbueable.contains(stack.getItem());
    }

    private Optional<ItemStack> findScroll(ITypedIngredient<?> ingredient) {
        var stack = ingredient.getIngredient(VanillaTypes.ITEM_STACK).orElse(null);
        if (stack == null || !(stack.getItem() instanceof Scroll) || !ISpellContainer.isSpellContainer(stack)) {
            return Optional.empty();
        }
        var container = ISpellContainer.get(stack);
        return scrolls.stream().filter(scroll -> container.equals(ISpellContainer.get(scroll))).findFirst();
    }
}
