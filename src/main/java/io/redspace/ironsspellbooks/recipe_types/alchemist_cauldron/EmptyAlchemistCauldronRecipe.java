package io.redspace.ironsspellbooks.recipe_types.alchemist_cauldron;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.redspace.ironsspellbooks.IronsSpellbooks;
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
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidStackTemplate;
import org.jetbrains.annotations.Nullable;

/**
 * Recipe Type for taking liquids out of the cauldron (emptying cauldron)
 */
public record EmptyAlchemistCauldronRecipe(Ingredient input, ItemStackTemplate resultTemplate,
                                           FluidStackTemplate fluidTemplate,
                                           Holder<SoundEvent> emptySound) implements Recipe<EmptyAlchemistCauldronRecipe.Input> {
    public record Input(ItemStack item, FluidStack fluid) implements RecipeInput {
        @Override
        public ItemStack getItem(int index) {
            return item;
        }

        @Override
        public int size() {
            return 1;
        }
    }

    public ItemStack result() {
        return resultTemplate.create();
    }

    public FluidStack fluid() {
        return fluidTemplate.create();
    }

    @Override
    public boolean matches(EmptyAlchemistCauldronRecipe.Input input, Level level) {
        return this.input.test(input.item()) && input.fluid.getAmount() >= fluidTemplate.amount() && FluidStack.isSameFluidSameComponents(fluidTemplate.create(), input.fluid);
    }

    @Override
    public ItemStack assemble(EmptyAlchemistCauldronRecipe.Input input) {
        return resultTemplate.create();
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    public boolean canCraftInDimensions(int width, int height) {
        return false;
    }

    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return resultTemplate.create();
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
    public RecipeSerializer<? extends Recipe<EmptyAlchemistCauldronRecipe.Input>> getSerializer() {
        return RecipeRegistry.ALCHEMIST_CAULDRON_EMPTY_SERIALIZER.get();
    }

    @Override
    public RecipeType<? extends Recipe<EmptyAlchemistCauldronRecipe.Input>> getType() {
        return RecipeRegistry.ALCHEMIST_CAULDRON_EMPTY_TYPE.get();
    }

    public static class Serializer {
        public static final MapCodec<EmptyAlchemistCauldronRecipe> CODEC = RecordCodecBuilder.mapCodec(builder -> builder.group(
                Ingredient.CODEC.fieldOf("input").forGetter(EmptyAlchemistCauldronRecipe::input),
                ItemStackTemplate.CODEC.fieldOf("result").forGetter(EmptyAlchemistCauldronRecipe::resultTemplate),
                FluidStackTemplate.CODEC.fieldOf("fluid").forGetter(EmptyAlchemistCauldronRecipe::fluidTemplate),
                BuiltInRegistries.SOUND_EVENT.holderByNameCodec().optionalFieldOf("sound", BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.BOTTLE_FILL)).forGetter(EmptyAlchemistCauldronRecipe::emptySound)
        ).apply(builder, EmptyAlchemistCauldronRecipe::new));
        public static final StreamCodec<RegistryFriendlyByteBuf, EmptyAlchemistCauldronRecipe> STREAM_CODEC = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC, EmptyAlchemistCauldronRecipe::input,
                ItemStackTemplate.STREAM_CODEC, EmptyAlchemistCauldronRecipe::resultTemplate,
                FluidStackTemplate.STREAM_CODEC, EmptyAlchemistCauldronRecipe::fluidTemplate,
                ByteBufCodecs.holderRegistry(Registries.SOUND_EVENT), EmptyAlchemistCauldronRecipe::emptySound,
                EmptyAlchemistCauldronRecipe::new
        );

        public MapCodec<EmptyAlchemistCauldronRecipe> codec() {
            return CODEC;
        }

        public StreamCodec<RegistryFriendlyByteBuf, EmptyAlchemistCauldronRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }

    public static class Builder implements RecipeBuilder {

        SoundEvent soundEvent = SoundEvents.BOTTLE_FILL;
        Ingredient input = null;
        ItemStack returned = null;
        FluidStack fluid = null;

        public Builder withInput(Item input) {
            this.input = Ingredient.of(input);
            return this;
        }

        public Builder withReturnItem(Item returned) {
            this.returned = new ItemStack(returned);
            return this;
        }

        public Builder withFluid(Holder<Fluid> fluid, int amount) {
            return withFluid(new FluidStack(fluid, amount));
        }

        public Builder withSound(SoundEvent soundEvent) {
            this.soundEvent = soundEvent;
            return this;
        }

        public Builder withFluid(FluidStack fluidStack) {
            this.fluid = fluidStack;
            return this;
        }

        @Override
        public ResourceKey<Recipe<?>> defaultId() {
            return ResourceKey.create(Registries.RECIPE, IronsSpellbooks.id("alchemist_cauldron/empty_" + BuiltInRegistries.ITEM.getKey(returned.getItem()).getPath()));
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
            return returned.getItem();
        }

        public void save(RecipeOutput recipeOutput) {
            save(recipeOutput, defaultId());
        }

        @Override
        public void save(RecipeOutput recipeOutput, ResourceKey<Recipe<?>> id) {
            recipeOutput.accept(id, new EmptyAlchemistCauldronRecipe(input, ItemStackTemplate.fromNonEmptyStack(returned), FluidStackTemplate.fromNonEmptyStack(fluid), BuiltInRegistries.SOUND_EVENT.wrapAsHolder(soundEvent)), null);
        }
    }
}
