package io.redspace.ironsspellbooks.jei;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;

public record AlchemistCauldronJeiRecipe(
        Ingredient itemIn,
        List<ItemStack> itemInputs,
        boolean exactStackInputs,
        FluidStack fluidIn,
        List<FluidStack> results,
        ItemStack resultByproduct
) {
    public AlchemistCauldronJeiRecipe(Ingredient itemIn, FluidStack fluidIn, List<FluidStack> results, ItemStack resultByproduct) {
        this(itemIn, itemIn.items().map(holder -> holder.value().getDefaultInstance()).toList(), false,
                fluidIn, results, resultByproduct);
    }

    public boolean matchesItem(ItemStack stack) {
        if (exactStackInputs) {
            return itemInputs.stream().anyMatch(input -> ItemStack.isSameItemSameComponents(input, stack));
        }
        return itemIn.test(stack);
    }
}
