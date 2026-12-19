package io.redspace.ironsspellbooks.command;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.item.equipment.ArmorType;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.api.item.weapons.ExtendedSwordItem;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.item.CastingItem;
import io.redspace.ironsspellbooks.item.FurledMapItem;
import io.redspace.ironsspellbooks.item.InkItem;
import io.redspace.ironsspellbooks.item.SpellBook;
import io.redspace.ironsspellbooks.item.UniqueItem;
import io.redspace.ironsspellbooks.item.UpgradeOrbItem;
import io.redspace.ironsspellbooks.item.consumables.DrinkableItem;
import io.redspace.ironsspellbooks.item.curios.CurioBaseItem;
import io.redspace.ironsspellbooks.player.ClientInputEvents;
import io.redspace.ironsspellbooks.recipe_types.NoAdditionSmithingTransformRecipe;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import io.redspace.ironsspellbooks.util.ModTags;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class GenerateSiteData {

    private static final SimpleCommandExceptionType ERROR_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.irons_spellbooks.generate_recipe_data.failed"));

    private static final String RECIPE_DATA_TEMPLATE = """
            - id: "%s"
              name: "%s"
              path: "%s"
              group: "%s"
              sortOverride: "%s"
              craftingType: "%s"
              item0Id: "%s"
              item0: "%s"
              item0Path: "%s"
              item1Id: "%s"
              item1: "%s"
              item1Path: "%s"
              item2Id: "%s"
              item2: "%s"
              item2Path: "%s"
              item3Id: "%s"
              item3: "%s"
              item3Path: "%s"
              item4Id: "%s"
              item4: "%s"
              item4Path: "%s"
              item5Id: "%s"
              item5: "%s"
              item5Path: "%s"
              item6Id: "%s"
              item6: "%s"
              item6Path: "%s"
              item7Id: "%s"
              item7: "%s"
              item7Path: "%s"
              item8Id: "%s"
              item8: "%s"
              item8Path: "%s"
              tooltip: "%s"
              description: ""
            
            """;

    private static final String SPELL_DATA_TEMPLATE = """
            - name: "%s"
              school: "%s"
              icon: "%s"
              level: "%d to %d"
              mana: "%d to %d"
              cooldown: "%ds"
              cast_type: "%s"
              rarity: "%s to %s"
              description: "%s"
              u1: "%s"
              u2: "%s"
              u3: "%s"
              u4: "%s"
            
            """;
    private static final HashSet<String> DUNGEON_ITEMS = new HashSet<>(List.of("cinderous_soulcaller", "wayward_compass", "dead_king_phylactery", "dead_king_phylactery_shard", "decrepit_key", "bone_key"));

    public static void register(CommandDispatcher<CommandSourceStack> pDispatcher) {
        pDispatcher.register(Commands.literal("generateSiteData").requires((p_138819_) -> {
            return p_138819_.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
        }).executes((commandContext) -> {
            return generateSiteData(commandContext.getSource());
        }));
    }

    private static int generateSiteData(CommandSourceStack source) {
        generateRecipeData(source);
        generateSpellData();

        return 1;
    }

    static ServerLevel level;

    private static void generateRecipeData(CommandSourceStack source) {
        if (false) {
            var temp = new SpellBalanceDebugger();
            temp.run();
        }
        boolean showAdvancedTooltip = Minecraft.getInstance().options.advancedItemTooltips;
        try {
            var itemBuilder = new StringBuilder();
            var armorBuilder = new StringBuilder();
            var spellbookBuilder = new StringBuilder();
            var curioBuilder = new StringBuilder();
            var blockBuilder = new StringBuilder();
            Set<Item> itemsTracked = new HashSet<>();
            level = source.getLevel();

            // Reveal additional shift information from tooltips
            ClientInputEvents.setShowExpandedTooltip(true);
            // Hide advanced/debug info from tooltips
            Minecraft.getInstance().options.advancedItemTooltips = false;

            handleAffinityRingEntry(curioBuilder, itemsTracked, source);
            getVisibleItems()
                    .stream()
                    .sorted(Comparator.comparing(Item::getDescriptionId))
                    .forEach(item -> {
                        if (item instanceof FurledMapItem) {
                            return;
                        }
                        var itemResource = BuiltInRegistries.ITEM.getKey(item);
                        var tooltip = getTooltip(source.getPlayer(), new ItemStack(item));

                        if (itemResource.getNamespace().equals("irons_spellbooks") && !itemsTracked.contains(item)) {
                            var recipe = getRecipeFor(source, item);
                            var name = item.getName(item.getDefaultInstance()).getString();
                            if (item.getDescriptionId().contains("patchouli") || item.getDescriptionId().contains("spawn_egg") || item.getDescriptionId().equals("item.irons_spellbooks.scroll")) {
                                return;
                            } else if (item.getDefaultInstance().has(DataComponents.EQUIPPABLE)) {
                                Class<?> armortype = item.getClass();
                                boolean hasGroup = ItemRegistry.getIronsItems().stream().filter(holder -> armortype.isAssignableFrom(holder.value().getClass())).toList().size() > 1;
                                int sort = 0;
                                String group = "All Armor";
                                if (hasGroup) {
                                    var words = name.split(" ");
                                    group = Arrays.stream(words).limit(words.length - 1).collect(Collectors.joining(" ")) + " Armor";
                                    sort = 3 - item.getDefaultInstance().get(DataComponents.EQUIPPABLE).slot().getIndex();
                                }
                                if (recipe != null) {
                                    appendRecipeSorted(armorBuilder, recipe, getRecipeData(recipe), group, tooltip, sort);
                                } else {
                                    appendSimpleGroupedSorted(armorBuilder, name, itemResource, group, tooltip, sort);
                                }
                            } else if (item instanceof SpellBook || item instanceof ExtendedSwordItem || item instanceof CastingItem || item instanceof ProjectileWeaponItem || item instanceof UniqueItem) {
                                var group = item instanceof SpellBook ? "Spellbooks" : (item instanceof CastingItem ? "Staves" : "Weapons");
                                if (recipe != null) {
                                    appendRecipe(spellbookBuilder, recipe, getRecipeData(recipe), group, tooltip);
                                } else {
                                    appendSimpleGrouped(spellbookBuilder, name, itemResource, group, tooltip);
                                }
                            } else if (item instanceof CurioBaseItem) {
                                if (recipe != null) {
                                    appendRecipe(curioBuilder, recipe, getRecipeData(recipe), "", tooltip);
                                } else {
                                    appendSimple(curioBuilder, name, itemResource, tooltip);
                                }
                            } else if (item instanceof BlockItem) {
                                if (recipe != null) {
                                    appendRecipe(blockBuilder, recipe, getRecipeData(recipe), "", tooltip);
                                } else {
                                    appendSimple(blockBuilder, name, itemResource, tooltip);
                                }
                            } else {
                                if (recipe != null) {
                                    appendRecipe(itemBuilder, recipe, getRecipeData(recipe), handleGenericItemGrouping(item), tooltip);
                                } else {
                                    appendSimpleGrouped(itemBuilder, name, itemResource, handleGenericItemGrouping(item), tooltip);
                                }
                            }
                            itemsTracked.add(item);

                        }
                    });
            ClientInputEvents.setShowExpandedTooltip(false);

            var file = new BufferedWriter(new FileWriter("item_data.yml"));
            file.write(postProcess(itemBuilder));
            file.close();

            file = new BufferedWriter(new FileWriter("armor_data.yml"));
            file.write(postProcess(armorBuilder));
            file.close();

            file = new BufferedWriter(new FileWriter("curio_data.yml"));
            file.write(postProcess(curioBuilder));
            file.close();

            file = new BufferedWriter(new FileWriter("spellbook_data.yml"));
            file.write(postProcess(spellbookBuilder));
            file.close();

            file = new BufferedWriter(new FileWriter("block_data.yml"));
            file.write(postProcess(blockBuilder));
            file.close();
        } catch (Exception e) {
            IronsSpellbooks.LOGGER.debug(e.getMessage());
        } finally {
            Minecraft.getInstance().options.advancedItemTooltips = showAdvancedTooltip;
        }
    }

    private static void handleAffinityRingEntry(StringBuilder curioBuilder, Set<Item> itemsTracked, CommandSourceStack source) {
        var item = ItemRegistry.AFFINITY_RING.get();
        itemsTracked.add(item);
        var itemResource = BuiltInRegistries.ITEM.getKey(item);
        var name = item.getName(ItemStack.EMPTY).getString();
        appendSimple(curioBuilder, name, itemResource,
                "Affinity Rings are randomly generated as loot, and will boost the level of a select spell by one. This effect can stack. Spell can be set in the Arcane Anvil using a scroll."
        );

    }

    private static String handleGenericItemGrouping(Item item) {
        if (DUNGEON_ITEMS.contains(item.builtInRegistryHolder().getKey().location().getPath())) {
            // arbitrary group to try to whittle down the full list
            return "Dungeon Items";
        } else if (item instanceof InkItem) {
            return "Ink";
        } else if (item.components().has(DataComponents.JUKEBOX_PLAYABLE)) {
            return "Music Discs";
        } else if (item.getDescriptionId().contains("rune")) {
            return "Runes";
        } else if (item instanceof UpgradeOrbItem || item == ItemRegistry.UPGRADE_ORB.get()) {
            return "Upgrade Orbs";
        } else if (item instanceof DrinkableItem) {
            return "Elixirs";
        } else {
            return "All";
        }
    }

    @NotNull
    private static ArrayList<RecipeIngredientData> getRecipeData(Recipe<?> recipe) {
        var resultItemIdentifier = BuiltInRegistries.ITEM.getKey(recipe.getResultItem(level.registryAccess()).getItem());
        var recipeData = new ArrayList<RecipeIngredientData>(10);
        recipeData.add(new RecipeIngredientData(
                resultItemIdentifier.toString(),
                recipe.getResultItem(level.registryAccess()).getItem().getName(recipe.getResultItem(level.registryAccess()).getItem().getDefaultInstance()).getString(),
                String.format("/img/items/%s.png", resultItemIdentifier.getPath()),
                recipe.getResultItem(level.registryAccess()).getItem())
        );
        if (recipe instanceof ShapedRecipe || recipe instanceof ShapelessRecipe) {
            recipe.getIngredients().forEach(ingredient -> {
                handleIngredient(ingredient, recipeData, recipe);
            });
        } else if (recipe instanceof SmithingTransformRecipe smithingRecipe) {
            handleIngredient(Ingredient.of(BuiltInRegistries.ITEM.stream().map(Item::getDefaultInstance).filter(smithingRecipe::isTemplateIngredient).findFirst().orElse(ItemStack.EMPTY)), recipeData, recipe);
            handleIngredient(Ingredient.of(BuiltInRegistries.ITEM.stream().map(Item::getDefaultInstance).filter(smithingRecipe::isBaseIngredient).findFirst().orElse(ItemStack.EMPTY)), recipeData, recipe);
            handleIngredient(Ingredient.of(BuiltInRegistries.ITEM.stream().map(Item::getDefaultInstance).filter(smithingRecipe::isAdditionIngredient).findFirst().orElse(ItemStack.EMPTY)), recipeData, recipe);
        } else if (recipe instanceof NoAdditionSmithingTransformRecipe smithingRecipe) {
            handleIngredient(Ingredient.of(BuiltInRegistries.ITEM.stream().map(Item::getDefaultInstance).filter(smithingRecipe::isTemplateIngredient).findFirst().orElse(ItemStack.EMPTY)), recipeData, recipe);
            handleIngredient(Ingredient.of(BuiltInRegistries.ITEM.stream().map(Item::getDefaultInstance).filter(smithingRecipe::isBaseIngredient).findFirst().orElse(ItemStack.EMPTY)), recipeData, recipe);
        }
        return recipeData;
    }

    private static @Nullable Recipe getRecipeFor(CommandSourceStack sourceStack, Item item) {
        return sourceStack.getRecipeManager().getRecipes().stream()
                .filter(recipe -> recipe.value().getResultItem(level.registryAccess()).is(item))
                // max prioritizes smithing recipes over crafting recipes (If both present) due to alphabetical sorting
                .max(Comparator.comparing(recipeHolder -> BuiltInRegistries.RECIPE_TYPE.getKey(recipeHolder.value().getType()).toString()))
                .map(RecipeHolder::value).orElse(null);
    }

    private static String postProcess(StringBuilder sb) {
        return sb.toString()
                .replace("netherite_spell_book.png", "netherite_spell_book.gif")
                .replace("ruined_book.png", "ruined_book.gif")
                .replace("lightning_bottle.png", "lightning_bottle.gif")
                .replace("cinder_essence.png", "cinder_essence.gif")
                .replace("nature_upgrade_orb.png", "nature_upgrade_orb.gif")
                .replace("evasion_elixir.png", "evasion_elixir.gif")
                .replace("/upgrade_orb.png", "/upgrade_orb.gif")
                .replace("fire_upgrade_orb.png", "fire_upgrade_orb.gif")
                .replace("holy_upgrade_orb.png", "holy_upgrade_orb.gif")
                .replace("lightning_upgrade_orb.png", "lightning_upgrade_orb.gif")
                .replace("ender_upgrade_orb.png", "ender_upgrade_orb.gif")
                .replace("mana_upgrade_orb.png", "upgrade_orb_mana.gif")
                .replace("protection_upgrade_orb.png", "upgrade_orb_protection.gif")
                .replace("ice_upgrade_orb.png", "upgrade_orb_ice.gif")
                .replace("evocation_upgrade_orb.png", "upgrade_orb_evocation.gif")
                .replace("cooldown_upgrade_orb.png", "upgrade_orb_cooldown.gif")
                .replace("blood_upgrade_orb.png", "upgrade_orb_blood.gif")
                .replace("wayward_compass.png", "wayward_compass.gif")
                .replace("affinity_ring.png", "affinity_rings.gif")
                .replace("energized_core.png", "energized_core.gif")
                .replace("Deepslate Mithril Ore", "Mithril Ore (Deepslate)");
    }

    private static String getSpells(ItemStack itemStack) {
        if (itemStack.getItem() instanceof SpellBook) {
            var spellList = ISpellContainer.get(itemStack);

            return spellList.getActiveSpells().stream().map(spell -> {
                return spell.getSpell().getDisplayName(null).getString() + " (" + spell.getLevel() + ")";
            }).collect(Collectors.joining(", "));
        }
        return "";
    }

    private static String getTooltip(ServerPlayer player, ItemStack itemStack) {
        return itemStack.getTooltipLines(Item.TooltipContext.EMPTY, player, TooltipFlag.Default.NORMAL)
                .stream()
                .skip(1) //First component is always the name. Ignore it
                .map(Component::getString)
                .filter(x -> !x.trim().isEmpty() && !x.contains("Slot"))
                .collect(Collectors.joining("<br>"))
//                        .replace(":,", ": ")
//                        .replace("  ", " ")
//                        .split(","))
//                .filter(item -> !item.contains("Slot"))
//                .collect(Collectors.joining(","))
                .trim()
//                .replace(":", ":<br>")
                ;
    }

    private static void appendRecipeSorted(StringBuilder sb, Recipe recipe, List<RecipeIngredientData> recipeIngredientData, String group, String tooltip, int sort) {
        sb.append(String.format(RECIPE_DATA_TEMPLATE,
                getRecipeDataAtIndex(recipeIngredientData, 0).id,
                getRecipeDataAtIndex(recipeIngredientData, 0).name,
                getRecipeDataAtIndex(recipeIngredientData, 0).path,
                group,
                sort,
                recipe.getType(),
                getRecipeDataAtIndex(recipeIngredientData, 1).id,
                getRecipeDataAtIndex(recipeIngredientData, 1).name,
                getRecipeDataAtIndex(recipeIngredientData, 1).path,
                getRecipeDataAtIndex(recipeIngredientData, 2).id,
                getRecipeDataAtIndex(recipeIngredientData, 2).name,
                getRecipeDataAtIndex(recipeIngredientData, 2).path,
                getRecipeDataAtIndex(recipeIngredientData, 3).id,
                getRecipeDataAtIndex(recipeIngredientData, 3).name,
                getRecipeDataAtIndex(recipeIngredientData, 3).path,
                getRecipeDataAtIndex(recipeIngredientData, 4).id,
                getRecipeDataAtIndex(recipeIngredientData, 4).name,
                getRecipeDataAtIndex(recipeIngredientData, 4).path,
                getRecipeDataAtIndex(recipeIngredientData, 5).id,
                getRecipeDataAtIndex(recipeIngredientData, 5).name,
                getRecipeDataAtIndex(recipeIngredientData, 5).path,
                getRecipeDataAtIndex(recipeIngredientData, 6).id,
                getRecipeDataAtIndex(recipeIngredientData, 6).name,
                getRecipeDataAtIndex(recipeIngredientData, 6).path,
                getRecipeDataAtIndex(recipeIngredientData, 7).id,
                getRecipeDataAtIndex(recipeIngredientData, 7).name,
                getRecipeDataAtIndex(recipeIngredientData, 7).path,
                getRecipeDataAtIndex(recipeIngredientData, 8).id,
                getRecipeDataAtIndex(recipeIngredientData, 8).name,
                getRecipeDataAtIndex(recipeIngredientData, 8).path,
                getRecipeDataAtIndex(recipeIngredientData, 9).id,
                getRecipeDataAtIndex(recipeIngredientData, 9).name,
                getRecipeDataAtIndex(recipeIngredientData, 9).path,
                tooltip
        ));
    }

    private static void appendRecipe(StringBuilder sb, Recipe recipe, List<RecipeIngredientData> recipeIngredientData, String group, String tooltip) {
        appendRecipeSorted(sb, recipe, recipeIngredientData, group, tooltip, 0);
    }

    private static void appendSimple(StringBuilder sb, String name, Identifier itemResource, String tooltip) {
        sb.append(String.format(RECIPE_DATA_TEMPLATE,
                itemResource.toString(),
                name,
                String.format("/img/items/%s.png", itemResource.getPath()),
                "",
                "0",
                "none",
                "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", tooltip
        ));
    }

    private static void appendSimpleGrouped(StringBuilder sb, String name, Identifier itemResource, String group, String tooltip) {
        sb.append(String.format(RECIPE_DATA_TEMPLATE,
                itemResource.toString(),
                name,
                String.format("/img/items/%s.png", itemResource.getPath()),
                group,
                "0",
                "none",
                "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", tooltip
        ));
    }

    private static void appendSimpleGroupedSorted(StringBuilder sb, String name, Identifier itemResource, String group, String tooltip, int sort) {
        sb.append(String.format(RECIPE_DATA_TEMPLATE,
                itemResource.toString(),
                name,
                String.format("/img/items/%s.png", itemResource.getPath()),
                group,
                sort,
                "none",
                "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", "", tooltip
        ));
    }

    private static void handleIngredient(Ingredient ingredient, ArrayList<RecipeIngredientData> recipeData, Recipe recipe) {
        Arrays.stream(ingredient.getItems())
                .findFirst()
                .ifPresentOrElse(itemStack -> {
                    var itemResource = BuiltInRegistries.ITEM.getKey(itemStack.getItem());
                    var path = "";
                    if (itemResource.equals(IronsSpellbooks.id("wisewood_bookshelf"))) {
                        // hardcode fix for wisewood bookshelf recipe
                        itemResource = Identifier.withDefaultNamespace("bookshelf");
                    }

                    if (itemResource.toString().contains("irons_spellbooks")) {
                        path = String.format("/img/items/%s.png", itemResource.getPath());
                    } else {
                        path = String.format("/img/items/minecraft/%s.png", itemResource.getPath());
                    }
                    //Detect a specific ingredient tag and replace it will a gif of all applicable items
                    if (itemStack.is(ModTags.INSCRIBED_RUNES) && recipe.getResultItem(level.registryAccess()).is(ItemRegistry.BLANK_RUNE.get())) {
                        path = "/img/items/all_runes.gif";
                    }
                    recipeData.add(new RecipeIngredientData(
                            itemResource.toString(),
                            itemStack.getItem().getName(ItemStack.EMPTY).getString(),
                            path,
                            recipe.getResultItem(level.registryAccess()).getItem()));

                }, () -> {
                    recipeData.add(RecipeIngredientData.EMPTY);
                });
    }

    private static RecipeIngredientData getRecipeDataAtIndex(List<RecipeIngredientData> recipeIngredientData, int index) {
        if (index < recipeIngredientData.size()) {
            return recipeIngredientData.get(index);
        } else {
            return RecipeIngredientData.EMPTY;
        }
    }

    private static List<Item> getVisibleItems() {
        return BuiltInRegistries.ITEM.stream().filter(item -> CreativeModeTabs.allTabs().stream().anyMatch(tab -> tab.contains(new ItemStack(item)))).toList();
    }

    private record RecipeIngredientData(String id, String name, String path, Item item) {
        public static RecipeIngredientData EMPTY = new RecipeIngredientData("", "", "", null);
    }

    private static void generateSpellData() {
        try {
            var sb = new StringBuilder();

            SpellRegistry.REGISTRY.stream()
                    .filter(st -> (st.isEnabled() && st != SpellRegistry.none()))
                    .forEach(spellType -> {
                        var spellMin = spellType.getMinLevel();
                        var spellMax = spellType.getMaxLevel();

                        var uniqueInfo = processUniqueInfo(spellType);
                        var u1 = uniqueInfo.size() >= 1 ? uniqueInfo.get(0) : "";
                        var u2 = uniqueInfo.size() >= 2 ? uniqueInfo.get(1) : "";
                        var u3 = uniqueInfo.size() >= 3 ? uniqueInfo.get(2) : "";
                        var u4 = uniqueInfo.size() >= 4 ? uniqueInfo.get(3) : "";

                        sb.append(String.format(SPELL_DATA_TEMPLATE,
                                handleCapitalization(spellType.getDisplayName(null).getString()),
                                handleCapitalization(spellType.getSchoolType().getDisplayName().getString()),
                                String.format("/img/spells/%s.png", spellType.getSpellName()),
                                spellType.getMinLevel(),
                                spellType.getMaxLevel(),
                                spellType.getManaCost(spellMin),
                                spellType.getManaCost(spellMax),
                                spellType.getSpellCooldown(),
                                handleCapitalization(spellType.getCastType().name()),
                                handleCapitalization(spellType.getRarity(spellMin).name()),
                                handleCapitalization(spellType.getRarity(spellMax).name()),
                                Component.translatable(String.format("%s.guide", spellType.getComponentId())).getString(),
                                u1,
                                u2,
                                u3,
                                u4)
                        );
                    });

            var file = new BufferedWriter(new FileWriter("spell_data.yml"));
            file.write(sb.toString());
            file.close();
        } catch (Exception e) {
            IronsSpellbooks.LOGGER.debug(e.getMessage());
        }
    }

    private static List<String> processUniqueInfo(AbstractSpell spell) {
        List<String> text = new ArrayList<>();
        var uniqueInfoMin = spell.getUniqueInfo(spell.getMinLevel(), null);
        var uniqueInfoMax = spell.getUniqueInfo(spell.getMaxLevel(), null);
        for (int i = 0; i < uniqueInfoMax.size(); i++) {
            var lineMinLevel = uniqueInfoMin.get(i).getString().split(" ");
            var lineMaxLevel = uniqueInfoMax.get(i).getString().split(" ");
            int k = -1;
            for (int j = 0; j < lineMinLevel.length; j++) {
                if (lineMinLevel[j].matches("([+\\-])?\\d\\.?\\d*(s|m|%)*")) {
                    k = j;
                    break;
                }
            }
            if (k >= 0 && !lineMinLevel[k].equals(lineMaxLevel[k])) {
                StringBuilder builder = new StringBuilder();
                for (int j = 0; j < lineMinLevel.length; j++) {
                    if (j == k) {
                        builder.append(String.format("%s-%s", lineMinLevel[k], lineMaxLevel[k])).append(" ");
                    } else {
                        builder.append(lineMinLevel[j]).append(" ");
                    }
                }
                text.add(builder.toString().strip());
//                text.add(String.format(uniqueInfoMin.get(i).getString().replaceFirst(lineMinLevel[k], "%s"), String.format("%s-%s", lineMinLevel[k], lineMaxLevel[k])));
            } else {
                text.add(uniqueInfoMin.get(i).getString());
            }
        }
        return text;
    }

    public static String handleCapitalization(String input) {
        return Arrays.stream(input.toLowerCase().split("[ |_]"))
                .map(word -> {
                    if (word.equals("spell")) {
                        return "";
                    } else {
                        var first = word.substring(0, 1);
                        var rest = word.substring(1);
                        return first.toUpperCase() + rest;
                    }
                })
                .collect(Collectors.joining(" "))
                .trim();
    }

    private enum CraftingType {
        CRAFTING_TABLE,
        SMITHING_TABLE,
        NOT_CRAFTABLE
    }
}