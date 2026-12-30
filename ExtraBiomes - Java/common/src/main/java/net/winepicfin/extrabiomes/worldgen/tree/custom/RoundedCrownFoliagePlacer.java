package net.winepicfin.extrabiomes.worldgen.tree.custom;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;

import java.util.HashSet;
import java.util.Set;
import java.util.function.BiConsumer;

/** The crown shape of 1.20's cherry foliage placer, which does not exist in 1.19.2. */
public class RoundedCrownFoliagePlacer extends FoliagePlacer {
    public static final Codec<RoundedCrownFoliagePlacer> CODEC = RecordCodecBuilder.create(instance ->
            foliagePlacerParts(instance).and(instance.group(
                    IntProvider.codec(4, 16).fieldOf("height").forGetter(placer -> placer.height),
                    Codec.floatRange(0, 1).fieldOf("wide_bottom_layer_hole_chance").forGetter(placer -> placer.wideBottomLayerHoleChance),
                    Codec.floatRange(0, 1).fieldOf("corner_hole_chance").forGetter(placer -> placer.cornerHoleChance),
                    Codec.floatRange(0, 1).fieldOf("hanging_leaves_chance").forGetter(placer -> placer.hangingLeavesChance),
                    Codec.floatRange(0, 1).fieldOf("hanging_leaves_extension_chance").forGetter(placer -> placer.hangingLeavesExtensionChance)
            )).apply(instance, RoundedCrownFoliagePlacer::new));

    private static final int MAX_HANGING_DISTANCE = 7;

    private final IntProvider height;
    private final float wideBottomLayerHoleChance;
    private final float cornerHoleChance;
    private final float hangingLeavesChance;
    private final float hangingLeavesExtensionChance;

    public RoundedCrownFoliagePlacer(IntProvider radius, IntProvider offset, IntProvider height, float wideBottomLayerHoleChance,
                                     float cornerHoleChance, float hangingLeavesChance, float hangingLeavesExtensionChance) {
        super(radius, offset);
        this.height = height;
        this.wideBottomLayerHoleChance = wideBottomLayerHoleChance;
        this.cornerHoleChance = cornerHoleChance;
        this.hangingLeavesChance = hangingLeavesChance;
        this.hangingLeavesExtensionChance = hangingLeavesExtensionChance;
    }

    @Override
    protected FoliagePlacerType<?> type() {
        return ModFoliagePlacerTypes.ROUNDED_CROWN_FOLIAGE_PLACER.get();
    }

    @Override
    protected void createFoliage(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> foliageSetter, RandomSource random, TreeConfiguration config, int treeHeight, FoliageAttachment attachment, int foliageHeight, int leafRadius, int offset) {
        boolean doubleTrunk = attachment.doubleTrunk();
        BlockPos base = attachment.pos().above(offset);
        int radius = leafRadius + attachment.radiusOffset() - 1;
        Set<BlockPos> placed = new HashSet<>();
        BiConsumer<BlockPos, BlockState> trackingSetter = (pos, state) -> {
            placed.add(pos.immutable());
            foliageSetter.accept(pos, state);
        };

        placeLeavesRow(level, trackingSetter, random, config, base, radius - 2, foliageHeight - 3, doubleTrunk);
        placeLeavesRow(level, trackingSetter, random, config, base, radius - 1, foliageHeight - 4, doubleTrunk);
        for (int y = foliageHeight - 5; y >= 0; y--) {
            placeLeavesRow(level, trackingSetter, random, config, base, radius, y, doubleTrunk);
        }
        placeHangingRow(level, trackingSetter, placed, random, config, base, radius, -1, doubleTrunk);
        placeHangingRow(level, trackingSetter, placed, random, config, base, radius - 1, -2, doubleTrunk);
    }

    private void placeHangingRow(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> foliageSetter, Set<BlockPos> placed, RandomSource random, TreeConfiguration config, BlockPos base, int radius, int y, boolean doubleTrunk) {
        placeLeavesRow(level, foliageSetter, random, config, base, radius, y, doubleTrunk);

        int trunkWidening = doubleTrunk ? 1 : 0;
        BlockPos origin = base.below();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (Direction edge : Direction.Plane.HORIZONTAL) {
            Direction outward = edge.getClockWise();
            int reach = outward.getAxisDirection() == Direction.AxisDirection.POSITIVE ? radius + trunkWidening : radius;
            cursor.setWithOffset(base, 0, y - 1, 0).move(outward, reach).move(edge, -radius);

            for (int step = -radius; step < radius + trunkWidening; step++) {
                if (placed.contains(cursor.above())
                        && tryHangLeaf(level, foliageSetter, random, config, hangingLeavesChance, origin, cursor)) {
                    tryHangLeaf(level, foliageSetter, random, config, hangingLeavesExtensionChance, origin, cursor.below());
                }
                cursor.move(edge);
            }
        }
    }

    private static boolean tryHangLeaf(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> foliageSetter, RandomSource random, TreeConfiguration config, float chance, BlockPos origin, BlockPos pos) {
        if (pos.distManhattan(origin) >= MAX_HANGING_DISTANCE || random.nextFloat() > chance) return false;
        boolean[] leafPlaced = {false};
        tryPlaceLeaf(level, (leafPos, state) -> {
            leafPlaced[0] = true;
            foliageSetter.accept(leafPos, state);
        }, random, config, pos);
        return leafPlaced[0];
    }

    @Override
    public int foliageHeight(RandomSource random, int treeHeight, TreeConfiguration config) {
        return this.height.sample(random);
    }

    @Override
    protected boolean shouldSkipLocation(RandomSource random, int dx, int y, int dz, int currentRadius, boolean doubleTrunk) {
        if (y == -1 && (dx == currentRadius || dz == currentRadius) && random.nextFloat() < wideBottomLayerHoleChance) {
            return true;
        }
        boolean corner = dx == currentRadius && dz == currentRadius;
        if (currentRadius > 2) {
            return corner || (dx + dz > currentRadius * 2 - 2 && random.nextFloat() < cornerHoleChance);
        }
        return corner && random.nextFloat() < cornerHoleChance;
    }
}
