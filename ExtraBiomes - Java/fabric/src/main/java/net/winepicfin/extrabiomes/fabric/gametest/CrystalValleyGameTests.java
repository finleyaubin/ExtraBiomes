package net.winepicfin.extrabiomes.fabric.gametest;

import net.minecraft.core.Registry;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.winepicfin.extrabiomes.gametest.shared.GameTestAssertions;
import net.winepicfin.extrabiomes.ExtraBiomes;
import org.slf4j.Logger;
import terrablender.util.LevelUtils;

// The Fabric GameTestServer runs a flat world, so worldgen checks rebuild the real overworld generator themselves.
public class CrystalValleyGameTests {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int SEARCH_RADIUS_BLOCKS = 15_000;
    // Plots sit far from the test structure, whose 5x5x5 template could not contain a crystal.
    private static final int PLOT_Y = 120;
    private static final int GROUND_DEPTH = 6;
    private static final int PLOTS = 8;
    private static final int OBELISK_HEIGHT = 74;
    private static final int PLOT_REACH = 14;
    private static final int PLOT_SPACING = 32;

    @GameTest(template = ExtraBiomes.MOD_ID + ":empty", timeoutTicks = 60000)
    public static void crystalValleyAppearsInOverworldGeneration(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        RegistryAccess registryAccess = level.registryAccess();
        long seed = level.getSeed();

        LevelStem overworld = WorldPresets.getNormalOverworld(registryAccess);
        NoiseBasedChunkGenerator generator = (NoiseBasedChunkGenerator) overworld.generator();
        LevelUtils.initializeBiomes(registryAccess, overworld.typeHolder(), LevelStem.OVERWORLD, generator, seed);

        BiomeSource biomeSource = generator.getBiomeSource();
        RandomState randomState = RandomState.create(generator.generatorSettings().value(), registryAccess.registryOrThrow(Registry.NOISE_REGISTRY), seed);
        BlockPos origin = new BlockPos(0, 80, 0);

        Pair<BlockPos, Holder<Biome>> found = biomeSource.findClosestBiome3d(origin, SEARCH_RADIUS_BLOCKS, 32, 128,
                holder -> holder.unwrapKey().map(key -> key.location().equals(new ResourceLocation(ExtraBiomes.MOD_ID, "crystal_valley"))).orElse(false),
                randomState.sampler(), level);

        if (found == null) {
            LOGGER.error("[CrystalValleyGameTests] crystal_valley: NOT FOUND within {} blocks", SEARCH_RADIUS_BLOCKS);
        } else {
            LOGGER.info("[CrystalValleyGameTests] crystal_valley: found");
        }
        GameTestAssertions.assertTrue(helper, found != null, "crystal_valley did not generate within " + SEARCH_RADIUS_BLOCKS + " blocks of the origin");
        helper.succeed();
    }

    @GameTest(template = ExtraBiomes.MOD_ID + ":empty")
    public static void giantCrystalsTowerOverTheValleyFloor(GameTestHelper helper) {
        int tallest = growTallest(helper.getLevel(), "crystal_spire", new BlockPos(300_000, PLOT_Y, 300_000));
        GameTestAssertions.assertTrue(helper, tallest >= 12, "tallest crystal_spire of " + PLOTS + " plots is only " + tallest + " blocks");
        helper.succeed();
    }

    @GameTest(template = ExtraBiomes.MOD_ID + ":empty")
    public static void outcropsGrowOnTheGround(GameTestHelper helper) {
        int tallest = growTallest(helper.getLevel(), "crystal_outcrop", new BlockPos(320_000, PLOT_Y, 320_000));
        GameTestAssertions.assertTrue(helper, tallest >= 2 && tallest <= 9, "tallest crystal_outcrop of " + PLOTS + " plots is " + tallest + " blocks");
        helper.succeed();
    }

    @GameTest(template = ExtraBiomes.MOD_ID + ":empty")
    public static void obelisksStandOnTheGround(GameTestHelper helper) {
        int tallest = growTallest(helper.getLevel(), "crystal_valley_obelisk", new BlockPos(340_000, PLOT_Y, 340_000));
        GameTestAssertions.assertTrue(helper, tallest == OBELISK_HEIGHT, "obelisk stands " + tallest + " blocks above the ground, not " + OBELISK_HEIGHT);
        helper.succeed();
    }

    private static int growTallest(ServerLevel level, String featureName, BlockPos origin) {
        ConfiguredFeature<?, ?> feature = level.registryAccess().registryOrThrow(Registry.CONFIGURED_FEATURE_REGISTRY)
                .getHolderOrThrow(ResourceKey.create(Registry.CONFIGURED_FEATURE_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, featureName))).value();
        int tallest = 0;
        for (int seed = 0; seed < PLOTS; seed++) {
            BlockPos plot = origin.offset(seed * PLOT_SPACING, 0, 0);
            layGround(level, plot);
            feature.place(level, level.getChunkSource().getGenerator(), RandomSource.create(seed), plot);
            tallest = Math.max(tallest, heightAbove(level, plot));
        }
        return tallest;
    }

    private static void layGround(ServerLevel level, BlockPos origin) {
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-PLOT_REACH, -GROUND_DEPTH, -PLOT_REACH), origin.offset(PLOT_REACH, -1, PLOT_REACH))) {
            level.setBlock(pos, Blocks.GRASS_BLOCK.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    private static int heightAbove(ServerLevel level, BlockPos origin) {
        int height = 0;
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-PLOT_REACH, 0, -PLOT_REACH), origin.offset(PLOT_REACH, OBELISK_HEIGHT + 5, PLOT_REACH))) {
            if (!level.getBlockState(pos).isAir()) {
                height = Math.max(height, pos.getY() - origin.getY() + 1);
            }
        }
        return height;
    }
}
