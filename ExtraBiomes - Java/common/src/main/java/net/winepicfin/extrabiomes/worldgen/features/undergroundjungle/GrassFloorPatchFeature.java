package net.winepicfin.extrabiomes.worldgen.features.undergroundjungle;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.VegetationPatchFeature;
import net.minecraft.world.level.levelgen.feature.configurations.VegetationPatchConfiguration;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Predicate;

// Places exactly what vegetation_patch places with fewer block reads; GrassFloorPatchFeatureTest holds it to that.
public class GrassFloorPatchFeature extends VegetationPatchFeature {
    public GrassFloorPatchFeature(Codec<VegetationPatchConfiguration> codec) {
        super(codec);
    }

    @Override
    protected Set<BlockPos> placeGroundPatch(WorldGenLevel level, VegetationPatchConfiguration config, RandomSource random, BlockPos origin,
                                             Predicate<BlockState> replaceable, int xRadius, int zRadius) {
        if (!canHaveFloor(level, config, origin, xRadius, zRadius)) {
            skipEdgeRolls(config, random, xRadius, zRadius);
            return new HashSet<>();
        }
        return scanColumns(level, config, random, origin, replaceable, xRadius, zRadius);
    }

    // Vanilla rolls once per edge column whatever the terrain, so skipping the scan must still roll.
    private void skipEdgeRolls(VegetationPatchConfiguration config, RandomSource random, int xRadius, int zRadius) {
        if (config.extraEdgeColumnChance != 0.0F) {
            for (int edge = 4 * (xRadius + zRadius - 1); edge > 0; edge--) {
                random.nextFloat();
            }
        }
    }

    private boolean canHaveFloor(WorldGenLevel level, VegetationPatchConfiguration config, BlockPos origin, int xRadius, int zRadius) {
        int bottom = origin.getY() - config.verticalRange - 1;
        int top = origin.getY() + config.verticalRange + 1;
        boolean anyAir = bottom < level.getMinBuildHeight() || top >= level.getMaxBuildHeight();
        boolean anyBlock = false;
        for (int x = origin.getX() - xRadius >> 4; x <= origin.getX() + xRadius >> 4; x++) {
            for (int z = origin.getZ() - zRadius >> 4; z <= origin.getZ() + zRadius >> 4; z++) {
                ChunkAccess chunk = level.getChunk(x, z);
                LevelChunkSection[] sections = chunk.getSections();
                int first = level.getSectionIndex(Math.max(bottom, level.getMinBuildHeight()));
                int last = level.getSectionIndex(Math.min(top, level.getMaxBuildHeight() - 1));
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

    private Set<BlockPos> scanColumns(WorldGenLevel level, VegetationPatchConfiguration config, RandomSource random, BlockPos origin,
                                      Predicate<BlockState> replaceable, int xRadius, int zRadius) {
        BlockPos.MutableBlockPos pos = origin.mutable();
        BlockPos.MutableBlockPos belowPos = pos.mutable();
        Direction inwards = config.surface.getDirection();
        Set<BlockPos> patch = new HashSet<>();
        for (int dx = -xRadius; dx <= xRadius; dx++) {
            boolean xEdge = dx == -xRadius || dx == xRadius;
            for (int dz = -zRadius; dz <= zRadius; dz++) {
                boolean zEdge = dz == -zRadius || dz == zRadius;
                if (xEdge && zEdge || (xEdge || zEdge)
                        && (config.extraEdgeColumnChance == 0.0F || random.nextFloat() > config.extraEdgeColumnChance)) {
                    continue;
                }
                pos.setWithOffset(origin, dx, 0, dz);
                ChunkAccess chunk = level.getChunk(pos.getX() >> 4, pos.getZ() >> 4);
                if (isOpenSky(level, config, chunk, pos)) {
                    continue;
                }
                BlockState floor = findFloor(config, chunk, pos, inwards);
                if (floor != null && floor.isFaceSturdy(level, belowPos.setWithOffset(pos, inwards), inwards.getOpposite())) {
                    int thickness = config.depth.sample(random)
                            + (config.extraBottomBlockChance > 0.0F && random.nextFloat() < config.extraBottomBlockChance ? 1 : 0);
                    BlockPos groundPos = belowPos.immutable();
                    if (coverGround(level, config, replaceable, random, belowPos, thickness)) {
                        patch.add(groundPos);
                    }
                }
            }
        }
        return patch;
    }

    // One heightmap read instead of a column of air reads; only worth asking above sea level.
    private boolean isOpenSky(WorldGenLevel level, VegetationPatchConfiguration config, ChunkAccess chunk, BlockPos column) {
        return column.getY() >= level.getSeaLevel()
                && chunk.getHeight(Heightmap.Types.WORLD_SURFACE, column.getX(), column.getZ()) < column.getY() - config.verticalRange - 1;
    }

    /** Moves pos where vanilla's two searches end; returns the block under it, or null if pos is not air. */
    private BlockState findFloor(VegetationPatchConfiguration config, ChunkAccess chunk, BlockPos.MutableBlockPos pos, Direction inwards) {
        BlockState state = chunk.getBlockState(pos);
        if (state.isAir()) {
            for (int i = 0; i < config.verticalRange; i++) {
                state = chunk.getBlockState(pos.move(inwards));
                if (!state.isAir()) {
                    pos.move(inwards.getOpposite());
                    return state;
                }
            }
            return chunk.getBlockState(pos.relative(inwards));
        }
        for (int i = 0; i < config.verticalRange; i++) {
            BlockState next = chunk.getBlockState(pos.move(inwards.getOpposite()));
            if (next.isAir()) {
                return state;
            }
            state = next;
        }
        return null;
    }

    private boolean coverGround(WorldGenLevel level, VegetationPatchConfiguration config, Predicate<BlockState> replaceable, RandomSource random,
                                BlockPos.MutableBlockPos belowPos, int thickness) {
        for (int i = 0; i < thickness; i++) {
            BlockState stateToPlace = config.groundState.getState(random, belowPos);
            BlockState belowState = level.getBlockState(belowPos);
            if (!stateToPlace.is(belowState.getBlock())) {
                if (!replaceable.test(belowState)) {
                    return i != 0;
                }
                level.setBlock(belowPos, stateToPlace, 2);
                belowPos.move(config.surface.getDirection());
            }
        }
        return true;
    }
}
