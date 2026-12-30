package net.winepicfin.extrabiomes.worldgen.structure.windmill;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;

public record WindmillConfiguration(Holder<StructureTemplatePool> startPool, Holder<StructureTemplatePool> createStartPool,
                                    Heightmap.Types projectStartToHeightmap, ResourceKey<StructureSet> excludedSet,
                                    int exclusionChunks) implements FeatureConfiguration {
    public static final Codec<WindmillConfiguration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            StructureTemplatePool.CODEC.fieldOf("start_pool").forGetter(WindmillConfiguration::startPool),
            StructureTemplatePool.CODEC.fieldOf("create_start_pool").forGetter(WindmillConfiguration::createStartPool),
            Heightmap.Types.CODEC.fieldOf("project_start_to_heightmap").forGetter(WindmillConfiguration::projectStartToHeightmap),
            ResourceKey.codec(Registry.STRUCTURE_SET_REGISTRY).fieldOf("excluded_set").forGetter(WindmillConfiguration::excludedSet),
            Codec.intRange(1, 16).fieldOf("exclusion_chunks").forGetter(WindmillConfiguration::exclusionChunks)
    ).apply(instance, WindmillConfiguration::new));
}
