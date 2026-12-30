package net.winepicfin.extrabiomes.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

public class ModMushroomBlock extends MushroomBlock {
    private final ResourceKey<ConfiguredFeature<?, ?>> hugeFeature;

    public ModMushroomBlock(Properties properties, ResourceKey<ConfiguredFeature<?, ?>> hugeFeature) {
        // The vanilla supplier can't see JSON-loaded features; growMushroom below replaces its only use.
        super(properties, null);
        this.hugeFeature = hugeFeature;
    }

    @Override
    public boolean growMushroom(ServerLevel level, BlockPos pos, BlockState state, RandomSource random) {
        ConfiguredFeature<?, ?> feature = level.registryAccess()
                .registryOrThrow(Registry.CONFIGURED_FEATURE_REGISTRY).getOrThrow(hugeFeature);
        level.removeBlock(pos, false);
        if (feature.place(level, level.getChunkSource().getGenerator(), random, pos)) {
            return true;
        }
        level.setBlock(pos, state, 3);
        return false;
    }
}
