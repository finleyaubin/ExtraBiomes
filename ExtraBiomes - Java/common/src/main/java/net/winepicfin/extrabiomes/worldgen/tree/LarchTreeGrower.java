package net.winepicfin.extrabiomes.worldgen.tree;

import net.minecraft.resources.ResourceKey;
import java.util.Random;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.winepicfin.extrabiomes.worldgen.ModConfigureFeatures;

public class LarchTreeGrower extends ModTreeGrower {
    @Override
    protected ResourceKey<ConfiguredFeature<?, ?>> treeKey(Random random) {
        return ModConfigureFeatures.LARCH_KEY;
    }
}
