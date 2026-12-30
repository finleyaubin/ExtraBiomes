package net.winepicfin.extrabiomes.worldgen.structure.piratevillage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;

public record PirateVillageConfiguration(Holder<StructureTemplatePool> startPool, int size) implements FeatureConfiguration {
    public static final Codec<PirateVillageConfiguration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            StructureTemplatePool.CODEC.fieldOf("start_pool").forGetter(PirateVillageConfiguration::startPool),
            Codec.intRange(0, 7).fieldOf("size").forGetter(PirateVillageConfiguration::size)
    ).apply(instance, PirateVillageConfiguration::new));
}
