package io.redspace.ironsspellbooks.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.redspace.ironsspellbooks.api.item.curios.AffinityData;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.item.curios.AffinityRing;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.List;

public class RandomizeRingEnhancementFunction extends IronsConditionalLootFunction {
    final SpellFilter spellFilter;

    protected RandomizeRingEnhancementFunction(List<LootItemCondition> conditions, SpellFilter spellFilter) {
        super(conditions);
        this.spellFilter = spellFilter;
    }

    public static final MapCodec<RandomizeRingEnhancementFunction> CODEC = RecordCodecBuilder.mapCodec(builder -> builder.group(
            LootItemCondition.DIRECT_CODEC.listOf().optionalFieldOf("conditions", List.of()).forGetter(data -> data.conditions),
            SpellFilter.CODEC.optionalFieldOf("spell_filter", new SpellFilter()).forGetter(data -> data.spellFilter)
    ).apply(builder, RandomizeRingEnhancementFunction::new));

    public static LootItemFunction.Builder builder(SpellFilter filter) {
        return () -> new RandomizeRingEnhancementFunction(List.of(), filter);
    }

    @Override
    protected ItemStack run(ItemStack itemStack, LootContext lootContext) {
        if (itemStack.getItem() instanceof AffinityRing) {
            var spell = spellFilter.getRandomSpell(lootContext.getRandom(), s -> s.isEnabled() && s.getMaxLevel() > 1);
            AffinityData.setAffinityData(itemStack, spell);
            return spell == SpellRegistry.none() ? ItemStack.EMPTY : itemStack;
        }
        return itemStack;
    }

    @Override
    public MapCodec<? extends LootItemFunction> codec() { return CODEC; }
}