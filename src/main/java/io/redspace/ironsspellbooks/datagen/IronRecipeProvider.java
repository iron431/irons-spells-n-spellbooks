package io.redspace.ironsspellbooks.datagen;

import com.google.gson.JsonObject;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import io.redspace.ironsspellbooks.util.ModTags;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.common.Tags;

import java.util.function.Consumer;

public class IronRecipeProvider extends RecipeProvider {
    public IronRecipeProvider(PackOutput pOutput) {
        super(pOutput);
    }

    @Override
    protected void buildRecipes(Consumer<FinishedRecipe> recipeOutput) {
        quadRingSalvageRecipe(recipeOutput, ItemRegistry.FIREWARD_RING.get(), Ingredient.of(ItemRegistry.CINDER_ESSENCE.get()));
        simpleRingSalvageRecipe(recipeOutput, ItemRegistry.FROSTWARD_RING.get(), Ingredient.of(ItemRegistry.ICE_CRYSTAL.get()));
        simpleRingSalvageRecipe(recipeOutput, ItemRegistry.POISONWARD_RING.get(), Ingredient.of(ItemRegistry.NATURE_RUNE.get()));
        quadRingSalvageRecipe(recipeOutput, ItemRegistry.COOLDOWN_RING.get(), Ingredient.of(Tags.Items.INGOTS_COPPER));
        simpleRingSalvageRecipe(recipeOutput, ItemRegistry.CAST_TIME_RING.get(), Ingredient.of(Items.AMETHYST_SHARD));
        simpleNecklaceSalvageRecipe(recipeOutput, ItemRegistry.HEAVY_CHAIN.get(), Ingredient.of(Items.CHAIN), Ingredient.of(Items.CHAIN));
        simpleRingSalvageRecipe(recipeOutput, ItemRegistry.EMERALD_STONEPLATE_RING.get(), Ingredient.of(Items.EXPERIENCE_BOTTLE));
        simpleNecklaceSalvageRecipe(recipeOutput, ItemRegistry.CONJURERS_TALISMAN.get(), Ingredient.of(Items.SKELETON_SKULL), Ingredient.of(Items.STRING));
        simpleNecklaceSalvageRecipe(recipeOutput, ItemRegistry.CONCENTRATION_AMULET.get(), Ingredient.of(ItemRegistry.MITHRIL_INGOT.get()), Ingredient.of(Items.CHAIN));
        simpleRingSalvageRecipe(recipeOutput, ItemRegistry.AFFINITY_RING.get(), Ingredient.of(Items.BUCKET));
        simpleRingSalvageRecipe(recipeOutput, ItemRegistry.VISIBILITY_RING.get(), Ingredient.of(Items.SPYGLASS));

        schoolArmorSmithing(recipeOutput, SchoolRegistry.FIRE.get(), "pyromancer");
        schoolArmorSmithing(recipeOutput, SchoolRegistry.ICE.get(), "cryomancer");
        schoolArmorSmithing(recipeOutput, SchoolRegistry.LIGHTNING.get(), "electromancer");
        schoolArmorSmithing(recipeOutput, SchoolRegistry.HOLY.get(), "priest");
        schoolArmorSmithing(recipeOutput, SchoolRegistry.BLOOD.get(), "cultist");
        schoolArmorSmithing(recipeOutput, SchoolRegistry.ENDER.get(), "shadowwalker");
        schoolArmorSmithing(recipeOutput, SchoolRegistry.EVOCATION.get(), "archevoker");
        schoolArmorSmithing(recipeOutput, SchoolRegistry.NATURE.get(), "plagued");

        upgradeOrbRecipe(recipeOutput, ItemRegistry.FIRE_RUNE.get(), ItemRegistry.FIRE_UPGRADE_ORB.get());
        upgradeOrbRecipe(recipeOutput, ItemRegistry.ICE_RUNE.get(), ItemRegistry.ICE_UPGRADE_ORB.get());
        upgradeOrbRecipe(recipeOutput, ItemRegistry.LIGHTNING_RUNE.get(), ItemRegistry.LIGHTNING_UPGRADE_ORB.get());
        upgradeOrbRecipe(recipeOutput, ItemRegistry.EVOCATION_RUNE.get(), ItemRegistry.EVOCATION_UPGRADE_ORB.get());
        upgradeOrbRecipe(recipeOutput, ItemRegistry.HOLY_RUNE.get(), ItemRegistry.HOLY_UPGRADE_ORB.get());
        upgradeOrbRecipe(recipeOutput, ItemRegistry.ENDER_RUNE.get(), ItemRegistry.ENDER_UPGRADE_ORB.get());
        upgradeOrbRecipe(recipeOutput, ItemRegistry.BLOOD_RUNE.get(), ItemRegistry.BLOOD_UPGRADE_ORB.get());
        upgradeOrbRecipe(recipeOutput, ItemRegistry.NATURE_RUNE.get(), ItemRegistry.NATURE_UPGRADE_ORB.get());
        upgradeOrbRecipe(recipeOutput, ItemRegistry.COOLDOWN_RUNE.get(), ItemRegistry.COOLDOWN_UPGRADE_ORB.get());
        upgradeOrbRecipe(recipeOutput, ItemRegistry.PROTECTION_RUNE.get(), ItemRegistry.PROTECTION_UPGRADE_ORB.get());
        upgradeOrbRecipe(recipeOutput, ItemRegistry.MANA_RUNE.get(), ItemRegistry.MANA_UPGRADE_ORB.get());

        focusRuneRecipe(recipeOutput, ItemRegistry.FIRE_RUNE.get(), ModTags.FIRE_FOCUS);
        focusRuneRecipe(recipeOutput, ItemRegistry.ICE_RUNE.get(), ModTags.ICE_FOCUS);
        focusRuneRecipe(recipeOutput, ItemRegistry.LIGHTNING_RUNE.get(), ModTags.LIGHTNING_FOCUS);
        focusRuneRecipe(recipeOutput, ItemRegistry.EVOCATION_RUNE.get(), ModTags.EVOCATION_FOCUS);
        focusRuneRecipe(recipeOutput, ItemRegistry.HOLY_RUNE.get(), ModTags.HOLY_FOCUS);
        focusRuneRecipe(recipeOutput, ItemRegistry.ENDER_RUNE.get(), ModTags.ENDER_FOCUS);
        focusRuneRecipe(recipeOutput, ItemRegistry.BLOOD_RUNE.get(), ModTags.BLOOD_FOCUS);
        focusRuneRecipe(recipeOutput, ItemRegistry.NATURE_RUNE.get(), ModTags.NATURE_FOCUS);
        focusRuneRecipe(recipeOutput, ItemRegistry.COOLDOWN_RUNE.get(), Ingredient.of(Items.PHANTOM_MEMBRANE), ItemRegistry.BLANK_RUNE.get());
        focusRuneRecipe(recipeOutput, ItemRegistry.PROTECTION_RUNE.get(), Ingredient.of(Items.PUFFERFISH), ItemRegistry.BLANK_RUNE.get());
        focusRuneRecipe(recipeOutput, ItemRegistry.MANA_RUNE.get(), Ingredient.of(ItemRegistry.ARCANE_ESSENCE.get()), ItemRegistry.BLANK_RUNE.get());
        focusRuneRecipe(recipeOutput, ItemRegistry.ENERGIZED_CORE.get(), Ingredient.of(ModTags.LIGHTNING_FOCUS), Items.COPPER_BLOCK);
        miscCraftingRecipes(recipeOutput);
        jewelryAndWeaponRecipes(recipeOutput);
        spellBookRecipes(recipeOutput);
        armorRecipes(recipeOutput);
        cookingAndStonecuttingRecipes(recipeOutput);

//        cauldronBottledInteraction(recipeOutput, ItemRegistry.BLOOD_VIAL, FluidRegistry.BLOOD);
//        cauldronBottledInteraction(recipeOutput, ItemRegistry.INK_COMMON, FluidRegistry.COMMON_INK);
//        cauldronBottledInteraction(recipeOutput, ItemRegistry.INK_UNCOMMON, FluidRegistry.UNCOMMON_INK);
//        cauldronBottledInteraction(recipeOutput, ItemRegistry.INK_RARE, FluidRegistry.RARE_INK);
//        cauldronBottledInteraction(recipeOutput, ItemRegistry.INK_EPIC, FluidRegistry.EPIC_INK);
//        cauldronBottledInteraction(recipeOutput, ItemRegistry.INK_LEGENDARY, FluidRegistry.LEGENDARY_INK);
//        cauldronBottledInteraction(recipeOutput, ItemRegistry.OAKSKIN_ELIXIR, FluidRegistry.OAKSKIN_ELIXIR_FLUID);
//        cauldronBottledInteraction(recipeOutput, ItemRegistry.GREATER_OAKSKIN_ELIXIR, FluidRegistry.GREATER_OAKSKIN_ELIXIR_FLUID);
//        cauldronBottledInteraction(recipeOutput, ItemRegistry.EVASION_ELIXIR, FluidRegistry.EVASION_ELIXIR_FLUID);
//        cauldronBottledInteraction(recipeOutput, ItemRegistry.GREATER_EVASION_ELIXIR, FluidRegistry.GREATER_EVASION_ELIXIR_FLUID);
//        cauldronBottledInteraction(recipeOutput, ItemRegistry.INVISIBILITY_ELIXIR, FluidRegistry.INVISIBILITY_ELIXIR_FLUID);
//        cauldronBottledInteraction(recipeOutput, ItemRegistry.GREATER_INVISIBILITY_ELIXIR, FluidRegistry.GREATER_INVISIBILITY_ELIXIR_FLUID);
//        cauldronBottledInteraction(recipeOutput, ItemRegistry.GREATER_HEALING_POTION, FluidRegistry.GREATER_HEALING_ELIXIR_FLUID);
//        cauldronBottledInteraction(recipeOutput, ItemRegistry.TIMELESS_SLURRY, FluidRegistry.TIMELESS_SLURRY_FLUID);
//        cauldronBottledInteraction(recipeOutput, ItemRegistry.ICE_VENOM_VIAL, FluidRegistry.ICE_VENOM_FLUID);
//        //todo: reimplement ice spider lure mechanics
////        cauldronBottledInteraction(recipeOutput, ItemRegistry.ICE_SPIDER_PHEROMONES, FluidRegistry.ICE_SPIDER_PHEROMONE_FLUID);
//
//        // fixme: modded buckets, even with water, wont work
//        //  update: is this what the #c:buckets/water tag is for?
//        //          not sure how to return the correct bucket after the fact
//        new FillAlchemistCauldronRecipe.Builder()
//                .withInput(Items.WATER_BUCKET)
//                .withReturnItem(Items.BUCKET)
//                .withFluid(new FluidStack(Fluids.WATER, 1000))
//                .withSound(SoundEvents.BUCKET_EMPTY)
//                .mustFitAll(false)
//                .save(recipeOutput);
//        new EmptyAlchemistCauldronRecipe.Builder()
//                .withInput(Items.BUCKET)
//                .withReturnItem(Items.WATER_BUCKET)
//                .withFluid(new FluidStack(Fluids.WATER, 1000))
//                .withSound(SoundEvents.BUCKET_FILL)
//                .save(recipeOutput);
//
//
//        // Upgrade common ink -> uncommon
//        BrewAlchemistCauldronRecipe.builder()
//                .withInput(FluidRegistry.COMMON_INK, 1000)
//                .withReagent(Tags.Items.INGOTS_COPPER)
//                .withResult(FluidRegistry.UNCOMMON_INK, 250)
//                .save(recipeOutput);
//        // Upgrade uncommon ink -> rare
//        BrewAlchemistCauldronRecipe.builder()
//                .withInput(FluidRegistry.UNCOMMON_INK, 1000)
//                .withReagent(Tags.Items.INGOTS_IRON)
//                .withResult(FluidRegistry.RARE_INK, 250)
//                .save(recipeOutput);
//        // Upgrade rare ink -> epic
//        BrewAlchemistCauldronRecipe.builder()
//                .withInput(FluidRegistry.RARE_INK, 1000)
//                .withReagent(Tags.Items.INGOTS_GOLD)
//                .withResult(FluidRegistry.EPIC_INK, 250)
//                .save(recipeOutput);
//        // Upgrade epic ink -> legendary
//        BrewAlchemistCauldronRecipe.builder()
//                .withInput(FluidRegistry.EPIC_INK, 1000)
//                .withReagent(Tags.Items.GEMS_AMETHYST)
//                .withResult(FluidRegistry.LEGENDARY_INK, 250)
//                .save(recipeOutput);
//
//        //Elixir Recipes
//        //oakskin
//        BrewAlchemistCauldronRecipe.builder()
//                .withInput(PotionFluid.of(500, Potions.STRONG_HEALING, PotionFluid.BottleType.REGULAR))
//                .withReagent(Items.OAK_LOG)
//                .withResult(FluidRegistry.OAKSKIN_ELIXIR_FLUID, 250)
//                .save(recipeOutput);
//        BrewAlchemistCauldronRecipe.builder()
//                .withInput(FluidRegistry.OAKSKIN_ELIXIR_FLUID, 500)
//                .withReagent(Items.AMETHYST_SHARD)
//                .withResult(FluidRegistry.GREATER_OAKSKIN_ELIXIR_FLUID, 250)
//                .save(recipeOutput);
//        //evasion
//        BrewAlchemistCauldronRecipe.builder()
//                .withInput(PotionFluid.of(1000, PotionRegistry.INSTANT_MANA_THREE, PotionFluid.BottleType.REGULAR))
//                .withReagent(Items.ENDER_PEARL)
//                .withResult(FluidRegistry.EVASION_ELIXIR_FLUID, 250)
//                .save(recipeOutput);
//        BrewAlchemistCauldronRecipe.builder()
//                .withInput(FluidRegistry.EVASION_ELIXIR_FLUID, 250)
//                .withReagent(Items.DRAGON_BREATH)
//                .withResult(FluidRegistry.GREATER_EVASION_ELIXIR_FLUID, 250)
//                .save(recipeOutput);
//        //invisibility
//        BrewAlchemistCauldronRecipe.builder()
//                .withInput(PotionFluid.of(1000, Potions.LONG_INVISIBILITY, PotionFluid.BottleType.REGULAR))
//                .withReagent(ItemRegistry.SHRIVING_STONE.get())
//                .withResult(FluidRegistry.INVISIBILITY_ELIXIR_FLUID, 250)
//                .save(recipeOutput);
//        BrewAlchemistCauldronRecipe.builder()
//                .withInput(FluidRegistry.INVISIBILITY_ELIXIR_FLUID, 250)
//                .withReagent(Items.AMETHYST_CLUSTER)
//                .withResult(FluidRegistry.GREATER_INVISIBILITY_ELIXIR_FLUID, 250)
//                .save(recipeOutput);
//        // healing
//        BrewAlchemistCauldronRecipe.builder()
//                .withInput(PotionFluid.of(1000, Potions.STRONG_HEALING, PotionFluid.BottleType.REGULAR))
//                .withReagent(Items.AMETHYST_SHARD)
//                .withResult(FluidRegistry.GREATER_HEALING_ELIXIR_FLUID, 250)
//                .save(recipeOutput);
//
//        //Soak recipes
//        BrewAlchemistCauldronRecipe.builder()
//                .withInput(FluidRegistry.EVASION_ELIXIR_FLUID, 500)
//                .withReagent(Items.OBSIDIAN)
//                .withByproduct(Items.CRYING_OBSIDIAN)
//                .saveSoak(recipeOutput);
//        BrewAlchemistCauldronRecipe.builder()
//                .withInput(FluidRegistry.BLOOD, 1000)
//                .withReagent(ItemRegistry.HOGSKIN.get())
//                .withByproduct(ItemRegistry.BLOODY_VELLUM)
//                .saveSoak(recipeOutput);
//
//        // Misc
//        BrewAlchemistCauldronRecipe.builder()
//                .withInput(PotionFluid.of(250, Potions.MUNDANE, PotionFluid.BottleType.REGULAR))
//                .withReagent(Items.ECHO_SHARD)
//                .withResult(FluidRegistry.TIMELESS_SLURRY_FLUID, 250)
//                .save(recipeOutput);
//        BrewAlchemistCauldronRecipe.builder()
//                .withInput(new FluidStack(Fluids.WATER, 250))
//                .withReagent(ItemRegistry.ICY_FANG.get())
//                .withResult(FluidRegistry.ICE_VENOM_FLUID, 250)
//                .save(recipeOutput);
//        //todo: reimplement ice spider lure mechanics
////        BrewAlchemistCauldronRecipe.builder()
////                .withInput(new FluidStack(FluidRegistry.ICE_VENOM_FLUID, 250))
////                .withReagent(Items.PORKCHOP)
////                .withResult(FluidRegistry.ICE_SPIDER_PHEROMONE_FLUID, 1000)
////                .save(recipeOutput);


    }

    private void focusRuneRecipe(Consumer<FinishedRecipe> output, Item rune, TagKey<Item> focus) {
        focusRuneRecipe(output, rune, Ingredient.of(focus), ItemRegistry.BLANK_RUNE.get());
    }

    private void focusRuneRecipe(Consumer<FinishedRecipe> output, Item result, Ingredient focus, Item center) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, result)
                .define('F', focus)
                .define('R', center)
                .pattern("FFF")
                .pattern("FRF")
                .pattern("FFF")
                .unlockedBy("has_center", has(center))
                .save(output, recipeId(result));
    }

    private void netheriteMageSmithing(Consumer<FinishedRecipe> output, TagKey<Item> base, Item result) {
        SmithingTransformRecipeBuilder.smithing(Ingredient.of(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE), Ingredient.of(base), Ingredient.of(Tags.Items.INGOTS_NETHERITE), RecipeCategory.MISC, result)
                .unlocks("has_netherite", has(Tags.Items.INGOTS_NETHERITE))
                .save(output, recipeId(result));
    }

    private void wanderingMagicianRecipe(Consumer<FinishedRecipe> output, Item leatherArmor, Item result) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, result)
                .requires(leatherArmor)
                .requires(ItemRegistry.ARCANE_ESSENCE.get())
                .unlockedBy("has_essence", has(ItemRegistry.ARCANE_ESSENCE.get()))
                .save(output, recipeId(result));
    }

    private void pyriumRepairSmithing(Consumer<FinishedRecipe> output, String name, Item base, Item result) {
        SmithingTransformRecipeBuilder.smithing(Ingredient.of(ItemRegistry.TIMELESS_SLURRY.get()), Ingredient.of(base), Ingredient.of(ModTags.INGOTS_PYRIUM), RecipeCategory.MISC, result)
                .unlocks("has_base", has(base))
                .save(output, IronsSpellbooks.id(name));
    }

    private void iceSpiderEggCooking(Consumer<FinishedRecipe> output, String name, SimpleCookingRecipeBuilder builder) {
        builder.unlockedBy("has_egg", has(ItemRegistry.PREPARED_ICE_SPIDER_EGG.get()))
                .save(output, IronsSpellbooks.id(name));
    }

    private static void cookingRecipe(Consumer<FinishedRecipe> output, ResourceLocation id, RecipeSerializer<?> type, CookingBookCategory category, Ingredient ingredient, ItemStack result, float experience, int cookingTime) {
        output.accept(new FinishedRecipe() {
            @Override
            public void serializeRecipeData(JsonObject json) {
                json.addProperty("category", category.getSerializedName());
                json.add("ingredient", ingredient.toJson());
                JsonObject resultJson = new JsonObject();
                resultJson.addProperty("item", BuiltInRegistries.ITEM.getKey(result.getItem()).toString());
                resultJson.addProperty("count", result.getCount());
                json.add("result", resultJson);
                json.addProperty("experience", experience);
                json.addProperty("cookingtime", cookingTime);
            }

            @Override
            public ResourceLocation getId() {
                return id;
            }

            @Override
            public RecipeSerializer<?> getType() {
                return type;
            }

            @Override
            public JsonObject serializeAdvancement() {
                return null;
            }

            @Override
            public ResourceLocation getAdvancementId() {
                return null;
            }
        });
    }

    private static Consumer<FinishedRecipe> withoutAdvancement(Consumer<FinishedRecipe> output) {
        return recipe -> output.accept(new FinishedRecipe() {
            @Override
            public void serializeRecipeData(JsonObject json) {
                recipe.serializeRecipeData(json);
            }

            @Override
            public ResourceLocation getId() {
                return recipe.getId();
            }

            @Override
            public RecipeSerializer<?> getType() {
                return recipe.getType();
            }

            @Override
            public JsonObject serializeAdvancement() {
                return null;
            }

            @Override
            public ResourceLocation getAdvancementId() {
                return null;
            }
        });
    }

    private static ResourceLocation recipeId(Item result) {
        return IronsSpellbooks.id(BuiltInRegistries.ITEM.getKey(result).getPath());
    }

    private void miscCraftingRecipes(Consumer<FinishedRecipe> output) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.ALCHEMIST_CAULDRON_BLOCK_ITEM.get())
                .define('I', Tags.Items.INGOTS_IRON)
                .define('E', ItemRegistry.ARCANE_ESSENCE.get())
                .define('F', ItemRegistry.CINDER_ESSENCE.get())
                .define('C', Items.CAULDRON)
                .pattern("I I")
                .pattern("ICI")
                .pattern("EFE")
                .unlockedBy("has_essence", has(ItemRegistry.ARCANE_ESSENCE.get()))
                .save(output, IronsSpellbooks.id("alchemist_cauldron"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.ACANE_ANVIL_BLOCK_ITEM.get())
                .define('A', Items.AMETHYST_BLOCK)
                .define('D', Tags.Items.GEMS_DIAMOND)
                .define('V', Items.ANVIL)
                .define('S', Items.POLISHED_DEEPSLATE)
                .pattern("AAA")
                .pattern(" D ")
                .pattern("SVS")
                .unlockedBy("has_essence", has(ItemRegistry.ARCANE_ESSENCE.get()))
                .save(output, IronsSpellbooks.id("arcane_anvil"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.ARCANE_INGOT.get())
                .define('D', ItemRegistry.ARCANE_ESSENCE.get())
                .define('W', ModTags.ARCANE_INGOT_BASE)
                .pattern("DDD")
                .pattern("DWD")
                .pattern("DDD")
                .unlockedBy("has_essence", has(ItemRegistry.ARCANE_ESSENCE.get()))
                .save(output, IronsSpellbooks.id("arcane_ingot"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.BOOK_STACK_BLOCK_ITEM.get())
                .define('B', Items.BOOK)
                .pattern("B")
                .pattern("B")
                .pattern("B")
                .unlockedBy("has_book", has(Items.BOOK))
                .save(output, IronsSpellbooks.id("book_stack"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.BRAZIER_ITEM.get())
                .define('F', Items.CAMPFIRE)
                .define('I', Tags.Items.NUGGETS_IRON)
                .pattern("IFI")
                .pattern(" I ")
                .unlockedBy("has_campfire", has(Items.CAMPFIRE))
                .save(output, IronsSpellbooks.id("brazier"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.SOUL_BRAZIER_ITEM.get())
                .define('F', Items.SOUL_CAMPFIRE)
                .define('I', Tags.Items.NUGGETS_IRON)
                .pattern("IFI")
                .pattern(" I ")
                .unlockedBy("has_campfire", has(Items.SOUL_CAMPFIRE))
                .save(output, IronsSpellbooks.id("brazier_soul"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.WISEWOOD_BOOKSHELF_BLOCK_ITEM.get(), 8)
                .define('F', Tags.Items.BOOKSHELVES)
                .define('R', ItemRegistry.ARCANE_ESSENCE.get())
                .pattern("FFF")
                .pattern("FRF")
                .pattern("FFF")
                .unlockedBy("has_essence", has(ItemRegistry.ARCANE_ESSENCE.get()))
                .save(output, IronsSpellbooks.id("wisewood_bookshelf"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ItemRegistry.THE_CHRONICLE.get())
                .requires(Items.BOOK)
                .requires(Items.GOLD_INGOT)
                .requires(ItemRegistry.ARCANE_INGOT.get())
                .unlockedBy("has_ingot", has(ItemRegistry.ARCANE_INGOT.get()))
                .save(output, IronsSpellbooks.id("chronicle"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.CINDEROUS_SOULCALLER.get())
                .define('E', Items.ECHO_SHARD)
                .define('C', ItemRegistry.CINDER_ESSENCE.get())
                .define('N', Items.NETHERITE_SCRAP)
                .pattern("CNC")
                .pattern("CEC")
                .pattern("CNC")
                .unlockedBy("has_essence", has(ItemRegistry.CINDER_ESSENCE.get()))
                .save(output, IronsSpellbooks.id("cinderous_soulcaller"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.CITADEL_FURLED_MAP.get())
                .define('P', Items.PAPER)
                .define('C', ItemRegistry.CINDER_ESSENCE.get())
                .define('F', ItemRegistry.LOST_KNOWLEDGE_FRAGMENT.get())
                .pattern("PFP")
                .pattern("CPC")
                .pattern("PFP")
                .unlockedBy("has_fragment", has(ItemRegistry.LOST_KNOWLEDGE_FRAGMENT.get()))
                .save(output, IronsSpellbooks.id("citadel_map"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.ICE_SPIDER_FURLED_MAP.get())
                .define('S', ItemRegistry.FROZEN_BONE_SHARD.get())
                .define('W', Items.COBWEB)
                .define('C', ItemRegistry.MAGIC_CLOTH.get())
                .pattern("SW ")
                .pattern("WCW")
                .pattern(" WS")
                .unlockedBy("has_bone", has(ItemRegistry.FROZEN_BONE_SHARD.get()))
                .save(output, IronsSpellbooks.id("spider_den_map"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.DEAD_KING_PHYLACTERY.get())
                .define('D', ItemRegistry.DEAD_KING_PHYLACTERY_SHARD.get())
                .define('L', Items.SOUL_LANTERN)
                .pattern("DDD")
                .pattern("DLD")
                .pattern("DDD")
                .unlockedBy("has_shard", has(ItemRegistry.DEAD_KING_PHYLACTERY_SHARD.get()))
                .save(output, IronsSpellbooks.id("dead_king_phylactery"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ItemRegistry.DIVINE_PEARL.get())
                .requires(Tags.Items.INGOTS_GOLD)
                .requires(Tags.Items.GEMS_AMETHYST)
                .unlockedBy("has_amethyst", has(Tags.Items.GEMS_AMETHYST))
                .save(output, IronsSpellbooks.id("divine_pearl"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.ELDRITCH_PAGE.get())
                .define('E', Items.ECHO_SHARD)
                .define('F', ItemRegistry.LOST_KNOWLEDGE_FRAGMENT.get())
                .pattern("FFF")
                .pattern("FEF")
                .pattern("FFF")
                .unlockedBy("has_fragment", has(ItemRegistry.LOST_KNOWLEDGE_FRAGMENT.get()))
                .save(output, IronsSpellbooks.id("eldritch_manuscript"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.FIREFLY_JAR_ITEM.get())
                .define('G', Tags.Items.GLASS)
                .define('E', ItemRegistry.ARCANE_ESSENCE.get())
                .define('L', Items.LANTERN)
                .pattern(" E ")
                .pattern("GLG")
                .pattern(" G ")
                .unlockedBy("has_essence", has(ItemRegistry.ARCANE_ESSENCE.get()))
                .save(output, IronsSpellbooks.id("firefly_jar"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.BONE_MEAL, 3)
                .requires(ItemRegistry.FROZEN_BONE_SHARD.get())
                .unlockedBy("has_bone", has(ItemRegistry.FROZEN_BONE_SHARD.get()))
                .save(output, IronsSpellbooks.id("frozen_bone_to_bonemeal"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.LEATHER, 4)
                .requires(ItemRegistry.HOGSKIN.get(), 4)
                .unlockedBy("has_hogskin", has(ItemRegistry.HOGSKIN.get()))
                .save(output, IronsSpellbooks.id("hogskin_to_leather"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ItemRegistry.ICE_STAFF.get())
                .requires(ItemRegistry.FROSTED_HELVE.get())
                .requires(ItemRegistry.ICE_CRYSTAL.get())
                .unlockedBy("has_helve", has(ItemRegistry.FROSTED_HELVE.get()))
                .save(output, IronsSpellbooks.id("ice_staff"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.FROSTED_HELVE.get())
                .define('B', ItemRegistry.FROZEN_BONE_SHARD.get())
                .define('I', ItemRegistry.ARCANE_INGOT.get())
                .pattern(" BI")
                .pattern("BIB")
                .pattern("IB ")
                .unlockedBy("has_bone", has(ItemRegistry.FROZEN_BONE_SHARD.get()))
                .save(output, IronsSpellbooks.id("frosted_helve"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.INSCRIPTION_TABLE_BLOCK_ITEM.get())
                .define('B', Items.BOOK)
                .define('T', ItemTags.WOODEN_SLABS)
                .define('L', ItemTags.WOODEN_FENCES)
                .pattern("  B")
                .pattern("TTT")
                .pattern("L L")
                .unlockedBy("has_book", has(Items.BOOK))
                .save(output, IronsSpellbooks.id("inscription_table"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.LESSER_SPELL_SLOT_UPGRADE.get())
                .define('C', ItemRegistry.MAGIC_CLOTH.get())
                .define('H', ItemRegistry.HOGSKIN.get())
                .pattern("HCH")
                .pattern("HCH")
                .pattern("HCH")
                .unlockedBy("has_cloth", has(ItemRegistry.MAGIC_CLOTH.get()))
                .save(output, IronsSpellbooks.id("lesser_spell_slot_upgrade"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.MAGIC_CLOTH.get())
                .define('D', ItemRegistry.ARCANE_ESSENCE.get())
                .define('W', ItemTags.WOOL)
                .pattern("DDD")
                .pattern("DWD")
                .pattern("DDD")
                .unlockedBy("has_essence", has(ItemRegistry.ARCANE_ESSENCE.get()))
                .save(output, IronsSpellbooks.id("magic_cloth"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.MITHRIL_INGOT.get())
                .define('S', ItemRegistry.MITHRIL_SCRAP.get())
                .pattern("SS")
                .pattern("SS")
                .unlockedBy("has_scrap", has(ItemRegistry.MITHRIL_SCRAP.get()))
                .save(output, IronsSpellbooks.id("mithril_ingot_from_scrap"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.MITHRIL_WEAVE.get())
                .define('M', ModTags.MITHRIL_INGOT)
                .define('C', Items.CHAIN)
                .pattern("MCM")
                .pattern("CMC")
                .pattern("MCM")
                .unlockedBy("has_mithril", has(ModTags.MITHRIL_INGOT))
                .save(output, IronsSpellbooks.id("mithril_weave"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.MUSIC_DISC_FLAME_STILL_BURNS.get())
                .define('F', ItemRegistry.FLAME_STILL_BURNS_FRAGMENT.get())
                .define('P', ModTags.INGOTS_PYRIUM)
                .pattern("FFF")
                .pattern("FPF")
                .pattern("FFF")
                .unlockedBy("has_fragment", has(ItemRegistry.FLAME_STILL_BURNS_FRAGMENT.get()))
                .save(output, IronsSpellbooks.id("music_disc_flame_still_burns"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, Items.POISONOUS_POTATO, 4)
                .define('O', Items.POISONOUS_POTATO)
                .define('R', Items.POTATO)
                .pattern("RRR")
                .pattern("ROR")
                .pattern("RRR")
                .unlockedBy("has_poisonous_potato", has(Items.POISONOUS_POTATO))
                .save(output, IronsSpellbooks.id("poisonous_potato"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.PORTAL_FRAME_ITEM.get(), 2)
                .define('M', ModTags.MITHRIL_INGOT)
                .define('I', ItemRegistry.ARCANE_INGOT.get())
                .define('E', Items.ENDER_PEARL)
                .pattern("MEM")
                .pattern("I I")
                .pattern("I I")
                .unlockedBy("has_ingot", has(ItemRegistry.ARCANE_INGOT.get()))
                .save(output, IronsSpellbooks.id("portal_frame"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.PREPARED_ICE_SPIDER_EGG.get())
                .define('H', Items.HONEY_BOTTLE)
                .define('E', ItemRegistry.ICE_SPIDER_EGG_BLOCK_ITEM.get())
                .define('S', Items.SWEET_BERRIES)
                .define('B', Items.BOWL)
                .pattern(" H ")
                .pattern("SES")
                .pattern(" B ")
                .unlockedBy("has_egg", has(ItemRegistry.ICE_SPIDER_EGG_BLOCK_ITEM.get()))
                .save(output, IronsSpellbooks.id("prepared_ice_spider_egg"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.SCROLL_FORGE_BLOCK.get())
                .define('D', Items.POLISHED_DEEPSLATE)
                .define('O', Items.CRYING_OBSIDIAN)
                .pattern("DDD")
                .pattern(" O ")
                .pattern("OOO")
                .unlockedBy("has_obsidian", has(Items.CRYING_OBSIDIAN))
                .save(output, IronsSpellbooks.id("scroll_forge"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ItemRegistry.SHRIVING_STONE.get())
                .requires(Tags.Items.RAW_MATERIALS_IRON)
                .requires(Tags.Items.GEMS_AMETHYST)
                .unlockedBy("has_amethyst", has(Tags.Items.GEMS_AMETHYST))
                .save(output, IronsSpellbooks.id("shriving_stone"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.TYROS_STATUE_BLOCK_ITEM.get())
                .define('P', ModTags.INGOTS_PYRIUM)
                .define('M', Items.SMOOTH_STONE_SLAB)
                .define('S', Items.STONE)
                .pattern("SSS")
                .pattern(" S ")
                .pattern("MPM")
                .unlockedBy("has_pyrium", has(ModTags.INGOTS_PYRIUM))
                .save(output, IronsSpellbooks.id("tyros_statue"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ItemRegistry.BLANK_RUNE.get())
                .requires(ModTags.INSCRIBED_RUNES)
                .requires(ItemRegistry.SHRIVING_STONE.get())
                .unlockedBy("has_stone", has(ItemRegistry.SHRIVING_STONE.get()))
                .save(output, IronsSpellbooks.id("uninscribe_rune"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.UPGRADE_ORB.get())
                .define('I', ItemRegistry.ARCANE_INGOT.get())
                .define('C', ItemRegistry.CINDER_ESSENCE.get())
                .define('S', ModTags.MITHRIL_INGOT)
                .pattern("ICI")
                .pattern("CSC")
                .pattern("ICI")
                .unlockedBy("has_ingot", has(ItemRegistry.ARCANE_INGOT.get()))
                .save(output, IronsSpellbooks.id("upgrade_orb"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.WAYWARD_COMPASS.get())
                .define('D', ItemRegistry.ARCANE_ESSENCE.get())
                .define('I', Tags.Items.INGOTS_IRON)
                .define('L', Items.SOUL_LANTERN)
                .pattern("DID")
                .pattern("ILI")
                .pattern("DID")
                .unlockedBy("has_essence", has(ItemRegistry.ARCANE_ESSENCE.get()))
                .save(output, IronsSpellbooks.id("wayward_compass"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.WEAPON_PARTS.get())
                .define('M', ModTags.MITHRIL_INGOT)
                .define('I', ItemRegistry.ARCANE_INGOT.get())
                .pattern(" IM")
                .pattern(" MI")
                .pattern("M  ")
                .unlockedBy("has_ingot", has(ItemRegistry.ARCANE_INGOT.get()))
                .save(output, IronsSpellbooks.id("weapon_parts"));
    }

    private void jewelryAndWeaponRecipes(Consumer<FinishedRecipe> output) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.AMETHYST_RAPIER.get())
                .define('A', Items.AMETHYST_SHARD)
                .define('C', Items.CHAIN)
                .define('W', ItemRegistry.WEAPON_PARTS.get())
                .pattern("  A")
                .pattern("CA ")
                .pattern("WC ")
                .unlockedBy("has_parts", has(ItemRegistry.WEAPON_PARTS.get()))
                .save(output, IronsSpellbooks.id("amethyst_rapier"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.AMETHYST_RESONANCE_NECKLACE.get())
                .define('L', Items.LEATHER)
                .define('A', Tags.Items.GEMS_AMETHYST)
                .pattern(" L ")
                .pattern("L L")
                .pattern("AL ")
                .unlockedBy("has_amethyst", has(Tags.Items.GEMS_AMETHYST))
                .save(output, IronsSpellbooks.id("amethyst_resonance_charm"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.ARTIFICER_STAFF.get())
                .define('C', Items.CRIMSON_PLANKS)
                .define('G', Tags.Items.INGOTS_GOLD)
                .define('A', Tags.Items.GEMS_AMETHYST)
                .pattern(" AC")
                .pattern(" CG")
                .pattern("CG ")
                .unlockedBy("has_amethyst", has(Tags.Items.GEMS_AMETHYST))
                .save(output, IronsSpellbooks.id("artificer_cane"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.ICE_GREATSWORD.get())
                .define('M', ModTags.MITHRIL_INGOT)
                .define('V', ItemRegistry.ICE_VENOM_VIAL.get())
                .define('W', ItemRegistry.WEAPON_PARTS.get())
                .define('I', Items.ICE)
                .pattern("  M")
                .pattern("VI ")
                .pattern("WV ")
                .unlockedBy("has_parts", has(ItemRegistry.WEAPON_PARTS.get()))
                .save(output, IronsSpellbooks.id("boreal_blade"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.GRAYBEARD_STAFF.get())
                .define('S', Items.WOODEN_SHOVEL)
                .define('I', Tags.Items.INGOTS_IRON)
                .define('E', ItemRegistry.ARCANE_ESSENCE.get())
                .pattern("  E")
                .pattern(" S ")
                .pattern("I  ")
                .unlockedBy("has_essence", has(ItemRegistry.ARCANE_ESSENCE.get()))
                .save(output, IronsSpellbooks.id("graybeard_staff"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.GREATER_CONJURERS_TALISMAN.get())
                .define('V', ItemRegistry.BLOODY_VELLUM.get())
                .define('A', ItemRegistry.MANA_RUNE.get())
                .define('T', ItemRegistry.CONJURERS_TALISMAN.get())
                .pattern(" V ")
                .pattern("VTV")
                .pattern("AV ")
                .unlockedBy("has_talisman", has(ItemRegistry.CONJURERS_TALISMAN.get()))
                .save(output, IronsSpellbooks.id("greater_conjurers_talisman"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.MANA_RING.get())
                .define('A', ItemRegistry.ARCANE_INGOT.get())
                .define('D', Tags.Items.GEMS_DIAMOND)
                .pattern("DA ")
                .pattern("A A")
                .pattern(" A ")
                .unlockedBy("has_ingot", has(ItemRegistry.ARCANE_INGOT.get()))
                .save(output, IronsSpellbooks.id("mana_ring"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.PYRIUM_STAFF.get())
                .define('C', ItemRegistry.MAGIC_CLOTH.get())
                .define('N', Tags.Items.INGOTS_NETHERITE)
                .define('P', ModTags.INGOTS_PYRIUM)
                .pattern(" P ")
                .pattern(" CP")
                .pattern("N  ")
                .unlockedBy("has_pyrium", has(ModTags.INGOTS_PYRIUM))
                .save(output, IronsSpellbooks.id("pyrium_staff"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.SPELLBREAKER.get())
                .define('M', ModTags.MITHRIL_INGOT)
                .define('D', Tags.Items.GEMS_DIAMOND)
                .define('W', ItemRegistry.WEAPON_PARTS.get())
                .pattern("  M")
                .pattern("DM ")
                .pattern("WD ")
                .unlockedBy("has_parts", has(ItemRegistry.WEAPON_PARTS.get()))
                .save(output, IronsSpellbooks.id("spellbreaker"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.TWILIGHT_GALE.get())
                .define('M', ModTags.MITHRIL_INGOT)
                .define('L', ItemRegistry.LIGHTNING_BOTTLE.get())
                .define('W', ItemRegistry.WEAPON_PARTS.get())
                .define('Q', ModTags.TWILIGHT_GALE_CRYSTAL)
                .pattern(" QM")
                .pattern(" WQ")
                .pattern("L  ")
                .unlockedBy("has_parts", has(ItemRegistry.WEAPON_PARTS.get()))
                .save(output, IronsSpellbooks.id("twilight_gale"));
    }

    private void spellBookRecipes(Consumer<FinishedRecipe> output) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.COPPER_SPELL_BOOK.get())
                .define('C', Tags.Items.INGOTS_COPPER)
                .define('S', Items.STRING)
                .define('P', Items.PAPER)
                .pattern("CPP")
                .pattern("SPP")
                .pattern("CPP")
                .unlockedBy("has_copper", has(Tags.Items.INGOTS_COPPER))
                .save(output, IronsSpellbooks.id("copper_spell_book"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.CURSED_DOLL_SPELLBOOK.get())
                .define('R', ItemRegistry.RUINED_BOOK.get())
                .define('B', ItemRegistry.BLOODY_VELLUM.get())
                .define('I', ItemRegistry.ARCANE_INGOT.get())
                .pattern("IB ")
                .pattern("BRB")
                .pattern(" BI")
                .unlockedBy("has_book", has(ItemRegistry.RUINED_BOOK.get()))
                .save(output, IronsSpellbooks.id("cursed_doll_spell_book"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.DIAMOND_SPELL_BOOK.get())
                .define('D', Tags.Items.GEMS_DIAMOND)
                .define('E', Items.ENCHANTED_BOOK)
                .define('T', ItemRegistry.MAGIC_CLOTH.get())
                .define('H', ItemRegistry.HOGSKIN.get())
                .pattern("DHH")
                .pattern("TET")
                .pattern("DHH")
                .unlockedBy("has_cloth", has(ItemRegistry.MAGIC_CLOTH.get()))
                .save(output, IronsSpellbooks.id("diamond_spell_book"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.DRAGONSKIN_SPELL_BOOK.get())
                .define('O', Items.OBSIDIAN)
                .define('R', ItemRegistry.RUINED_BOOK.get())
                .define('D', ItemRegistry.DRAGONSKIN.get())
                .pattern("DOD")
                .pattern("DRD")
                .pattern("DOD")
                .unlockedBy("has_book", has(ItemRegistry.RUINED_BOOK.get()))
                .save(output, IronsSpellbooks.id("dragonskin_spell_book"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.DRUIDIC_SPELL_BOOK.get())
                .define('R', ItemRegistry.ROTTEN_SPELL_BOOK.get())
                .define('A', Items.AMETHYST_CLUSTER)
                .define('H', Items.HONEY_BOTTLE)
                .define('S', Items.SPORE_BLOSSOM)
                .define('G', Items.GLOW_INK_SAC)
                .define('C', ItemRegistry.MAGIC_CLOTH.get())
                .pattern(" SC")
                .pattern("HRA")
                .pattern("CG ")
                .unlockedBy("has_book", has(ItemRegistry.ROTTEN_SPELL_BOOK.get()))
                .save(output, IronsSpellbooks.id("druidic_spell_book"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.GOLD_SPELL_BOOK.get())
                .define('G', Tags.Items.INGOTS_GOLD)
                .define('M', ItemRegistry.ARCANE_ESSENCE.get())
                .define('H', ItemRegistry.HOGSKIN.get())
                .pattern("GMM")
                .pattern("GHH")
                .pattern("GMM")
                .unlockedBy("has_hogskin", has(ItemRegistry.HOGSKIN.get()))
                .save(output, IronsSpellbooks.id("gold_spell_book"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.ICE_SPELL_BOOK.get())
                .define('M', ItemRegistry.MITHRIL_SCRAP.get())
                .define('R', ItemRegistry.RUINED_BOOK.get())
                .define('C', ItemRegistry.MAGIC_CLOTH.get())
                .define('V', ItemRegistry.ICE_VENOM_VIAL.get())
                .pattern("VVV")
                .pattern("MRM")
                .pattern("CCC")
                .unlockedBy("has_book", has(ItemRegistry.RUINED_BOOK.get()))
                .save(output, IronsSpellbooks.id("ice_spell_book"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.IRON_SPELL_BOOK.get())
                .define('C', Items.CHAIN)
                .define('L', Items.LEATHER)
                .define('P', Items.PAPER)
                .pattern("CLL")
                .pattern("CPP")
                .pattern("CLL")
                .unlockedBy("has_chain", has(Items.CHAIN))
                .save(output, IronsSpellbooks.id("iron_spell_book"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.NETHERITE_SPELL_BOOK.get())
                .define('N', Tags.Items.INGOTS_NETHERITE)
                .define('R', ItemRegistry.RUINED_BOOK.get())
                .define('T', ItemRegistry.MAGIC_CLOTH.get())
                .define('B', ItemRegistry.BLOOD_VIAL.get())
                .define('L', ItemRegistry.LIGHTNING_BOTTLE.get())
                .pattern("TNT")
                .pattern("BRB")
                .pattern("TLT")
                .unlockedBy("has_book", has(ItemRegistry.RUINED_BOOK.get()))
                .save(output, IronsSpellbooks.id("netherite_spell_book"));
    }

    private void armorRecipes(Consumer<FinishedRecipe> output) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.WIZARD_BOOTS.get())
                .define('C', ItemRegistry.MAGIC_CLOTH.get())
                .pattern("C C")
                .pattern("C C")
                .unlockedBy("has_cloth", has(ItemRegistry.MAGIC_CLOTH.get()))
                .save(output, IronsSpellbooks.id("wizard_boots"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.WIZARD_CHESTPLATE.get())
                .define('C', ItemRegistry.MAGIC_CLOTH.get())
                .pattern("C C")
                .pattern("CCC")
                .pattern("CCC")
                .unlockedBy("has_cloth", has(ItemRegistry.MAGIC_CLOTH.get()))
                .save(output, IronsSpellbooks.id("wizard_chestplate"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.WIZARD_HAT.get())
                .define('C', ItemRegistry.MAGIC_CLOTH.get())
                .pattern("  C")
                .pattern(" C ")
                .pattern("CCC")
                .unlockedBy("has_cloth", has(ItemRegistry.MAGIC_CLOTH.get()))
                .save(output, IronsSpellbooks.id("wizard_helmet_hat"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.WIZARD_HELMET.get())
                .define('C', ItemRegistry.MAGIC_CLOTH.get())
                .pattern("CCC")
                .pattern("C C")
                .unlockedBy("has_cloth", has(ItemRegistry.MAGIC_CLOTH.get()))
                .save(output, IronsSpellbooks.id("wizard_helmet_hood"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.WIZARD_LEGGINGS.get())
                .define('C', ItemRegistry.MAGIC_CLOTH.get())
                .pattern("CCC")
                .pattern("C C")
                .pattern("C C")
                .unlockedBy("has_cloth", has(ItemRegistry.MAGIC_CLOTH.get()))
                .save(output, IronsSpellbooks.id("wizard_leggings"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.PUMPKIN_BOOTS.get())
                .define('C', ItemRegistry.MAGIC_CLOTH.get())
                .define('H', Items.HAY_BLOCK)
                .pattern("H H")
                .pattern("C C")
                .unlockedBy("has_cloth", has(ItemRegistry.MAGIC_CLOTH.get()))
                .save(output, IronsSpellbooks.id("pumpkin_boots"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.PUMPKIN_CHESTPLATE.get())
                .define('C', ItemRegistry.MAGIC_CLOTH.get())
                .define('H', Items.HAY_BLOCK)
                .define('L', Items.LEATHER)
                .pattern("H H")
                .pattern("CLC")
                .pattern("CLC")
                .unlockedBy("has_cloth", has(ItemRegistry.MAGIC_CLOTH.get()))
                .save(output, IronsSpellbooks.id("pumpkin_chestplate"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.PUMPKIN_HELMET.get())
                .define('C', ItemRegistry.MAGIC_CLOTH.get())
                .define('H', Items.LEATHER_HELMET)
                .define('P', Items.CARVED_PUMPKIN)
                .pattern(" C ")
                .pattern("CHC")
                .pattern(" P ")
                .unlockedBy("has_cloth", has(ItemRegistry.MAGIC_CLOTH.get()))
                .save(output, IronsSpellbooks.id("pumpkin_helmet"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.PUMPKIN_LEGGINGS.get())
                .define('C', ItemRegistry.MAGIC_CLOTH.get())
                .define('H', Items.HAY_BLOCK)
                .define('L', Items.LEATHER)
                .pattern("HLH")
                .pattern("C C")
                .pattern("L L")
                .unlockedBy("has_cloth", has(ItemRegistry.MAGIC_CLOTH.get()))
                .save(output, IronsSpellbooks.id("pumpkin_leggings"));

        wanderingMagicianRecipe(output, Items.LEATHER_BOOTS, ItemRegistry.WANDERING_MAGICIAN_BOOTS.get());
        wanderingMagicianRecipe(output, Items.LEATHER_CHESTPLATE, ItemRegistry.WANDERING_MAGICIAN_CHESTPLATE.get());
        wanderingMagicianRecipe(output, Items.LEATHER_HELMET, ItemRegistry.WANDERING_MAGICIAN_HELMET.get());
        wanderingMagicianRecipe(output, Items.LEATHER_LEGGINGS, ItemRegistry.WANDERING_MAGICIAN_LEGGINGS.get());

        netheriteMageSmithing(output, ModTags.BASE_WIZARD_BOOTS, ItemRegistry.NETHERITE_MAGE_BOOTS.get());
        netheriteMageSmithing(output, ModTags.BASE_WIZARD_CHESTPLATE, ItemRegistry.NETHERITE_MAGE_CHESTPLATE.get());
        netheriteMageSmithing(output, ModTags.BASE_WIZARD_HELMET, ItemRegistry.NETHERITE_MAGE_HELMET.get());
        netheriteMageSmithing(output, ModTags.BASE_WIZARD_LEGGINGS, ItemRegistry.NETHERITE_MAGE_LEGGINGS.get());

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.INFERNAL_SORCERER_CHESTPLATE.get())
                .define('A', ItemRegistry.PYROMANCER_CHESTPLATE.get())
                .define('D', ItemRegistry.DIVINE_SOULSHARD.get())
                .define('W', ItemRegistry.MITHRIL_WEAVE.get())
                .define('P', ModTags.INGOTS_PYRIUM)
                .pattern("P P")
                .pattern("WAW")
                .pattern(" D ")
                .unlockedBy("has_chestplate", has(ItemRegistry.PYROMANCER_CHESTPLATE.get()))
                .save(output, IronsSpellbooks.id("infernal_sorcerer_chestplate"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.PALADIN_CHESTPLATE.get())
                .define('A', ItemRegistry.PRIEST_CHESTPLATE.get())
                .define('D', ItemRegistry.DIVINE_SOULSHARD.get())
                .define('W', ItemRegistry.MITHRIL_WEAVE.get())
                .define('G', Tags.Items.INGOTS_GOLD)
                .pattern("GDG")
                .pattern("WAW")
                .pattern("GWG")
                .unlockedBy("has_chestplate", has(ItemRegistry.PRIEST_CHESTPLATE.get()))
                .save(output, IronsSpellbooks.id("paladin_chestplate"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.BOOTS_OF_SPEED.get())
                .define('A', ItemRegistry.ARCHEVOKER_BOOTS.get())
                .define('W', ItemRegistry.MITHRIL_WEAVE.get())
                .define('F', Items.FEATHER)
                .define('D', ItemRegistry.DIVINE_SOULSHARD.get())
                .pattern(" W ")
                .pattern("FAF")
                .pattern(" D ")
                .unlockedBy("has_boots", has(ItemRegistry.ARCHEVOKER_BOOTS.get()))
                .save(output, IronsSpellbooks.id("speed_boots"));
    }

    private void cookingAndStonecuttingRecipes(Consumer<FinishedRecipe> output) {
        var egg = Ingredient.of(ItemRegistry.PREPARED_ICE_SPIDER_EGG.get());
        var cookedEgg = ItemRegistry.COOKED_ICE_SPIDER_EGG_BLOCK_ITEM.get();
        iceSpiderEggCooking(output, "cooked_ice_spider_egg_from_campfire_cooking", SimpleCookingRecipeBuilder.campfireCooking(egg, RecipeCategory.FOOD, cookedEgg, 0.35f, 600));
        // The cooking builder files a block item under the blocks category, so build the recipe directly.
        cookingRecipe(output, IronsSpellbooks.id("cooked_ice_spider_egg_from_smelting"),
                RecipeSerializer.SMELTING_RECIPE, CookingBookCategory.FOOD, egg, new ItemStack(cookedEgg), 0.35f, 200
        );
        iceSpiderEggCooking(output, "cooked_ice_spider_egg_from_smoking", SimpleCookingRecipeBuilder.smoking(egg, RecipeCategory.FOOD, cookedEgg, 0.35f, 100));

        SimpleCookingRecipeBuilder.blasting(Ingredient.of(ItemRegistry.RAW_MITHRIL.get()), RecipeCategory.MISC, ItemRegistry.MITHRIL_SCRAP.get(), 40f, 200)
                .unlockedBy("has_raw_mithril", has(ItemRegistry.RAW_MITHRIL.get()))
                .save(output, IronsSpellbooks.id("mithril_scrap_from_ore"));
        cookingRecipe(output, IronsSpellbooks.id("mithril_scrap_from_ingot"),
                RecipeSerializer.BLASTING_RECIPE, CookingBookCategory.MISC, Ingredient.of(ItemRegistry.MITHRIL_INGOT.get()), new ItemStack(ItemRegistry.MITHRIL_SCRAP.get(), 4), 0f, 100
        );
        cookingRecipe(output, IronsSpellbooks.id("ancient_debris_from_pyrium"),
                RecipeSerializer.BLASTING_RECIPE, CookingBookCategory.MISC, Ingredient.of(ItemRegistry.PYRIUM_INGOT.get()), new ItemStack(Items.ANCIENT_DEBRIS, 5), 0f, 200
        );

        SingleItemRecipeBuilder.stonecutting(Ingredient.of(Items.NETHER_BRICKS), RecipeCategory.MISC, ItemRegistry.NETHER_BRICK_PILLAR_BLOCK_ITEM.get())
                .unlockedBy("has_bricks", has(Items.NETHER_BRICKS))
                .save(output, IronsSpellbooks.id("nether_brick_pillar"));
        SingleItemRecipeBuilder.stonecutting(Ingredient.of(Items.STONE_BRICKS), RecipeCategory.MISC, ItemRegistry.PEDESTAL_BLOCK_ITEM.get())
                .unlockedBy("has_bricks", has(Items.STONE_BRICKS))
                .save(output, IronsSpellbooks.id("pedestal"));

        pyriumRepairSmithing(output, "decrepit_scythe_repair", ItemRegistry.DECREPIT_SCYTHE.get(), ItemRegistry.HELLRAZOR.get());
        pyriumRepairSmithing(output, "legionnaire_flamberge_repair", ItemRegistry.KEEPER_FLAMBERGE.get(), ItemRegistry.LEGIONNAIRE_FLAMBERGE.get());
    }

    /**
     * creates smithing recipe for school rune + wizard armor = school armor, for boots, leggings, chestplate, helmet
     */
    public static void schoolArmorSmithing(Consumer<FinishedRecipe> output, SchoolType school, String armorName) {
        var base = new TagKey<?>[]{ModTags.BASE_WIZARD_BOOTS, ModTags.BASE_WIZARD_LEGGINGS, ModTags.BASE_WIZARD_CHESTPLATE, ModTags.BASE_WIZARD_HELMET};
        var slots = new ArmorItem.Type[]{ArmorItem.Type.BOOTS, ArmorItem.Type.LEGGINGS, ArmorItem.Type.CHESTPLATE, ArmorItem.Type.HELMET};
//        var armors = new Item[]{ItemRegistry.WIZARD_BOOTS.get(), ItemRegistry.WIZARD_LEGGINGS.get(), ItemRegistry.WIZARD_CHESTPLATE.get(), ItemRegistry.WIZARD_HELMET.get()};
//        var slots = new ArmorItem.Type[]{ArmorItem.Type.BOOTS, ArmorItem.Type.LEGGINGS, ArmorItem.Type.CHESTPLATE, ArmorItem.Type.HELMET};
        ResourceLocation schoolId = SchoolRegistry.REGISTRY.get().getKey(school);
        for (int i = 0; i < 4; i++) {
            var tag = (TagKey<Item>) base[i];
            Ingredient baseArmor = Ingredient.of(tag);
//            if (baseArmor.hasNoItems()) continue;
//            Item armorItem = baseArmor.getItems()[0].getItem();
            ResourceLocation itemId = ResourceLocation.fromNamespaceAndPath(schoolId.getNamespace(), String.format("%s_%s", armorName, slots[i].getName()));
            Item rune = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(schoolId.getNamespace(), String.format("%s_rune", schoolId.getPath())));
            Item result = BuiltInRegistries.ITEM.get(itemId);
            Item essence = ItemRegistry.ARCANE_ESSENCE.get();
            SmithingTransformRecipeBuilder.smithing(Ingredient.of(rune), baseArmor, Ingredient.of(essence), RecipeCategory.MISC, result)
                    .unlocks("unlocked", has(tag))
                    .save(withoutAdvancement(output), itemId.withSuffix("_smithing"));
            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, result)
                    .requires(baseArmor)
                    .requires(rune)
                    .requires(essence)
                    .unlockedBy("unlocked", has(tag))
                    .save(output, itemId.withSuffix("_crafting"));
        }
    }

    /**
     * creates smithing recipe for school rune + wizard armor = school armor, for boots, leggings, chestplate, helmet
     */
    public static void upgradeOrbRecipe(Consumer<FinishedRecipe> output, Item rune, Item result) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, result)
                .define('R', rune)
                .define('O', ItemRegistry.UPGRADE_ORB.get())
                .pattern("RRR")
                .pattern("ROR")
                .pattern("RRR")
                .unlockedBy("orb", has(ItemRegistry.UPGRADE_ORB.get()))
                .save(output);
    }

//    /**
//     * creates recipe for filling the cauldron via this item, and emptying the cauldron to this item, via a glass bottle
//     */
//    public static void cauldronBottledInteraction(RecipeOutput output, Holder<Item> item, Holder<Fluid> fluid) {
//        cauldronTwoWayInteraction(output, item, Holder.direct(Items.GLASS_BOTTLE), fluid, 250);
//    }
//
//    /**
//     * creates recipe for filling the cauldron via this item, and emptying the cauldron to this item
//     */
//    public static void cauldronTwoWayInteraction(RecipeOutput output, Holder<Item> item, Holder<Item> vessel, Holder<Fluid> fluid, int amount) {
//        new FillAlchemistCauldronRecipe.Builder()
//                .withFluid(fluid, amount)
//                .withInput(item.value())
//                .withReturnItem(vessel.value())
//                .save(output);
//        new EmptyAlchemistCauldronRecipe.Builder()
//                .withInput(vessel.value())
//                .withReturnItem(item.value())
//                .withFluid(fluid, amount)
//                .save(output);
//    }

    protected void simpleRingSalvageRecipe(Consumer<FinishedRecipe> output, Item result, Ingredient modifier) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, result)
                .define('M', modifier)
                .define('X', ItemRegistry.MITHRIL_SCRAP.get())
                .pattern("M ")
                .pattern(" X")
                .unlockedBy("mithril_scrap", has(ItemRegistry.MITHRIL_SCRAP.get()))
                .save(output);
    }

    protected void simpleNecklaceSalvageRecipe(Consumer<FinishedRecipe> output, Item result, Ingredient modifier, Ingredient strap) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, result)
                .define('M', modifier)
                .define('X', ItemRegistry.MITHRIL_SCRAP.get())
                .define('S', strap)
                .pattern(" S ")
                .pattern("SXS")
                .pattern(" M ")
                .unlockedBy("mithril_scrap", has(ItemRegistry.MITHRIL_SCRAP.get()))
                .save(output);
    }

    protected void quadRingSalvageRecipe(Consumer<FinishedRecipe> output, Item result, Ingredient modifier) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, result)
                .define('M', modifier)
                .define('X', ItemRegistry.MITHRIL_SCRAP.get())
                .pattern(" M ")
                .pattern("MXM")
                .pattern(" M ")
                .unlockedBy("mithril_scrap", has(ItemRegistry.MITHRIL_SCRAP.get()))
                .save(output);
    }

}
