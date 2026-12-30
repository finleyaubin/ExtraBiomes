package net.winepicfin.extrabiomes.fabric.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.winepicfin.extrabiomes.ExtraBiomes;
import net.winepicfin.extrabiomes.block.ModBlocks;
import net.winepicfin.extrabiomes.worldgen.features.tropical.TropicalIslandFeatures;
import net.winepicfin.extrabiomes.worldgen.tree.PalmTreeGrower;

public class PalmSaplingGameTests {
    private static final int GROWTHS = 60;
    private static final int REACH = 10;
    private static final int HEIGHT = 20;
    private static final int HEIGHT_ABOVE_TEST = 60;
    private static final int WALL_DISTANCE = 2;
    // The older bushy palms top out at 13.
    private static final int COCONUT_PALM_HEIGHT = 14;

    @GameTest(template = ExtraBiomes.MOD_ID + ":empty")
    public static void saplingGrowsCoconutPalms(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos sapling = helper.absolutePos(BlockPos.ZERO).above(HEIGHT_ABOVE_TEST);
        // One source throughout: neighbouring small seeds all start with nearly the same roll.
        RandomSource random = RandomSource.create(0);
        int coconutPalms = 0;
        for (int growth = 0; growth < GROWTHS; growth++) {
            clearPlot(level, sapling);
            BlockState planted = ModBlocks.PALM_SAPLING.get().defaultBlockState();
            level.setBlock(sapling, planted, Block.UPDATE_CLIENTS);
            boolean grew = PalmTreeGrower.GROWER.growTree(level, level.getChunkSource().getGenerator(), sapling, planted, random);
            if (!grew || !level.getBlockState(sapling).is(ModBlocks.PALM_LOG.get())) {
                throw new IllegalStateException("The palm sapling did not grow in growth " + growth);
            }
            if (tallestLog(level, sapling) >= COCONUT_PALM_HEIGHT) coconutPalms++;
        }
        clearPlot(level, sapling);
        if (coconutPalms == 0) throw new IllegalStateException("No coconut palm in " + GROWTHS + " growths");
        helper.succeed();
    }

    @GameTest(template = ExtraBiomes.MOD_ID + ":empty")
    public static void coconutPalmLeavesBuildingsAlone(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos foot = helper.absolutePos(BlockPos.ZERO).above(HEIGHT_ABOVE_TEST);
        RandomSource random = RandomSource.create(0);
        var palm = level.registryAccess().lookupOrThrow(Registries.CONFIGURED_FEATURE).getValueOrThrow(TropicalIslandFeatures.COCONUT_PALM_KEY);
        for (int growth = 0; growth < GROWTHS; growth++) {
            clearPlot(level, foot);
            for (BlockPos pos : wall(foot)) level.setBlock(pos, Blocks.BRICKS.defaultBlockState(), Block.UPDATE_CLIENTS);
            palm.place(level, level.getChunkSource().getGenerator(), random, foot);
            for (BlockPos pos : wall(foot)) {
                if (!level.getBlockState(pos).is(Blocks.BRICKS)) {
                    throw new IllegalStateException("The palm grew through a wall at " + pos.subtract(foot) + " in growth " + growth);
                }
            }
        }
        clearPlot(level, foot);
        helper.succeed();
    }

    private static Iterable<BlockPos> wall(BlockPos foot) {
        return BlockPos.betweenClosed(foot.offset(WALL_DISTANCE, 0, -REACH), foot.offset(WALL_DISTANCE, HEIGHT, REACH));
    }

    private static int tallestLog(ServerLevel level, BlockPos foot) {
        int tallest = 0;
        for (BlockPos pos : BlockPos.betweenClosed(foot.offset(-REACH, 0, -REACH), foot.offset(REACH, HEIGHT, REACH))) {
            if (level.getBlockState(pos).is(ModBlocks.PALM_LOG.get())) tallest = Math.max(tallest, pos.getY() - foot.getY());
        }
        return tallest;
    }

    private static void clearPlot(ServerLevel level, BlockPos foot) {
        for (BlockPos pos : BlockPos.betweenClosed(foot.offset(-REACH, -1, -REACH), foot.offset(REACH, HEIGHT, REACH))) {
            Block block = pos.getY() < foot.getY() ? Blocks.SAND : Blocks.AIR;
            level.setBlock(pos, block.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }
}
