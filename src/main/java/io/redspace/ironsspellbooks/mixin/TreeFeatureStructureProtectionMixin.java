package io.redspace.ironsspellbooks.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.util.RandomSource;
import net.minecraft.resources.ResourceKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;
import java.util.Optional;

@Mixin(TreeFeature.class)
public abstract class TreeFeatureStructureProtectionMixin {
    private static final int TREE_CLEARANCE = 4;
    private static final int TREE_MAX_HEIGHT = 24;

    @Inject(method = "place", at = @At("HEAD"), cancellable = true)
    private void irons_spellbooks$preventNaturalTreesInsideStructures(
            WorldGenLevel level,
            ChunkGenerator generator,
            RandomSource random,
            BlockPos origin,
            CallbackInfoReturnable<Boolean> cir
    ) {
        // Only suppress natural world-generation trees. Player-grown saplings are unaffected.
        if (!(level instanceof WorldGenRegion region)) {
            return;
        }

        StructureManager structureManager = region.getLevel().structureManager().forWorldGenRegion(region);
        Map<Structure, it.unimi.dsi.fastutil.longs.LongSet> references = structureManager.getAllStructuresAt(origin);
        if (references.isEmpty()) {
            return;
        }

        Registry<Structure> structures = region.registryAccess().lookupOrThrow(Registries.STRUCTURE);
        for (Structure structure : references.keySet()) {
            Optional<ResourceKey<Structure>> key = structures.getResourceKey(structure);
            if (key.isEmpty() || !"irons_spellbooks".equals(key.get().identifier().getNamespace())) {
                continue;
            }

            StructureStart start = structureManager.getStructureAt(origin, structure);
            if (start == StructureStart.INVALID_START || !start.isValid()) {
                continue;
            }

            Optional<BoundingBox> structureBounds = BoundingBox.encapsulatingBoxes(
                    start.getPieces().stream().map(StructurePiece::getBoundingBox).toList()
            );
            if (structureBounds.isEmpty()) {
                continue;
            }

            // Include a small canopy margin so trees just outside a wall do not grow into the courtyard.
            BoundingBox possibleTreeBounds = new BoundingBox(
                    origin.getX() - TREE_CLEARANCE,
                    origin.getY(),
                    origin.getZ() - TREE_CLEARANCE,
                    origin.getX() + TREE_CLEARANCE,
                    origin.getY() + TREE_MAX_HEIGHT,
                    origin.getZ() + TREE_CLEARANCE
            );
            if (structureBounds.get().intersects(possibleTreeBounds)) {
                cir.setReturnValue(false);
                return;
            }
        }
    }
}
