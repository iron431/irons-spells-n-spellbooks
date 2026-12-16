package io.redspace.ironsspellbooks.datagen;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.datagen.worldgen.IronStructures;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.ImpossibleTrigger;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.LocationPredicate;
import net.minecraft.advancements.critereon.PlayerTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.data.AdvancementProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import top.theillusivec4.curios.api.SlotPredicate;
import top.theillusivec4.curios.common.util.EquipCurioTrigger;

import java.util.Optional;
import java.util.function.Consumer;

public class IronAdvancementProvider implements AdvancementProvider.AdvancementGenerator {
    private static final ResourceLocation PEDESTAL_BACKGROUND = IronsSpellbooks.id("textures/block/pedestal_side.png");

    @Override
    public void generate(HolderLookup.Provider registries, Consumer<AdvancementHolder> saver, ExistingFileHelper existingFileHelper) {
        var inscriptionTable = ItemRegistry.INSCRIPTION_TABLE_BLOCK_ITEM.get();
        Advancement.Builder.advancement()
                .display(ItemRegistry.GOLD_SPELL_BOOK.get(), title("root"), description("root"), PEDESTAL_BACKGROUND, AdvancementType.TASK, false, false, false)
                .addCriterion("inscription_table", hasAny(inscriptionTable))
                .save(saver, id("root").toString());

        inventory(saver, "make_inscription_table", "root", inscriptionTable, "make_inscription_table", AdvancementType.TASK, false, false, false, "inscription_table", inscriptionTable);
        inventory(saver, "make_scroll_forge", "make_inscription_table", ItemRegistry.SCROLL_FORGE_BLOCK.get(), "make_scroll_forge", AdvancementType.GOAL, true, true, false, "scroll_forge", ItemRegistry.SCROLL_FORGE_BLOCK.get());
        inventory(saver, "make_arcane_anvil", "make_scroll_forge", ItemRegistry.ACANE_ANVIL_BLOCK_ITEM.get(), "make_arcane_anvil", AdvancementType.CHALLENGE, true, true, false, "arcane_anvil", ItemRegistry.ACANE_ANVIL_BLOCK_ITEM.get());
        inventory(saver, "make_wayward_compass", "root", ItemRegistry.WAYWARD_COMPASS.get(), "make_wayward_compass", AdvancementType.GOAL, true, true, false, "inscription_table", ItemRegistry.WAYWARD_COMPASS.get());

        builder(ResourceLocation.withDefaultNamespace("story/mine_stone"), inscriptionTable, "make_inscription_table", AdvancementType.GOAL, true, true, false)
                .addCriterion("inscription_table", hasAny(inscriptionTable))
                .save(saver, IronsSpellbooks.id("make_inscription_table").toString());

        var catacombs = registries.lookupOrThrow(Registries.STRUCTURE).getOrThrow(IronStructures.CATACOMBS);
        builder("make_wayward_compass", Items.SKELETON_SKULL, "enter_catacombs", AdvancementType.TASK, true, true, true)
                .addCriterion("in_catacombs", PlayerTrigger.TriggerInstance.located(LocationPredicate.Builder.inStructure(catacombs)))
                .save(saver, id("enter_catacombs").toString());
        builder("root", Items.CHEST, "steal_from_wizard", AdvancementType.TASK, true, true, true)
                .addCriterion("anger_wizard", CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()))
                .save(saver, id("steal_from_wizard").toString());

        inventory(saver, "ink_root", "root", ItemRegistry.INK_COMMON.get(), "ink_root", AdvancementType.TASK, true, true, false, "requirement",
                ItemRegistry.INK_COMMON.get(), ItemRegistry.INK_UNCOMMON.get(), ItemRegistry.INK_RARE.get(), ItemRegistry.INK_EPIC.get(), ItemRegistry.INK_LEGENDARY.get());
        inventory(saver, "ink_legendary", "ink_root", ItemRegistry.INK_LEGENDARY.get(), "ink_legendary", AdvancementType.CHALLENGE, true, true, false, "requirement", ItemRegistry.INK_LEGENDARY.get());

        var slot = SlotPredicate.Builder.slot().of("spellbook").build();
        var equipSpellBook = new EquipCurioTrigger.TriggerInstance(Optional.empty(), Optional.empty(), Optional.empty(), Optional.of(slot));
        builder("root", ItemRegistry.COPPER_SPELL_BOOK.get(), "spell_book_equip", AdvancementType.TASK, true, true, false)
                .addCriterion("requirement", EquipCurioTrigger.INSTANCE.createCriterion(equipSpellBook))
                .save(saver, id("spell_book_equip").toString());

        spellBook(saver, "spell_book_iron", "spell_book_equip", ItemRegistry.IRON_SPELL_BOOK.get(), "spell_book_iron", AdvancementType.TASK, true, false, false);
        spellBook(saver, "spell_book_gold", "spell_book_iron", ItemRegistry.GOLD_SPELL_BOOK.get(), "spell_book_gold", AdvancementType.TASK, true, false, false);
        spellBook(saver, "spell_book_diamond", "spell_book_gold", ItemRegistry.DIAMOND_SPELL_BOOK.get(), "spell_book_diamond", AdvancementType.GOAL, true, false, false);
        spellBook(saver, "spell_book_netherite", "spell_book_diamond", ItemRegistry.NETHERITE_SPELL_BOOK.get(), "spell_book_netherite", AdvancementType.CHALLENGE, true, false, false);
        spellBook(saver, "spell_book_blood", "spell_book_diamond", ItemRegistry.CURSED_DOLL_SPELLBOOK.get(), "spell_book_blood", AdvancementType.CHALLENGE, true, false, false);
        spellBook(saver, "spell_book_dragon", "spell_book_diamond", ItemRegistry.DRAGONSKIN_SPELL_BOOK.get(), "spell_book_dragon", AdvancementType.CHALLENGE, true, false, false);
        spellBook(saver, "spell_book_frostbranded", "spell_book_diamond", ItemRegistry.ICE_SPELL_BOOK.get(), "spell_book_frostbranded", AdvancementType.CHALLENGE, true, false, false);
        spellBook(saver, "spell_book_blaze", "spell_book_equip", ItemRegistry.BLAZE_SPELL_BOOK.get(), "spell_book_blaze", AdvancementType.TASK, true, true, true);
        spellBook(saver, "spell_book_dead_king", "spell_book_equip", ItemRegistry.NECRONOMICON.get(), "spell_book_blood_staff", AdvancementType.CHALLENGE, true, true, true);
        spellBook(saver, "spell_book_rotten", "spell_book_equip", ItemRegistry.ROTTEN_SPELL_BOOK.get(), "spell_book_rotten", AdvancementType.TASK, true, true, true);
        spellBook(saver, "spell_book_druidic", "spell_book_rotten", ItemRegistry.DRUIDIC_SPELL_BOOK.get(), "spell_book_druidic", AdvancementType.TASK, true, true, true);
        spellBook(saver, "spell_book_evoker", "spell_book_equip", ItemRegistry.EVOKER_SPELL_BOOK.get(), "spell_book_evoker", AdvancementType.CHALLENGE, true, true, true);
        spellBook(saver, "spell_book_villager", "spell_book_equip", ItemRegistry.VILLAGER_SPELL_BOOK.get(), "spell_book_villager", AdvancementType.TASK, true, true, true);

        inventory(saver, "staff_root", "root", ItemRegistry.GRAYBEARD_STAFF.get(), "staff_root", AdvancementType.TASK, true, true, false, "requirement",
                ItemRegistry.GRAYBEARD_STAFF.get(), ItemRegistry.ICE_STAFF.get(), ItemRegistry.ARTIFICER_STAFF.get(), ItemRegistry.BLOOD_STAFF.get());
        staff(saver, "staff_artificer", ItemRegistry.ARTIFICER_STAFF.get(), "staff_artificer", AdvancementType.TASK, false);
        staff(saver, "staff_blood_staff", ItemRegistry.BLOOD_STAFF.get(), "staff_blood_staff", AdvancementType.CHALLENGE, true);
        staff(saver, "staff_ice", ItemRegistry.ICE_STAFF.get(), "staff_ice", AdvancementType.TASK, false);
        staff(saver, "staff_lightning_rod", ItemRegistry.LIGHTNING_ROD_STAFF.get(), "staff_lightning_rod", AdvancementType.TASK, false);
        staff(saver, "staff_pyrium", ItemRegistry.PYRIUM_STAFF.get(), "pyrium_staff", AdvancementType.CHALLENGE, false);
    }

    private static void spellBook(Consumer<AdvancementHolder> saver, String name, String parent, ItemLike book, String langName, AdvancementType frame, boolean toast, boolean announce, boolean hidden) {
        inventory(saver, name, parent, book, langName, frame, toast, announce, hidden, "requirement", book);
    }

    private static void staff(Consumer<AdvancementHolder> saver, String name, ItemLike staff, String langName, AdvancementType frame, boolean hidden) {
        inventory(saver, name, "staff_root", staff, langName, frame, true, true, hidden, "requirement", staff);
    }

    private static void inventory(Consumer<AdvancementHolder> saver, String name, String parent, ItemLike icon, String langName, AdvancementType frame, boolean toast, boolean announce, boolean hidden, String criterion, ItemLike... items) {
        builder(parent, icon, langName, frame, toast, announce, hidden)
                .addCriterion(criterion, hasAny(items))
                .save(saver, id(name).toString());
    }

    private static Advancement.Builder builder(String parent, ItemLike icon, String langName, AdvancementType frame, boolean toast, boolean announce, boolean hidden) {
        return builder(id(parent), icon, langName, frame, toast, announce, hidden);
    }

    private static Advancement.Builder builder(ResourceLocation parent, ItemLike icon, String langName, AdvancementType frame, boolean toast, boolean announce, boolean hidden) {
        return Advancement.Builder.advancement()
                .parent(parent)
                .display(new ItemStack(icon), title(langName), description(langName), null, frame, toast, announce, hidden);
    }

    private static Criterion<InventoryChangeTrigger.TriggerInstance> hasAny(ItemLike... items) {
        return InventoryChangeTrigger.TriggerInstance.hasItems(ItemPredicate.Builder.item().of(items));
    }

    private static Component title(String langName) {
        return Component.translatable("advancements.irons_spellbooks." + langName + ".title");
    }

    private static Component description(String langName) {
        return Component.translatable("advancements.irons_spellbooks." + langName + ".description");
    }

    private static ResourceLocation id(String name) {
        return IronsSpellbooks.id("irons_spellbooks/" + name);
    }
}
