package io.redspace.ironsspellbooks.registries;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.recipe_types.NoAdditionSmithingTransformRecipe;
import io.redspace.ironsspellbooks.recipe_types.alchemist_cauldron.BrewAlchemistCauldronRecipe;
import io.redspace.ironsspellbooks.recipe_types.alchemist_cauldron.EmptyAlchemistCauldronRecipe;
import io.redspace.ironsspellbooks.recipe_types.alchemist_cauldron.FillAlchemistCauldronRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class RecipeRegistry {
    private static final DeferredRegister<RecipeType<?>> RECIPE_TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, IronsSpellbooks.MODID);
    private static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, IronsSpellbooks.MODID);

    public static void register(IEventBus eventBus) {
        RECIPE_TYPES.register(eventBus);
        RECIPE_SERIALIZERS.register(eventBus);
    }

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<FillAlchemistCauldronRecipe>> ALCHEMIST_CAULDRON_FILL_SERIALIZER = RECIPE_SERIALIZERS.register("alchemist_cauldron_fill", () -> new RecipeSerializer<>(new FillAlchemistCauldronRecipe.Serializer().codec(), new FillAlchemistCauldronRecipe.Serializer().streamCodec()));
    public static final DeferredHolder<RecipeType<?>, RecipeType<FillAlchemistCauldronRecipe>> ALCHEMIST_CAULDRON_FILL_TYPE = RECIPE_TYPES.register("alchemist_cauldron_fill",
            // weird syntax, see https://docs.neoforged.net/docs/resources/server/recipes/custom/#the-recipe-type
            registry -> new RecipeType<FillAlchemistCauldronRecipe>() {
                @Override
                public String toString() {
                    return registry.toString();
                }
            });

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<EmptyAlchemistCauldronRecipe>> ALCHEMIST_CAULDRON_EMPTY_SERIALIZER = RECIPE_SERIALIZERS.register("alchemist_cauldron_empty", () -> new RecipeSerializer<>(new EmptyAlchemistCauldronRecipe.Serializer().codec(), new EmptyAlchemistCauldronRecipe.Serializer().streamCodec()));
    public static final DeferredHolder<RecipeType<?>, RecipeType<EmptyAlchemistCauldronRecipe>> ALCHEMIST_CAULDRON_EMPTY_TYPE = RECIPE_TYPES.register("alchemist_cauldron_empty",
            registry -> new RecipeType<EmptyAlchemistCauldronRecipe>() {
                @Override
                public String toString() {
                    return registry.toString();
                }
            });

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<BrewAlchemistCauldronRecipe>> ALCHEMIST_CAULDRON_BREW_SERIALIZER
            = RECIPE_SERIALIZERS.register("alchemist_cauldron_brew", () -> new RecipeSerializer<>(new BrewAlchemistCauldronRecipe.Serializer().codec(), new BrewAlchemistCauldronRecipe.Serializer().streamCodec()));
    public static final DeferredHolder<RecipeType<?>, RecipeType<BrewAlchemistCauldronRecipe>> ALCHEMIST_CAULDRON_BREW_TYPE
            = RECIPE_TYPES.register("alchemist_cauldron_brew", registry -> new RecipeType<BrewAlchemistCauldronRecipe>() {
        @Override
        public String toString() {
            return registry.toString();
        }
    });
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<NoAdditionSmithingTransformRecipe>> SMITHING_TRANSFORM_NO_ADDITION_SERIALIZER =
            RECIPE_SERIALIZERS.register("smithing_transform_no_addition", () -> new RecipeSerializer<>(new NoAdditionSmithingTransformRecipe.Serializer().codec(), new NoAdditionSmithingTransformRecipe.Serializer().streamCodec()));

}
