package io.redspace.ironsspellbooks.loot;

import net.minecraft.util.context.ContextKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public abstract class IronsConditionalLootFunction implements LootItemFunction {
    protected final List<LootItemCondition> conditions;

    protected IronsConditionalLootFunction(List<LootItemCondition> conditions) {
        this.conditions = List.copyOf(conditions);
    }

    @Override
    public final ItemStack apply(ItemStack stack, LootContext context) {
        for (LootItemCondition condition : conditions) {
            if (!condition.test(context)) {
                return stack;
            }
        }
        return run(stack, context);
    }

    protected abstract ItemStack run(ItemStack stack, LootContext context);

    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return conditions.stream()
                .flatMap(condition -> condition.getReferencedContextParams().stream())
                .collect(Collectors.toUnmodifiableSet());
    }
}