package net.winepicfin.extrabiomes.worldgen.features.undergroundjungle;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.VegetationPatchFeature;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.placement.CaveSurface;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Predicate;

// Places exactly what vegetation_patch places with fewer block reads; GrassFloorPatchFeatureTest holds it to that.
public class GrassFloorPatchFeature extends VegetationPatchFeature {
    public static final MapCodec<GrassFloorPatchFeature> CODEC = makeCodec(GrassFloorPatchFeature::new);

    public GrassFloorPatchFeature(HolderSet<Block> replaceable, Holder<BlockStateProvider> groundState, Holder<PlacedFeature> vegetationFeature,
                                  CaveSurface surface, IntProvider depth, float extraBottomBlockChance, int verticalRange,
                                  float vegetationChance, IntProvider xzRadius, float extraEdgeColumnChance) {
        super(replaceable, groundState, vegetationFeature, surface, depth, extraBottomBlockChance, verticalRange,
                vegetationChance, xzRadius, extraEdgeColumnChance);
    }

    @Override
    public MapCodec<GrassFloorPatchFeature> codec() {
        return CODEC;
    }

    @Override
    protected Set<BlockPos> placeGroundPatch(WorldGenLevel level, RandomSource random, BlockPos origin,
                                             Predicate<BlockState> replaceable, int xRadius, int zRadius) {
        if (!canHaveFloor(level, origin, xRadius, zRadius)) {
            skipEdgeRolls(random, xRadius, zRadius);
            return new HashSet<>();
        }
        return scanColumns(level, random, origin, replaceable, xRadius, zRadius);
    }

    // Vanilla rolls once per edge column whatever the terrain, so skipping the scan must still roll.
    private void skipEdgeRolls(RandomSource random, int xRadius, int zRadius) {
        if (extraEdgeColumnChance != 0.0F) {
            for (int edge = 4 * (xRadius + zRadius - 1); edge > 0; edge--) {
                random.nextFloat();
            }
        }
    }

    private boolean canHaveFloor(WorldGenLevel level, BlockPos origin, int xRadius, int zRadius) {
        int bottom = origin.getY() - verticalRange - 1;
        int top = origin.getY() + verticalRange + 1;
        boolean anyAir = bottom < level.getMinY() || top > level.getMaxY();
        boolean anyBlock = false;
        for (int x = origin.getX() - xRadius >> 4; x <= origin.getX() + xRadius >> 4; x++) {
            for (int z = origin.getZ() - zRadius >> 4; z <= origin.getZ() + zRadius >> 4; z++) {
                ChunkAccess chunk = level.getChunk(x, z);
                LevelChunkSection[] sections = chunk.getSections();
                int first = level.getSectionIndex(Math.max(bottom, level.getMinY()));
                int last = level.getSectionIndex(Math.min(top, level.getMaxY()));
                for (int i = first; i <= last; i++) {
                    anyBlock |= !sections[i].hasOnlyAir();
                    anyAir = anyAir || sections[i].maybeHas(BlockState::isAir);
                    if (anyAir && anyBlock) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private Set<BlockPos> scanColumns(WorldGenLevel level, RandomSource random, BlockPos origin,
                                      Predicate<BlockState> replaceable, int xRadius, int zRadius) {
        BlockPos.MutableBlockPos pos = origin.mutable();
        BlockPos.MutableBlockPos belowPos = pos.mutable();
        Direction inwards = surface.getDirection();
        Set<BlockPos> patch = new HashSet<>();
        for (int dx = -xRadius; dx <= xRadius; dx++) {
            boolean xEdge = dx == -xRadius || dx == xRadius;
            for (int dz = -zRadius; dz <= zRadius; dz++) {
                boolean zEdge = dz == -zRadius || dz == zRadius;
                if (xEdge && zEdge || (xEdge || zEdge)
                        && (extraEdgeColumnChance == 0.0F || random.nextFloat() > extraEdgeColumnChance)) {
                    continue;
                }
                pos.setWithOffset(origin, dx, 0, dz);
                ChunkAccess chunk = level.getChunk(pos.getX() >> 4, pos.getZ() >> 4);
                if (isOpenSky(level, chunk, pos)) {
                    continue;
                }
                BlockState floor = findFloor(chunk, pos, inwards);
                if (floor != null && floor.isFaceSturdy(level, belowPos.setWithOffset(pos, inwards), inwards.getOpposite())) {
                    int thickness = depth.sample(random)
                            + (extraBottomBlockChance > 0.0F && random.nextFloat() < extraBottomBlockChance ? 1 : 0);
                    BlockPos groundPos = belowPos.immutable();
                    if (coverGround(level, replaceable, random, belowPos, thickness)) {
                        patch.add(groundPos);
                    }
                }
            }
        }
        return patch;
    }

    // One heightmap read instead of a column of air reads; only worth asking above sea level.
    private boolean isOpenSky(WorldGenLevel level, ChunkAccess chunk, BlockPos column) {
        return column.getY() >= level.getSeaLevel()
                && chunk.getHeight(Heightmap.Types.WORLD_SURFACE, column.getX(), column.getZ()) < column.getY() - verticalRange - 1;
    }

    /** Moves pos where vanilla's two searches end; returns the block under it, or null if pos is not air. */
    private BlockState findFloor(ChunkAccess chunk, BlockPos.MutableBlockPos pos, Direction inwards) {
        BlockState state = chunk.getBlockState(pos);
        if (state.isAir()) {
            for (int i = 0; i < verticalRange; i++) {
                state = chunk.getBlockState(pos.move(inwards));
                if (!state.isAir()) {
                    pos.move(inwards.getOpposite());
                    return state;
                }
            }
            return chunk.getBlockState(pos.relative(inwards));
        }
        for (int i = 0; i < verticalRange; i++) {
            BlockState next = chunk.getBlockState(pos.move(inwards.getOpposite()));
            if (next.isAir()) {
                return state;
            }
            state = next;
        }
        return null;
    }

    private boolean coverGround(WorldGenLevel level, Predicate<BlockState> replaceable, RandomSource random,
                                BlockPos.MutableBlockPos belowPos, int thickness) {
        for (int i = 0; i < thickness; i++) {
            BlockState stateToPlace = groundState.value().getState(level, random, belowPos);
            BlockState belowState = level.getBlockState(belowPos);
            if (!stateToPlace.is(belowState.getBlock())) {
                if (!replaceable.test(belowState)) {
                    return i != 0;
                }
                level.setBlock(belowPos, stateToPlace, 2);
                belowPos.move(surface.getDirection());
            }
        }
        return true;
    }
}
