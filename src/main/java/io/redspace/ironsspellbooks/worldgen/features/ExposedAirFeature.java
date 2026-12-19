package io.redspace.ironsspellbooks.worldgen.features;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;

public class ExposedAirFeature implements Feature {
    public static final MapCodec<ExposedAirFeature> CODEC =
            StructureFeatureConfiguration.MAP_CODEC.xmap(ExposedAirFeature::new, feature -> feature.configuration);

    private static final net.minecraft.world.level.block.state.BlockState AIR = Blocks.CAVE_AIR.defaultBlockState();
    private final StructureFeatureConfiguration configuration;

    public ExposedAirFeature(StructureFeatureConfiguration configuration) {
        this.configuration = configuration;
    }

    @Override
    public MapCodec<ExposedAirFeature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin) {
        int xsize = configuration.xsize();
        int ysize = configuration.ysize();
        int zsize = configuration.zsize();
        int minX = -xsize / 2;
        int maxX = xsize / 2;
        int minY = -1;
        int maxY = ysize - 1;
        int minZ = -zsize / 2;
        int maxZ = zsize / 2;
        int sideOpenings = 0;

        for (int dx = minX; dx <= maxX; dx++) {
            for (int dy = minY; dy <= maxY; dy++) {
                for (int dz = minZ; dz <= maxZ; dz++) {
                    BlockPos currentPos = origin.offset(dx, dy, dz);
                    boolean isSolid = level.getBlockState(currentPos).isSolid();
                    if (dy == minY && !isSolid) return false;
                    if (dy == maxY && isSolid) return false;
                    if ((dx == minX || dx == maxX || dz == minZ || dz == maxZ)
                            && dy == 0
                            && level.isEmptyBlock(currentPos)
                            && level.isEmptyBlock(currentPos.above())) {
                        sideOpenings++;
                    }
                }
            }
        }

        int perimeter = xsize * 2 + zsize * 2;
        if (sideOpenings < perimeter * .25) return false;

        var structureTemplate = level.getLevel().getStructureTemplateManager().getOrCreate(configuration.structureTemplateLocation());
        var placementSettings = new StructurePlaceSettings().setMirror(Mirror.NONE).setRotation(Rotation.NONE);
        var structurePos = origin.offset(minX, -1, minZ).offset(configuration.offset());
        structureTemplate.placeInWorld(level, structurePos, structurePos, placementSettings, random, 2);
        return true;
    }
}