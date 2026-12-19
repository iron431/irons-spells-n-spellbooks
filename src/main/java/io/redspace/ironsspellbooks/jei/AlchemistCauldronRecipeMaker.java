package io.redspace.ironsspellbooks.jei;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.config.ServerConfigs;
import io.redspace.ironsspellbooks.fluids.PotionFluid;
import io.redspace.ironsspellbooks.item.InkItem;
import io.redspace.ironsspellbooks.recipe_types.alchemist_cauldron.BrewAlchemistCauldronRecipe;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import io.redspace.ironsspellbooks.registries.RecipeRegistry;
import mezz.jei.api.recipe.vanilla.IVanillaRecipeFactory;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.BrewingInput;
import net.minecraft.world.item.crafting.BrewingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

public final class AlchemistCauldronRecipeMaker {
    public static List<AlchemistCauldronJeiRecipe> recipes = List.of();

    private AlchemistCauldronRecipeMaker() {
    }

    static RecipeManager getRecipeManager() {
        MinecraftServer server = Minecraft.getInstance().getSingleplayerServer();
        return server == null ? null : server.getRecipeManager();
    }

    static List<AlchemistCauldronJeiRecipe> getRecipes(IVanillaRecipeFactory vanillaRecipeFactory, JeiPlugin.ItemFinder itemFinder) {
        recipes = Stream.of(
                        getScrollRecipes(),
                        getCauldronRecipes(),
                        getPotionRecipes())
                .flatMap(Function.identity())
                .toList();
        return recipes;
    }

    private static Stream<AlchemistCauldronJeiRecipe> getScrollRecipes() {
        return Stream.of(SpellRarity.values())
                .map(AlchemistCauldronRecipeMaker::enumerateSpellsForRarity);
    }

    private static Stream<AlchemistCauldronJeiRecipe> getCauldronRecipes() {
        RecipeManager manager = getRecipeManager();
        if (manager == null) {
            return Stream.empty();
        }
        return manager.recipeMap().byType(RecipeRegistry.ALCHEMIST_CAULDRON_BREW_TYPE.get()).stream()
                .map(holder -> (BrewAlchemistCauldronRecipe) holder.value())
                .map(recipe -> new AlchemistCauldronJeiRecipe(
                        recipe.reagent(), recipe.fluidIn(), recipe.results(), recipe.byproduct().orElse(ItemStack.EMPTY)));
    }

    private static Stream<AlchemistCauldronJeiRecipe> getPotionRecipes() {
        if (!ServerConfigs.ALLOW_CAULDRON_BREWING.get()) {
            return Stream.empty();
        }
        RecipeManager manager = getRecipeManager();
        var level = Minecraft.getInstance().level;
        if (manager == null || level == null) {
            return Stream.empty();
        }

        List<ItemStack> potionInputs = level.registryAccess().lookupOrThrow(Registries.POTION).listElements()
                .flatMap(potion -> Stream.of(Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION)
                        .map(item -> PotionContents.createItemStack(item, potion)))
                .toList();

        return manager.recipeMap().byType(RecipeType.BREWING).stream()
                .map(holder -> (BrewingRecipe) holder.value())
                .flatMap(recipe -> potionInputs.stream()
                        .filter(recipe.getInput()::test)
                        .flatMap(potion -> recipe.getReagent().ingredient().items()
                                .map(holder -> holder.value().getDefaultInstance())
                                .filter(recipe.getReagent()::test)
                                .map(reagent -> java.util.Map.entry(reagent, recipe.assemble(new BrewingInput(potion, reagent))))
                                .filter(result -> !result.getValue().isEmpty())
                                .map(result -> new AlchemistCauldronJeiRecipe(
                                        Ingredient.of(result.getKey().getItem()),
                                        PotionFluid.from(potion), List.of(PotionFluid.from(result.getValue())), ItemStack.EMPTY))));
    }

    private static AlchemistCauldronJeiRecipe enumerateSpellsForRarity(SpellRarity spellRarity) {
        ItemStack scrollStack = new ItemStack(ItemRegistry.SCROLL.get());
        List<ItemStack> scrolls = SpellRegistry.getEnabledSpells().stream()
                .flatMap(spell -> java.util.stream.IntStream.rangeClosed(spell.getMinLevel(), spell.getMaxLevel())
                        .filter(level -> spell.getRarity(level) == spellRarity)
                        .mapToObj(level -> getScrollStack(scrollStack, spell, level)))
                .toList();

        FluidStack ink = new FluidStack(InkItem.getInkForRarity(spellRarity).fluid(), 250);
        FluidStack water = new FluidStack(Fluids.WATER, 250);
        return new AlchemistCauldronJeiRecipe(Ingredient.of(ItemRegistry.SCROLL.get()), scrolls, true,
                water, List.of(ink), ItemStack.EMPTY);
    }

    private static ItemStack getScrollStack(ItemStack stack, AbstractSpell spell, int spellLevel) {
        ItemStack scrollStack = stack.copy();
        ISpellContainer.createScrollContainer(spell, spellLevel, scrollStack);
        return scrollStack;
    }
}
