package io.redspace.ironsspellbooks.recipe_types.alchemist_cauldron;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.redspace.ironsspellbooks.registries.RecipeRegistry;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidStackTemplate;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Recipe Type for brewing new liquids in the cauldron based on a base liquid and a reagent item
 */
public record BrewAlchemistCauldronRecipe(FluidStackTemplate fluidInTemplate, Ingredient reagent,
                                          List<FluidStackTemplate> resultTemplates,
                                          Optional<ItemStackTemplate> byproductTemplate) implements Recipe<BrewAlchemistCauldronRecipe.Input> {

    public static BrewAlchemistCauldronRecipe.Builder builder() {
        return new BrewAlchemistCauldronRecipe.Builder();
    }

    public record Input(FluidStack fluidIn, ItemStack reagent) implements RecipeInput {
        @Override
        public ItemStack getItem(int index) {
            return reagent;
        }

        @Override
        public int size() {
            return 1;
        }
    }

    public FluidStack fluidIn() {
        return fluidInTemplate.create();
    }

    public List<FluidStack> results() {
        return this.resultTemplates.stream().map(FluidStackTemplate::create).toList();
    }

    public Optional<ItemStack> byproduct() {
        return byproductTemplate.map(ItemStackTemplate::create);
    }

    @Override
    public boolean matches(BrewAlchemistCauldronRecipe.Input input, Level level) {
        return FluidStack.isSameFluidSameComponents(fluidInTemplate.create(), input.fluidIn()) && reagent.test(input.reagent());
    }

    @Override
    public ItemStack assemble(BrewAlchemistCauldronRecipe.Input input) {
        // recipe does not yield items
        return ItemStack.EMPTY.copy();
    }

    public boolean canCraftInDimensions(int width, int height) {
        return false;
    }

    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return ItemStack.EMPTY.copy();
    }

    @Override
    public String group() {
        return "";
    }

    @Override
    public boolean showNotification() {
        return false;
    }

    @Override
    public net.minecraft.world.item.crafting.RecipeBookCategory recipeBookCategory() {
        return net.minecraft.world.item.crafting.RecipeBookCategories.CRAFTING_MISC;
    }

    @Override
    public net.minecraft.world.item.crafting.PlacementInfo placementInfo() {
        return net.minecraft.world.item.crafting.PlacementInfo.NOT_PLACEABLE;
    }

    @Override
    public RecipeSerializer<? extends Recipe<BrewAlchemistCauldronRecipe.Input>> getSerializer() {
        return RecipeRegistry.ALCHEMIST_CAULDRON_BREW_SERIALIZER.get();
    }

    @Override
    public RecipeType<? extends Recipe<BrewAlchemistCauldronRecipe.Input>> getType() {
        return RecipeRegistry.ALCHEMIST_CAULDRON_BREW_TYPE.get();
    }

    public static class Serializer {

        public static final MapCodec<BrewAlchemistCauldronRecipe> CODEC = RecordCodecBuilder.mapCodec(builder -> builder.group(
                FluidStackTemplate.CODEC.fieldOf("base_fluid").forGetter(BrewAlchemistCauldronRecipe::fluidInTemplate),
                Ingredient.CODEC.fieldOf("input").forGetter(BrewAlchemistCauldronRecipe::reagent),
                Codec.list(FluidStackTemplate.CODEC).fieldOf("results").forGetter(BrewAlchemistCauldronRecipe::resultTemplates),
                ItemStackTemplate.CODEC.optionalFieldOf("byproduct").forGetter(BrewAlchemistCauldronRecipe::byproductTemplate)
        ).apply(builder, BrewAlchemistCauldronRecipe::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, BrewAlchemistCauldronRecipe> STREAM_CODEC = StreamCodec.composite(
                FluidStackTemplate.STREAM_CODEC, BrewAlchemistCauldronRecipe::fluidInTemplate,
                Ingredient.CONTENTS_STREAM_CODEC, BrewAlchemistCauldronRecipe::reagent,
                ByteBufCodecs.fromCodec(Codec.list(FluidStackTemplate.CODEC)), BrewAlchemistCauldronRecipe::resultTemplates,
                ByteBufCodecs.optional(ItemStackTemplate.STREAM_CODEC), BrewAlchemistCauldronRecipe::byproductTemplate,
                BrewAlchemistCauldronRecipe::new
        );


        public MapCodec<BrewAlchemistCauldronRecipe> codec() {
            return CODEC;
        }

        public StreamCodec<RegistryFriendlyByteBuf, BrewAlchemistCauldronRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }

    public static class Builder implements RecipeBuilder {

        FluidStack input = null;
        Ingredient reagent = null;
        List<FluidStack> results = new ArrayList<>();
        ItemStack byproduct = null;

        public Builder withInput(Holder<Fluid> fluid, int amount) {
            return withInput(new FluidStack(fluid, amount));
        }

        public Builder withInput(FluidStack fluidStack) {
            this.input = fluidStack;
            return this;
        }

        public Builder withReagent(Item item) {
            this.reagent = Ingredient.of(item);
            return this;
        }

        public Builder withReagent(ItemStack item) {
            this.reagent = Ingredient.of(item.getItem());
            return this;
        }

        public Builder withReagent(TagKey<Item> item) {
            this.reagent = BuiltInRegistries.ITEM.getTags()
                    .filter(namedTag -> namedTag.key().equals(item))
                    .findFirst()
                    .<Ingredient>map(Ingredient::of)
                    .orElseGet(() -> Ingredient.of(net.minecraft.core.HolderSet.direct(
                            java.util.stream.StreamSupport.stream(BuiltInRegistries.ITEM.getTagOrEmpty(item).spliterator(), false).toList())));
            return this;
        }

        public Builder withResult(FluidStack fluidStack) {
            results.add(fluidStack);
            return this;
        }

        public Builder withResult(Holder<Fluid> fluid, int amount) {
            return withResult(new FluidStack(fluid, amount));
        }

        public Builder withByproduct(ItemStack item) {
            this.byproduct = item;
            return this;
        }

        public Builder withByproduct(Holder<Item> item) {
            return withByproduct(new ItemStack(item));
        }

        public Builder withByproduct(Item item) {
            return withByproduct(new ItemStack(item));
        }

        @Override
        public ResourceKey<Recipe<?>> defaultId() {
            return ResourceKey.create(Registries.RECIPE, BuiltInRegistries.FLUID.getKey(results.getFirst().getFluid()).withPrefix("alchemist_cauldron/brew_"));
        }

        @Override
        public RecipeBuilder unlockedBy(String name, Criterion<?> criterion) {
            return this;
        }

        @Override
        public RecipeBuilder group(@Nullable String groupName) {
            return this;
        }
        public Item getResult() {
            return Items.AIR;
        }

        @Override
        public void save(RecipeOutput recipeOutput, ResourceKey<Recipe<?>> id) {
            //todo: validity check results' size, custom throw (instead of null)
            Objects.requireNonNull(input);
            Objects.requireNonNull(reagent);
            recipeOutput.accept(id, new BrewAlchemistCauldronRecipe(FluidStackTemplate.fromNonEmptyStack(input), reagent, results.stream().map(FluidStackTemplate::fromNonEmptyStack).toList(), Optional.ofNullable(byproduct).map(ItemStackTemplate::fromNonEmptyStack)), null);
        }

        public void save(RecipeOutput recipeOutput) {
            save(recipeOutput, defaultId());
        }

        public void saveSoak(RecipeOutput recipeOutput) {
            save(recipeOutput, ResourceKey.create(Registries.RECIPE, BuiltInRegistries.ITEM.getKey(byproduct.getItem()).withPrefix("alchemist_cauldron/soak_")));
        }
    }
}
