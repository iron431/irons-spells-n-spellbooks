package io.redspace.ironsspellbooks.jei;

import mezz.jei.api.recipe.vanilla.IJeiAnvilRecipe;
import mezz.jei.api.recipe.vanilla.IVanillaRecipeFactory;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Repairable;

import java.util.List;
import java.util.stream.Stream;

public class VanillaAnvilRecipeMaker {

    static List<IJeiAnvilRecipe> getAnvilRepairRecipes(IVanillaRecipeFactory vanillaRecipeFactory, JeiPlugin.ItemFinder itemFinder) {
        return Stream.concat(
                getArmorRepairRecipes(vanillaRecipeFactory, itemFinder),
                getItemRepairRecipes(vanillaRecipeFactory, itemFinder)
        ).toList();
    }

    private static List<ItemStack> getRepairMaterials(Item item) {
        Repairable repairable = item.components().get(DataComponents.REPAIRABLE);
        if (repairable == null) {
            return List.of();
        }
        return repairable.items().stream().map(holder -> holder.value().getDefaultInstance()).toList();
    }

    static Stream<IJeiAnvilRecipe> getItemRepairRecipes(IVanillaRecipeFactory vanillaRecipeFactory, JeiPlugin.ItemFinder itemFinder) {
        return itemFinder.ironsTieredItems.stream()
                .flatMap(item -> createRepairRecipes(vanillaRecipeFactory, item));
    }

    static Stream<IJeiAnvilRecipe> getArmorRepairRecipes(IVanillaRecipeFactory vanillaRecipeFactory, JeiPlugin.ItemFinder itemFinder) {
        return itemFinder.ironsArmorItems.stream()
                .flatMap(item -> createRepairRecipes(vanillaRecipeFactory, item));
    }

    private static Stream<IJeiAnvilRecipe> createRepairRecipes(IVanillaRecipeFactory vanillaRecipeFactory, Item item) {
        ItemStack damagedThreeQuarters = new ItemStack(item);
        if (!damagedThreeQuarters.isDamageableItem()) {
            return Stream.empty();
        }
        damagedThreeQuarters.setDamageValue(damagedThreeQuarters.getMaxDamage() * 3 / 4);
        ItemStack damagedHalf = new ItemStack(item);
        damagedHalf.setDamageValue(damagedHalf.getMaxDamage() / 2);

        var itemId = BuiltInRegistries.ITEM.getKey(item);
        IJeiAnvilRecipe repairWithSame = vanillaRecipeFactory.createAnvilRecipe(
                List.of(damagedThreeQuarters), List.of(damagedThreeQuarters), List.of(damagedHalf),
                itemId.withPrefix("anvil_repair/same/"));

        List<ItemStack> repairMaterials = getRepairMaterials(item);
        if (repairMaterials.isEmpty()) {
            return Stream.of(repairWithSame);
        }

        ItemStack damagedFully = new ItemStack(item);
        damagedFully.setDamageValue(damagedFully.getMaxDamage());
        IJeiAnvilRecipe repairWithMaterial = vanillaRecipeFactory.createAnvilRecipe(
                List.of(damagedFully), repairMaterials, List.of(damagedThreeQuarters),
                itemId.withPrefix("anvil_repair/material/"));
        return Stream.of(repairWithSame, repairWithMaterial);
    }
}
