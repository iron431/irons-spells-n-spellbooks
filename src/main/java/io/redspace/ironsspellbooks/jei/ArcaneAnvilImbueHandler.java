package io.redspace.ironsspellbooks.jei;

import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.item.Scroll;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.advanced.ISimpleRecipeManagerPlugin;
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
public class ArcaneAnvilImbueHandler implements ISimpleRecipeManagerPlugin<ArcaneAnvilJeiRecipe> {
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
    public boolean isHandledInput(ITypedIngredient<?> input) {
        return isImbueable(input) || findScroll(input).isPresent();
    }

    @Override
    public boolean isHandledOutput(ITypedIngredient<?> output) {
        return isImbueable(output);
    }

    @Override
    public List<ArcaneAnvilJeiRecipe> getRecipesForInput(ITypedIngredient<?> input) {
        var recipes = new ArrayList<>(getRecipesForOutput(input));
        findScroll(input).map(List::of).ifPresent(scroll -> imbueable.forEach(item -> recipes.add(new ArcaneAnvilJeiRecipe(item, scroll))));
        return recipes;
    }

    @Override
    public List<ArcaneAnvilJeiRecipe> getRecipesForOutput(ITypedIngredient<?> output) {
        return isImbueable(output) ? List.of(new ArcaneAnvilJeiRecipe(output.getCastIngredient(VanillaTypes.ITEM_STACK).getItem(), scrolls)) : List.of();
    }

    @Override
    public List<ArcaneAnvilJeiRecipe> getAllRecipes() {
        return exampleRecipes;
    }

    private boolean isImbueable(ITypedIngredient<?> ingredient) {
        var stack = ingredient.getCastIngredient(VanillaTypes.ITEM_STACK);
        return stack != null && imbueable.contains(stack.getItem());
    }

    private Optional<ItemStack> findScroll(ITypedIngredient<?> ingredient) {
        var stack = ingredient.getCastIngredient(VanillaTypes.ITEM_STACK);
        if (stack == null || !(stack.getItem() instanceof Scroll) || !ISpellContainer.isSpellContainer(stack)) {
            return Optional.empty();
        }
        var container = ISpellContainer.get(stack);
        return scrolls.stream().filter(scroll -> container.equals(ISpellContainer.get(scroll))).findFirst();
    }
}
