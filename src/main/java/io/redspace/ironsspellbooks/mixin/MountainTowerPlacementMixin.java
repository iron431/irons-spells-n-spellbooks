package io.redspace.ironsspellbooks.mixin;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.pools.DimensionPadding;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasLookup;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Optional;

/** Finds a nearby stable foundation site for the Mountain Tower without changing its structure spacing. */
@Mixin(JigsawStructure.class)
public abstract class MountainTowerPlacementMixin {
    private static final int SEARCH_RADIUS = 48;
    private static final int SEARCH_STEP = 8;
    private static final int FOUNDATION_SIZE = 20;
    private static final int FOUNDATION_SAMPLE_STEP = 5;
    private static final int MAX_FOUNDATION_HEIGHT_VARIANCE = 8;

    @Redirect(
            method = "findGenerationPoint",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/levelgen/structure/pools/JigsawPlacement;addPieces(Lnet/minecraft/world/level/levelgen/structure/Structure$GenerationContext;Lnet/minecraft/core/Holder;Ljava/util/Optional;ILnet/minecraft/core/BlockPos;ZLjava/util/Optional;Lnet/minecraft/world/level/levelgen/structure/structures/JigsawStructure$MaxDistance;Lnet/minecraft/world/level/levelgen/structure/pools/alias/PoolAliasLookup;Lnet/minecraft/world/level/levelgen/structure/pools/DimensionPadding;Lnet/minecraft/world/level/levelgen/structure/templatesystem/LiquidSettings;)Ljava/util/Optional;"
            )
    )
    private Optional<Structure.GenerationStub> irons_spellbooks$findStableMountainTowerSite(
            Structure.GenerationContext context,
            Holder<StructureTemplatePool> startPool,
            Optional<Identifier> startJigsaw,
            int maxDepth,
            BlockPos startPos,
            boolean doExpansionHack,
            Optional<Heightmap.Types> projectStartToHeightmap,
            JigsawStructure.MaxDistance maxDistanceFromCenter,
            PoolAliasLookup poolAliasLookup,
            DimensionPadding dimensionPadding,
            LiquidSettings liquidSettings
    ) {
        boolean mountainTower = startPool.unwrapKey()
                .map(key -> key.identifier().equals(IronsSpellbooks.id("mountain_tower_pool")))
                .orElse(false);
        boolean evokerFort = startPool.unwrapKey()
                .map(key -> key.identifier().equals(IronsSpellbooks.id("evoker_fort/start_pool")))
                .orElse(false);

        BlockPos selectedStart = mountainTower
                ? findStableStart(context, startPos)
                : evokerFort ? findStableEvokerFortStart(context, startPos) : startPos;
        if (selectedStart == null) {
            return Optional.empty();
        }

        return JigsawPlacement.addPieces(
                context, startPool, startJigsaw, maxDepth, selectedStart,
                doExpansionHack, projectStartToHeightmap, maxDistanceFromCenter,
                poolAliasLookup, dimensionPadding, liquidSettings
        );
    }

    private static BlockPos findStableEvokerFortStart(Structure.GenerationContext context, BlockPos original) {
        ChunkGenerator generator = context.chunkGenerator();
        final int foundationSize = 19; // Exact X/Z size of evoker_fort/tower.nbt
        final int maxHeightVariance = 5;
        BlockPos best = null;
        long bestScore = Long.MAX_VALUE;

        for (int dx = -SEARCH_RADIUS; dx <= SEARCH_RADIUS; dx += SEARCH_STEP) {
            for (int dz = -SEARCH_RADIUS; dz <= SEARCH_RADIUS; dz += SEARCH_STEP) {
                int candidateX = original.getX() + dx;
                int candidateZ = original.getZ() + dz;
                int centerX = candidateX + foundationSize / 2;
                int centerZ = candidateZ + foundationSize / 2;

                if (!context.couldValidBiomeExistInTerrainColumn(centerX, centerZ)) {
                    continue;
                }

                int minHeight = Integer.MAX_VALUE;
                int maxHeight = Integer.MIN_VALUE;
                int[][] heights = new int[5][5];
                for (int x = 0; x < 5; x++) {
                    for (int z = 0; z < 5; z++) {
                        // Sample from edge to edge so holes and drops near the entrance are considered.
                        int offsetX = (x * (foundationSize - 1) + 2) / 4;
                        int offsetZ = (z * (foundationSize - 1) + 2) / 4;
                        int height = generator.getFirstFreeHeight(
                                candidateX + offsetX, candidateZ + offsetZ, Heightmap.Types.WORLD_SURFACE_WG,
                                context.heightAccessor(), context.randomState()
                        );
                        heights[x][z] = height;
                        minHeight = Math.min(minHeight, height);
                        maxHeight = Math.max(maxHeight, height);
                    }
                }

                int variance = maxHeight - minHeight;
                if (variance > maxHeightVariance) {
                    continue;
                }

                long roughness = 0;
                for (int x = 0; x < 5; x++) {
                    for (int z = 0; z < 5; z++) {
                        if (x < 4) roughness += Math.abs(heights[x][z] - heights[x + 1][z]);
                        if (z < 4) roughness += Math.abs(heights[x][z] - heights[x][z + 1]);
                    }
                }

                long distance = (long) dx * dx + (long) dz * dz;
                long score = (long) variance * 100_000L + roughness * 100L + distance;
                if (score < bestScore) {
                    bestScore = score;
                    best = new BlockPos(candidateX, original.getY(), candidateZ);
                }
            }
        }

        // Keep the original structure spacing, but omit this fort only if no usable foundation is nearby.
        return best;
    }

    private static BlockPos findStableStart(Structure.GenerationContext context, BlockPos original) {
        ChunkGenerator generator = context.chunkGenerator();
        BlockPos best = null;
        long bestScore = Long.MAX_VALUE;
        int bestVariance = Integer.MAX_VALUE;

        for (int dx = -SEARCH_RADIUS; dx <= SEARCH_RADIUS; dx += SEARCH_STEP) {
            for (int dz = -SEARCH_RADIUS; dz <= SEARCH_RADIUS; dz += SEARCH_STEP) {
                int candidateX = original.getX() + dx;
                int candidateZ = original.getZ() + dz;
                int centerX = candidateX + FOUNDATION_SIZE / 2;
                int centerZ = candidateZ + FOUNDATION_SIZE / 2;

                // Keep the relocated structure in a column where one of its allowed biomes can exist.
                if (!context.couldValidBiomeExistInTerrainColumn(centerX, centerZ)) {
                    continue;
                }

                int minHeight = Integer.MAX_VALUE;
                int maxHeight = Integer.MIN_VALUE;
                int[][] heights = new int[5][5];
                for (int x = 0; x < 5; x++) {
                    for (int z = 0; z < 5; z++) {
                        int sampleX = candidateX + x * FOUNDATION_SAMPLE_STEP;
                        int sampleZ = candidateZ + z * FOUNDATION_SAMPLE_STEP;
                        int height = generator.getFirstFreeHeight(
                                sampleX, sampleZ, Heightmap.Types.WORLD_SURFACE_WG,
                                context.heightAccessor(), context.randomState()
                        );
                        heights[x][z] = height;
                        minHeight = Math.min(minHeight, height);
                        maxHeight = Math.max(maxHeight, height);
                    }
                }

                int variance = maxHeight - minHeight;
                if (variance > MAX_FOUNDATION_HEIGHT_VARIANCE) {
                    continue;
                }

                long roughness = 0;
                for (int x = 0; x < 5; x++) {
                    for (int z = 0; z < 5; z++) {
                        if (x < 4) roughness += Math.abs(heights[x][z] - heights[x + 1][z]);
                        if (z < 4) roughness += Math.abs(heights[x][z] - heights[x][z + 1]);
                    }
                }

                long distance = (long) dx * dx + (long) dz * dz;
                long score = (long) variance * 100_000L + roughness * 100L + distance;
                if (score < bestScore) {
                    bestScore = score;
                    bestVariance = variance;
                    best = new BlockPos(candidateX, original.getY(), candidateZ);
                }
            }
        }

        // Do not place the tower on a slope when no acceptable foundation site exists nearby.
        return best != null && bestVariance <= MAX_FOUNDATION_HEIGHT_VARIANCE ? best : null;
    }
}
