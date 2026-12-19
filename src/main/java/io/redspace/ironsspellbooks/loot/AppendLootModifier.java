package io.redspace.ironsspellbooks.loot;

import com.google.common.base.Suppliers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.AllOfCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

public class AppendLootModifier extends LootModifier {
    public static final Supplier<MapCodec<AppendLootModifier>> CODEC = Suppliers.memoize(() ->
            RecordCodecBuilder.mapCodec(builder -> codecStart(builder).and(
                    Codec.STRING.fieldOf("key").forGetter(m -> m.resourceLocationKey)
            ).apply(builder, AppendLootModifier::new)));

    private static final Map<String, String> ENTITY_LOOT_TABLES = Map.of(
            "irons_spellbooks:entities/additional_blaze_loot", "minecraft:entities/blaze",
            "irons_spellbooks:entities/additional_dragon_loot", "minecraft:entities/ender_dragon",
            "irons_spellbooks:entities/additional_evoker_loot", "minecraft:entities/evoker",
            "irons_spellbooks:entities/additional_hoglin_loot", "minecraft:entities/hoglin",
            "irons_spellbooks:entities/additional_stray_loot", "minecraft:entities/stray"
    );

    private static final Set<String> SPAWNER_LOOT_TABLES = Set.of(
            "minecraft:spawners/ominous/trial_chamber/consumables",
            "minecraft:spawners/trial_chamber/consumables"
    );

    private final String resourceLocationKey;

    public AppendLootModifier(Optional<Holder<LootItemCondition>> condition, int priority, String resourceLocationKey) {
        super(condition, priority);
        this.resourceLocationKey = resourceLocationKey;
    }

    public AppendLootModifier(LootItemCondition[] conditions, String key) {
        this(combine(conditions), IGlobalLootModifier.DEFAULT_PRIORITY, key);
    }

    private static Optional<Holder<LootItemCondition>> combine(LootItemCondition[] conditions) {
        if (conditions == null || conditions.length == 0) return Optional.empty();
        var holders = Arrays.stream(conditions).map(Holder::direct).toList();
        return Optional.of(Holder.direct(AllOfCondition.allOf(HolderSet.direct(holders))));
    }

    @Override
    protected @NotNull ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        Identifier queriedTable = context.getQueriedLootTableId();
        String queriedTablePath = queriedTable.getPath();

        // Global entity drops are restricted to their exact vanilla loot table.
        // This remains a safety net if a datapack condition is missing or malformed.
        if (queriedTablePath.startsWith("entities/")) {
            String expectedTable = ENTITY_LOOT_TABLES.get(resourceLocationKey);
            if (expectedTable == null || !expectedTable.equals(queriedTable.toString())) {
                return generatedLoot;
            }
        } else if (queriedTablePath.startsWith("spawners/")) {
            if (!SPAWNER_LOOT_TABLES.contains(queriedTable.toString())) {
                return generatedLoot;
            }
        } else if (!queriedTablePath.startsWith("chests/")) {
            return generatedLoot;
        }

        Identifier path = Identifier.parse(resourceLocationKey);
        var lootTable = context.getLevel().getServer().reloadableRegistries()
                .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, path));
        ObjectArrayList<ItemStack> objectarraylist = new ObjectArrayList<>();
        // Use raw to avoid recursively applying all global loot modifiers.
        lootTable.getRandomItemsRaw(context, objectarraylist::add);
        generatedLoot.addAll(objectarraylist);
        return generatedLoot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC.get();
    }
}