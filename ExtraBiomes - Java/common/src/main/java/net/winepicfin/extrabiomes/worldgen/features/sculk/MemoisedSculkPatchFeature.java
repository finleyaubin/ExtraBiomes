package net.winepicfin.extrabiomes.worldgen.features.sculk;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.SculkPatchFeature;

/** Vanilla's sculk patch, unchanged, run against a level that reads each block from the chunk once. */
public record MemoisedSculkPatchFeature(SculkPatchFeature patch) implements Feature {
    public static final MapCodec<MemoisedSculkPatchFeature> CODEC =
            SculkPatchFeature.CODEC.xmap(MemoisedSculkPatchFeature::new, MemoisedSculkPatchFeature::patch);

    @Override
    public MapCodec<MemoisedSculkPatchFeature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
        return patch.place(new BlockStateMemoLevel(level), generator, random, origin);
    }
}
