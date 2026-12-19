package io.redspace.ironsspellbooks.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.redspace.ironsspellbooks.item.FurledMapItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.List;
import java.util.Optional;

public class FurledMapLootFunction extends IronsConditionalLootFunction {
    private final String destination;
    private final String translation;
    private final Optional<String> dimension;

    public static final MapCodec<FurledMapLootFunction> CODEC = RecordCodecBuilder.mapCodec(builder -> builder.group(
            LootItemCondition.DIRECT_CODEC.listOf().optionalFieldOf("conditions", List.of()).forGetter(data -> data.conditions),
            Codec.STRING.fieldOf("destination").forGetter(FurledMapLootFunction::getDestination),
            Codec.STRING.fieldOf("description_translation").forGetter(FurledMapLootFunction::getTranslation),
            Codec.STRING.optionalFieldOf("dimension").forGetter(FurledMapLootFunction::getDimension)
    ).apply(builder, FurledMapLootFunction::new));

    protected FurledMapLootFunction(List<LootItemCondition> conditions, String destination, String translation, Optional<String> dimension) {
        super(conditions);
        this.destination = destination;
        this.translation = translation;
        this.dimension = dimension;
    }

    public Optional<String> getDimension() { return dimension; }
    public String getDestination() { return destination; }
    public String getTranslation() { return translation; }

    public static LootItemFunction.Builder builder(String destination, String translation, Optional<String> dimension) {
        return () -> new FurledMapLootFunction(List.of(), destination, translation, dimension);
    }

    @Override
    protected ItemStack run(ItemStack itemStack, LootContext lootContext) {
        if (itemStack.getItem() instanceof FurledMapItem) {
            if (dimension.isPresent()) {
                return FurledMapItem.of(Identifier.parse(destination), ResourceKey.create(Registries.DIMENSION, Identifier.parse(dimension.get())), Component.translatable(translation));
            }
            return FurledMapItem.of(Identifier.parse(destination), Component.translatable(translation));
        }
        return itemStack;
    }

    @Override
    public MapCodec<? extends LootItemFunction> codec() { return CODEC; }
}