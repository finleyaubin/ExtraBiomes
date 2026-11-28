package net.winepicfin.extrabiomes.worldgen.features.future;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.Map;

/** Inlays a {@link CircuitPlan} into the Future Desert's concrete-powder ground, following the dunes' height. */
public class CircuitBoardFeature extends Feature<NoneFeatureConfiguration> {
    // Must match the Future Desert surface rule's top block; anything else (water, structures, other biomes) is left alone.
    private static final Block BOARD = Blocks.CONCRETE_POWDER.white();
    private static final float GLOWING_PAD_CHANCE = 0.5F;

    public CircuitBoardFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        boolean inlaidAny = false;
        for (Map.Entry<CircuitPlan.Cell, CircuitPlan.Part> entry : CircuitPlan.plan(random).parts().entrySet()) {
            CircuitPlan.Cell cell = entry.getKey();
            BlockPos ground = level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE_WG, origin.offset(cell.dx(), 0, cell.dz())).below();
            if (!level.getBlockState(ground).is(BOARD)) continue;

            level.setBlock(ground, blockFor(entry.getValue(), random), 2);
            inlaidAny = true;
        }
        return inlaidAny;
    }

    private static BlockState blockFor(CircuitPlan.Part part, RandomSource random) {
        return switch (part) {
            case CHIP -> Blocks.CONCRETE.black().defaultBlockState();
            case PIN -> Blocks.CONCRETE.lightGray().defaultBlockState();
            case TRACE -> Blocks.CUT_COPPER.waxed().unaffected().defaultBlockState();
            case PAD -> random.nextFloat() < GLOWING_PAD_CHANCE
                    ? Blocks.SEA_LANTERN.defaultBlockState()
                    : Blocks.COPPER_BLOCK.waxed().unaffected().defaultBlockState();
        };
    }
}
