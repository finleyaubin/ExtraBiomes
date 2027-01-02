package net.winepicfin.extrabiomes.worldgen.tree;

import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.winepicfin.extrabiomes.worldgen.ModConfigureFeatures;

public class MysticTreeGrower extends ModTreeGrower {
    @Override
    protected ResourceKey<ConfiguredFeature<?, ?>> treeKey(RandomSource random) {
        return ModConfigureFeatures.MYSTIC_SAPLING_KEY;
    }
}
