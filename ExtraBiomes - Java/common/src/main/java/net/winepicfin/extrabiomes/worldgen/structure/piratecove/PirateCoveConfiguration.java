package net.winepicfin.extrabiomes.worldgen.structure.piratecove;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;

public record PirateCoveConfiguration(Holder<StructureTemplatePool> cavePool) implements FeatureConfiguration {
    public static final Codec<PirateCoveConfiguration> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            StructureTemplatePool.CODEC.fieldOf("cave_pool").forGetter(PirateCoveConfiguration::cavePool)
    ).apply(instance, PirateCoveConfiguration::new));
}
