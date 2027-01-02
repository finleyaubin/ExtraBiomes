package net.winepicfin.extrabiomes.worldgen.features.sculk;

import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.SculkPatchConfiguration;

/** Vanilla's sculk patch, unchanged, run against a level that reads each block from the chunk once. */
public class MemoisedSculkPatchFeature extends Feature<SculkPatchConfiguration> {
    public MemoisedSculkPatchFeature() {
        super(SculkPatchConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<SculkPatchConfiguration> context) {
        return Feature.SCULK_PATCH.place(context.config(), new BlockStateMemoLevel(context.level()),
                context.chunkGenerator(), context.random(), context.origin());
    }
}
