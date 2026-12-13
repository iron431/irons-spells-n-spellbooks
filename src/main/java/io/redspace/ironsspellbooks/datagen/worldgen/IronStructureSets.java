package io.redspace.ironsspellbooks.datagen.worldgen;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;

public class IronStructureSets {
    public static final ResourceKey<StructureSet> ANCIENT_BATTLEGROUND = key("ancient_battleground");
    public static final ResourceKey<StructureSet> CATACOMBS = key("catacombs");
    public static final ResourceKey<StructureSet> CITADEL = key("citadel");
    public static final ResourceKey<StructureSet> EVOKER_FORT = key("evoker_fort");
    public static final ResourceKey<StructureSet> ICE_SPIDER_DEN = key("ice_spider_den");
    public static final ResourceKey<StructureSet> IMPALED_ICEBREAKER = key("impaled_icebreaker");
    public static final ResourceKey<StructureSet> MANGROVE_HUT = key("mangrove_hut");
    public static final ResourceKey<StructureSet> MOUNTAIN_TOWER = key("mountain_tower");
    public static final ResourceKey<StructureSet> PYROMANCER_TOWER = key("pyromancer_tower");

    public static void bootstrap(BootstrapContext<StructureSet> context) {
        var structures = context.lookup(Registries.STRUCTURE);

        context.register(
                ANCIENT_BATTLEGROUND,
                new StructureSet(structures.getOrThrow(IronStructures.ANCIENT_BATTLEGROUND), new RandomSpreadStructurePlacement(35, 12, RandomSpreadType.LINEAR, 1111569999))
        );
        context.register(
                CATACOMBS,
                new StructureSet(structures.getOrThrow(IronStructures.CATACOMBS), new RandomSpreadStructurePlacement(72, 48, RandomSpreadType.LINEAR, 1794563212))
        );
        context.register(
                CITADEL,
                new StructureSet(structures.getOrThrow(IronStructures.CITADEL), new RandomSpreadStructurePlacement(100, 80, RandomSpreadType.LINEAR, 199995600))
        );
        context.register(
                EVOKER_FORT,
                new StructureSet(structures.getOrThrow(IronStructures.EVOKER_FORT), new RandomSpreadStructurePlacement(85, 50, RandomSpreadType.LINEAR, 684512))
        );
        context.register(
                ICE_SPIDER_DEN,
                new StructureSet(structures.getOrThrow(IronStructures.ICE_SPIDER_DEN), new RandomSpreadStructurePlacement(85, 50, RandomSpreadType.LINEAR, 126346))
        );
        context.register(
                IMPALED_ICEBREAKER,
                new StructureSet(structures.getOrThrow(IronStructures.IMPALED_ICEBREAKER), new RandomSpreadStructurePlacement(75, 50, RandomSpreadType.LINEAR, 87959402))
        );
        context.register(
                MANGROVE_HUT,
                new StructureSet(structures.getOrThrow(IronStructures.MANGROVE_HUT), new RandomSpreadStructurePlacement(25, 18, RandomSpreadType.LINEAR, 169476080))
        );
        context.register(
                MOUNTAIN_TOWER,
                new StructureSet(structures.getOrThrow(IronStructures.MOUNTAIN_TOWER), new RandomSpreadStructurePlacement(45, 33, RandomSpreadType.LINEAR, 194767080))
        );
        context.register(
                PYROMANCER_TOWER,
                new StructureSet(structures.getOrThrow(IronStructures.PYROMANCER_TOWER), new RandomSpreadStructurePlacement(85, 50, RandomSpreadType.LINEAR, 1512684))
        );
    }

    private static ResourceKey<StructureSet> key(String name) {
        return ResourceKey.create(Registries.STRUCTURE_SET, IronsSpellbooks.id(name));
    }
}
