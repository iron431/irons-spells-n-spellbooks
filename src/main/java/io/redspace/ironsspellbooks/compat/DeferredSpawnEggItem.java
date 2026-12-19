package io.redspace.ironsspellbooks.compat;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.TypedEntityData;

import java.util.function.Supplier;

/** Compatibility replacement for NeoForge's pre-26.3 deferred spawn egg item. */
public class DeferredSpawnEggItem extends SpawnEggItem {
    private final int primaryColor;
    private final int secondaryColor;

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static TypedEntityData<EntityType<?>> entityData(Supplier<? extends EntityType<? extends Mob>> entityType) {
        return (TypedEntityData) TypedEntityData.of(entityType.get(), new CompoundTag());
    }

    public DeferredSpawnEggItem(Supplier<? extends EntityType<? extends Mob>> entityType, int primaryColor, int secondaryColor, Item.Properties properties) {
        super(properties.component(DataComponents.ENTITY_DATA, entityData(entityType)));
        this.primaryColor = primaryColor;
        this.secondaryColor = secondaryColor;
    }

    public int getColor(int tintIndex) {
        return tintIndex == 0 ? primaryColor : secondaryColor;
    }
}