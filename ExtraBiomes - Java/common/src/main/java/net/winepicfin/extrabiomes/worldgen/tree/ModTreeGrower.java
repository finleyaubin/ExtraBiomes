package net.winepicfin.extrabiomes.worldgen.tree;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import java.util.Random;
import net.minecraft.world.level.block.grower.AbstractTreeGrower;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

public abstract class ModTreeGrower extends AbstractTreeGrower {
    private Registry<ConfiguredFeature<?, ?>> features;

    protected abstract ResourceKey<ConfiguredFeature<?, ?>> treeKey(Random random);

    @Override
    public boolean growTree(ServerLevel level, ChunkGenerator generator, BlockPos pos, BlockState state, Random random) {
        features = level.registryAccess().registryOrThrow(Registry.CONFIGURED_FEATURE_REGISTRY);
        return super.growTree(level, generator, pos, state, random);
    }

    @Override
    protected Holder<ConfiguredFeature<?, ?>> getConfiguredFeature(Random random, boolean hasFlowers) {
        return features.getHolderOrThrow(treeKey(random));
    }
}
