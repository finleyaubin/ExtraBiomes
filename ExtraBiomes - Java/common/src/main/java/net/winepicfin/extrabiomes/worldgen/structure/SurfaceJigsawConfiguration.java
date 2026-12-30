package net.winepicfin.extrabiomes.worldgen.structure;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;

import java.util.Optional;

public record SurfaceJigsawConfiguration(Holder<StructureTemplatePool> startPool, int size, int startHeight,
                                         Optional<Heightmap.Types> projectStartToHeightmap) implements FeatureConfiguration {
    public static final Codec<SurfaceJigsawConfiguration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            StructureTemplatePool.CODEC.fieldOf("start_pool").forGetter(SurfaceJigsawConfiguration::startPool),
            Codec.intRange(0, 7).fieldOf("size").forGetter(SurfaceJigsawConfiguration::size),
            Codec.INT.fieldOf("start_height").forGetter(SurfaceJigsawConfiguration::startHeight),
            Heightmap.Types.CODEC.optionalFieldOf("project_start_to_heightmap").forGetter(SurfaceJigsawConfiguration::projectStartToHeightmap)
    ).apply(instance, SurfaceJigsawConfiguration::new));
}
