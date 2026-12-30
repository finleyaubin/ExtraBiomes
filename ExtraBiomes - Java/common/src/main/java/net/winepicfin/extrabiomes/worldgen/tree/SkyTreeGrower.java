package net.winepicfin.extrabiomes.worldgen.tree;

import net.minecraft.resources.ResourceKey;
import java.util.Random;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.winepicfin.extrabiomes.worldgen.ModConfigureFeatures;

public class SkyTreeGrower extends ModTreeGrower {
    @Override
    protected ResourceKey<ConfiguredFeature<?, ?>> treeKey(Random random) {
        return ModConfigureFeatures.SKY_KEY;
    }
}
