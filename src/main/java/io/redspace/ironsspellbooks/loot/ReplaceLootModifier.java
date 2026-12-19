package io.redspace.ironsspellbooks.loot;

import com.google.common.base.Suppliers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.AllOfCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.Optional;
import java.util.function.Supplier;

public class ReplaceLootModifier extends LootModifier {
    public static final Supplier<MapCodec<ReplaceLootModifier>> CODEC = Suppliers.memoize(() ->
            RecordCodecBuilder.mapCodec(builder -> codecStart(builder).and(
                    builder.group(
                            Codec.STRING.fieldOf("key").forGetter(m -> m.resourceLocationKey),
                            Codec.DOUBLE.fieldOf("chanceToReplace").forGetter(m -> m.chanceToReplace)
                    )
            ).apply(builder, ReplaceLootModifier::new)));

    private final String resourceLocationKey;
    private final double chanceToReplace;

    public ReplaceLootModifier(Optional<Holder<LootItemCondition>> condition, int priority, String resourceLocationKey, double chanceToReplace) {
        super(condition, priority);
        this.resourceLocationKey = resourceLocationKey;
        this.chanceToReplace = Mth.clamp(chanceToReplace, 0, 1.0);
    }

    public ReplaceLootModifier(LootItemCondition[] conditions, String key, double chance) {
        this(combine(conditions), IGlobalLootModifier.DEFAULT_PRIORITY, key, chance);
    }

    private static Optional<Holder<LootItemCondition>> combine(LootItemCondition[] conditions) {
        if (conditions == null || conditions.length == 0) return Optional.empty();
        var holders = Arrays.stream(conditions).map(Holder::direct).toList();
        return Optional.of(Holder.direct(AllOfCondition.allOf(HolderSet.direct(holders))));
    }

    @Override
    protected @NotNull ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        // This replacement is only valid for the trial-chamber corridor pot table.
        if (!context.getQueriedLootTableId().equals(BuiltInLootTables.TRIAL_CHAMBERS_CORRIDOR_POT.identifier())) {
            return generatedLoot;
        }

        double roll = context.getRandom().nextDouble();
        IronsSpellbooks.LOGGER.debug("InjectPoolLootModifier.doApply {}: {} < {}", resourceLocationKey, roll, chanceToReplace);
        if (roll < chanceToReplace) {
            Identifier path = Identifier.parse(resourceLocationKey);
            var lootTable = context.getLevel().getServer().reloadableRegistries()
                    .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, path));
            ObjectArrayList<ItemStack> objectarraylist = new ObjectArrayList<>();
            // Use raw to avoid recursively applying all global loot modifiers.
            lootTable.getRandomItemsRaw(context, objectarraylist::add);
            return objectarraylist;
        }
        return generatedLoot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC.get();
    }
}