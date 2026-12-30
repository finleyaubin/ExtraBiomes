package net.winepicfin.extrabiomes.fabric.gametest;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.WorldGenSettings;
import terrablender.util.LevelUtils;

import org.jetbrains.annotations.Nullable;
import java.lang.reflect.Method;
import java.util.Random;
import java.util.function.Predicate;

/** The normal overworld, set up by TerraBlender as a real server would; the GameTestServer's own world is flat. */
final class RealOverworld {
    private final ServerLevel level;
    private final NoiseBasedChunkGenerator generator;

    RealOverworld(ServerLevel level) {
        this.level = level;
        this.generator = WorldGenSettings.makeDefaultOverworld(level.registryAccess(), level.getSeed());
        initializeTerraBlender();
    }

    ChunkGenerator generator() {
        return generator;
    }

    @Nullable
    Pair<BlockPos, Holder<Biome>> findBiome(Predicate<Holder<Biome>> biome, BlockPos origin, int radius, int increment) {
        for (int y : new int[]{origin.getY(), origin.getY() - 128, origin.getY() + 128}) {
            Pair<BlockPos, Holder<Biome>> found = generator.getBiomeSource().findBiomeHorizontal(
                    origin.getX(), y, origin.getZ(), radius, increment, biome, new Random(level.getSeed()), true, generator.climateSampler());
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    // TerraBlender 1.2 only exposes this through a whole-server start.
    private void initializeTerraBlender() {
        Holder<DimensionType> overworld = level.registryAccess().registryOrThrow(Registry.DIMENSION_TYPE_REGISTRY)
                .getHolderOrThrow(DimensionType.OVERWORLD_LOCATION);
        try {
            Method initializeBiomes = LevelUtils.class.getDeclaredMethod("initializeBiomes",
                    RegistryAccess.class, Holder.class, ResourceKey.class, ChunkGenerator.class, long.class);
            initializeBiomes.setAccessible(true);
            initializeBiomes.invoke(null, level.registryAccess(), overworld, LevelStem.OVERWORLD, generator, level.getSeed());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
