package net.winepicfin.extrabiomes.worldgen.features.crystalvalley;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

final class CrystalValleyGround {
    static final int ROOT_DEPTH = 4;

    private CrystalValleyGround() {
    }

    static boolean canRootAt(WorldGenLevel level, BlockPos origin, int reach) {
        return level.getBlockState(origin).isAir() && isRootable(level, origin.below())
                && Direction.Plane.HORIZONTAL.stream().allMatch(side -> isRootable(level, origin.relative(side, reach).below(ROOT_DEPTH)));
    }

    // Structures of the same step are already standing, so only natural ground and open space give way.
    static boolean canGrowInto(WorldGenLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.isAir() || state.canBeReplaced() || isGround(state);
    }

    // Kept out of isGround so crystals can't replace the obelisks' amethyst lettering.
    private static boolean isRootable(WorldGenLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return isGround(state) || state.is(Blocks.AMETHYST_BLOCK);
    }

    static boolean isGround(WorldGenLevel level, BlockPos pos) {
        return isGround(level.getBlockState(pos));
    }

    private static boolean isGround(BlockState state) {
        return state.is(BlockTags.SUBSTRATE_OVERWORLD) || state.is(BlockTags.BASE_STONE_OVERWORLD) || state.is(Blocks.CALCITE) || state.is(Blocks.SMOOTH_BASALT);
    }
}
