package net.winepicfin.extrabiomes.worldgen.tree;

import net.minecraft.resources.ResourceKey;
import java.util.Random;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.winepicfin.extrabiomes.worldgen.features.palm.PalmTreeFeatures;
import net.winepicfin.extrabiomes.worldgen.features.tropical.TropicalIslandFeatures;

public class PalmTreeGrower extends ModTreeGrower {
    @Override
    protected ResourceKey<ConfiguredFeature<?, ?>> treeKey(Random random) {
        return random.nextBoolean() ? TropicalIslandFeatures.COCONUT_PALM_KEY : PalmTreeFeatures.SELECT_PALM_KEY;
    }
}
