package net.winepicfin.extrabiomes.worldgen.features.future;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Builds a {@link CircuitPlan} on the Future Desert's white concrete ground: traces are inlaid following the dunes'
 * height, while each chip stands level, one block proud of the ground, on copper pads.
 */
public class CircuitBoardFeature extends Feature<NoneFeatureConfiguration> {
    // Must match the Future Desert surface rule's top blocks; anything else (water, structures, other biomes) is left alone.
    private static final Set<Block> BOARD_BLOCKS = Set.of(Blocks.CONCRETE_POWDER.white(), Blocks.CONCRETE.white());
    private static final float GLOWING_PAD_CHANCE = 0.5F;
    private static final List<Block> CORE_BLOCKS = List.of(Blocks.REDSTONE_BLOCK, Blocks.GOLD_BLOCK, Blocks.HONEY_BLOCK,
            Blocks.GLOWSTONE, Blocks.SEA_LANTERN, Blocks.SLIME_BLOCK);

    public CircuitBoardFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        CircuitPlan plan = CircuitPlan.plan(random);
        Optional<List<Map<CircuitPlan.Cell, BlockPos>>> chipSites = findChipSites(level, origin, plan);
        if (chipSites.isEmpty()) return false;

        inlayTraces(level, random, origin, plan);
        Map<CircuitPlan.Cell, BlockState> cores = chooseCores(random, plan);
        chipSites.get().forEach(site -> raiseChip(level, plan, cores, site));
        return true;
    }

    // All or nothing, so no trace is ever wired to a missing chip.
    private static Optional<List<Map<CircuitPlan.Cell, BlockPos>>> findChipSites(WorldGenLevel level, BlockPos origin, CircuitPlan plan) {
        List<Map<CircuitPlan.Cell, BlockPos>> sites = new ArrayList<>();
        for (List<CircuitPlan.Cell> chip : plan.chips()) {
            Optional<Map<CircuitPlan.Cell, BlockPos>> site = findChipSite(level, origin, chip);
            if (site.isEmpty()) return Optional.empty();
            sites.add(site.get());
        }
        return Optional.of(sites);
    }

    private static Optional<Map<CircuitPlan.Cell, BlockPos>> findChipSite(WorldGenLevel level, BlockPos origin, List<CircuitPlan.Cell> chip) {
        Map<CircuitPlan.Cell, BlockPos> chipGround = new LinkedHashMap<>();
        for (CircuitPlan.Cell cell : chip) {
            BlockPos ground = surfaceAt(level, origin, cell);
            // An occupied space above means another circuit's chip is already standing here.
            if (!isBoard(level.getBlockState(ground)) || !level.isEmptyBlock(ground.above())) return Optional.empty();
            chipGround.put(cell, ground);
        }
        return Optional.of(chipGround);
    }

    private static void inlayTraces(WorldGenLevel level, RandomSource random, BlockPos origin, CircuitPlan plan) {
        plan.parts().forEach((cell, part) -> {
            if (part.isPartOfChip()) return;
            BlockPos ground = surfaceAt(level, origin, cell);
            if (isBoard(level.getBlockState(ground))) level.setBlock(ground, inlayFor(part, random), 2);
        });
    }

    private static boolean isBoard(BlockState state) {
        return BOARD_BLOCKS.contains(state.getBlock());
    }

    private static BlockPos surfaceAt(WorldGenLevel level, BlockPos origin, CircuitPlan.Cell cell) {
        return level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE_WG, origin.offset(cell.dx(), 0, cell.dz())).below();
    }

    private static void raiseChip(WorldGenLevel level, CircuitPlan plan, Map<CircuitPlan.Cell, BlockState> cores,
                                  Map<CircuitPlan.Cell, BlockPos> chipGround) {
        int deckY = chipGround.values().stream().mapToInt(BlockPos::getY).max().orElseThrow();

        chipGround.forEach((cell, ground) -> {
            CircuitPlan.Part part = plan.parts().get(cell);
            BlockState footing = part == CircuitPlan.Part.PIN
                    ? Blocks.COPPER_BLOCK.waxed().unaffected().defaultBlockState()
                    : level.getBlockState(ground);
            // Filled down to the ground so the chip never floats where the dunes dip beneath it.
            for (int y = ground.getY(); y <= deckY; y++) {
                level.setBlock(ground.atY(y), footing, 2);
            }
            BlockState raised = switch (part) {
                case HOUSING -> Blocks.POLISHED_DEEPSLATE.defaultBlockState();
                case CORE -> cores.get(cell);
                case PIN -> Blocks.QUARTZ_STAIRS.defaultBlockState()
                        .setValue(StairBlock.FACING, plan.pinHeading(cell).getOpposite());
                case TRACE, PAD -> throw new IllegalStateException(part + " is not part of the chip");
            };
            level.setBlock(ground.atY(deckY + 1), raised, 2);
        });
    }

    private static Map<CircuitPlan.Cell, BlockState> chooseCores(RandomSource random, CircuitPlan plan) {
        Map<CircuitPlan.Cell, BlockState> cores = new HashMap<>();
        for (List<CircuitPlan.Cell> row : plan.coreRows()) {
            BlockState block = Util.getRandom(CORE_BLOCKS, random).defaultBlockState();
            row.forEach(cell -> cores.put(cell, block));
        }
        return cores;
    }

    private static BlockState inlayFor(CircuitPlan.Part part, RandomSource random) {
        if (part == CircuitPlan.Part.TRACE) return Blocks.CUT_COPPER.waxed().unaffected().defaultBlockState();
        return random.nextFloat() < GLOWING_PAD_CHANCE
                ? Blocks.SEA_LANTERN.defaultBlockState()
                : Blocks.COPPER_BLOCK.waxed().unaffected().defaultBlockState();
    }
}
