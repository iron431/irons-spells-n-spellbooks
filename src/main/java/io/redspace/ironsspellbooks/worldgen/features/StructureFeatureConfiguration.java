package io.redspace.ironsspellbooks.worldgen.features;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

public record StructureFeatureConfiguration(Identifier structureTemplateLocation, int xsize, int ysize,
                                            int zsize, BlockPos offset) {
    public static final MapCodec<StructureFeatureConfiguration> MAP_CODEC = RecordCodecBuilder.mapCodec(builder -> builder.group(
            Identifier.CODEC.fieldOf("structure_piece").forGetter(StructureFeatureConfiguration::structureTemplateLocation),
            Codec.intRange(1, 16).fieldOf("x_size").forGetter(StructureFeatureConfiguration::xsize),
            Codec.intRange(1, 16).fieldOf("y_size").forGetter(StructureFeatureConfiguration::ysize),
            Codec.intRange(1, 16).fieldOf("z_size").forGetter(StructureFeatureConfiguration::zsize),
            BlockPos.CODEC.fieldOf("offset").forGetter(StructureFeatureConfiguration::offset)
    ).apply(builder, StructureFeatureConfiguration::new));
    public static final Codec<StructureFeatureConfiguration> CODEC = MAP_CODEC.codec();
}