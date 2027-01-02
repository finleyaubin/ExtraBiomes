package net.winepicfin.extrabiomes.worldgen.features.undergroundjungle;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.core.IdMapper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.server.Bootstrap;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.TagLoader;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.chunk.Strategy;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.levelgen.DebugLevelSource;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.VegetationPatchFeature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.VegetationPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.placement.CaveSurface;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Function;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class GrassFloorPatchFeatureTest {
    private static final LevelHeightAccessor HEIGHT = LevelHeightAccessor.create(-64, 384);
    private static TagKey<Block> replaceable;
    private static PalettedContainerFactory containers;
    private static ChunkGenerator generator;

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        Holder.Reference<Biome> plains = VanillaRegistries.createLookup().lookupOrThrow(Registries.BIOME).getOrThrow(Biomes.PLAINS);
        IdMapper<Holder<Biome>> biomes = new IdMapper<>();
        biomes.add(plains);
        containers = new PalettedContainerFactory(Strategy.createForBlockStates(Block.BLOCK_STATE_REGISTRY),
                Blocks.AIR.defaultBlockState(), null, Strategy.createForBiomes(biomes), plains, null);
        replaceable = TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("extrabiomes", "test_replaceable"));
        generator = new DebugLevelSource(plains);
        BuiltInRegistries.BLOCK.prepareTagReload(new TagLoader.LoadResult<>(Registries.BLOCK, Map.of(replaceable,
                List.of(Blocks.STONE.builtInRegistryHolder(), Blocks.DIRT.builtInRegistryHolder())))).apply();
    }

    @Test
    void placesTheSameBlocksAndUsesTheSameRandomAsVanilla() {
        for (float edgeChance : new float[]{0.0F, 0.3F}) {
            VegetationPatchFeature vanilla = feature(VegetationPatchFeature::new);
            VegetationPatchFeature ours = feature(GrassFloorPatchFeature::new);
            Recorder expected = new Recorder();
            Recorder actual = new Recorder();
            for (int seed = 0; seed < 600; seed++) {
                assertSame(vanilla, ours, config(edgeChance, expected), config(edgeChance, actual), seed);
                // Same columns handed to the vegetation, in the same order.
                assertEquals(expected.origins, actual.origins, "vegetation, seed " + seed);
            }
            assertFalse(expected.origins.isEmpty());
        }
    }

    private static final class Recorder extends Feature<NoneFeatureConfiguration> {
        private final List<BlockPos> origins = new ArrayList<>();

        private Recorder() {
            super(NoneFeatureConfiguration.CODEC);
        }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
            origins.add(context.origin().immutable());
            return true;
        }
    }

    private static void assertSame(VegetationPatchFeature vanilla, VegetationPatchFeature ours,
                                   VegetationPatchConfiguration expectedConfig, VegetationPatchConfiguration actualConfig, int seed) {
        Random layout = new Random(seed);
        // Includes both build limits, where reads outside the world answer void air.
        int y = new int[]{-64, -60, 7, 16, 40, 70, 90, 319}[layout.nextInt(8)];
        BlockPos origin = new BlockPos(layout.nextInt(16), y, layout.nextInt(16));
        Map<ChunkPos, ProtoChunk> expected = terrain(seed, y);
        Map<ChunkPos, ProtoChunk> actual = terrain(seed, y);
        RandomSource expectedRandom = RandomSource.create(seed);
        RandomSource actualRandom = RandomSource.create(seed);

        boolean placed = vanilla.place(expectedConfig, level(expected), generator, expectedRandom, origin);

        assertEquals(placed, ours.place(actualConfig, level(actual), generator, actualRandom, origin), "result, seed " + seed);
        assertEquals(expectedRandom.nextLong(), actualRandom.nextLong(), "random, seed " + seed);
        for (ChunkPos chunk : expected.keySet()) {
            for (BlockPos pos : BlockPos.betweenClosed(chunk.getMinBlockX(), Math.max(-64, y - 16), chunk.getMinBlockZ(),
                    chunk.getMaxBlockX(), Math.min(319, y + 16), chunk.getMaxBlockZ())) {
                assertEquals(expected.get(chunk).getBlockState(pos), actual.get(chunk).getBlockState(pos),
                        "seed " + seed + " at " + pos);
            }
        }
    }

    // Uniform rock, uniform air or a random mix, so both section shortcuts and the column scan are exercised.
    private static Map<ChunkPos, ProtoChunk> terrain(int seed, int y) {
        Random random = new Random(seed * 31L);
        int airPercent = new int[]{0, 100, 2, 30, 70, 0}[seed % 6];
        // The last kind has a ground surface near the origin with open sky above, as above sea level.
        boolean openSky = seed % 6 == 5;
        Block[] solids = {Blocks.STONE, Blocks.DIRT, Blocks.OAK_PLANKS, Blocks.GRASS_BLOCK};
        Map<ChunkPos, ProtoChunk> chunks = new HashMap<>();
        for (int cx = -1; cx <= 1; cx++) {
            for (int cz = -1; cz <= 1; cz++) {
                ProtoChunk chunk = new ProtoChunk(new ChunkPos(cx, cz), UpgradeData.EMPTY, HEIGHT, containers, null);
                for (int x = 0; x < 16; x++) {
                    for (int z = 0; z < 16; z++) {
                        int surface = openSky ? y - 12 + random.nextInt(16) : HEIGHT.getMaxY();
                        for (int dy = Math.max(-64, y - 24); dy <= Math.min(surface, y + 24); dy++) {
                            if (random.nextInt(100) >= airPercent) {
                                chunk.getSections()[HEIGHT.getSectionIndex(dy)].setBlockState(x, dy & 15, z,
                                        solids[random.nextInt(solids.length)].defaultBlockState(), false);
                            }
                        }
                    }
                }
                chunks.put(chunk.getPos(), chunk);
            }
        }
        return chunks;
    }

    private static WorldGenLevel level(Map<ChunkPos, ProtoChunk> chunks) {
        InvocationHandler handler = (proxy, method, args) -> switch (method.getName()) {
            case "getChunk" -> chunks.get(new ChunkPos((int) args[0], (int) args[1]));
            case "getBlockState" -> state(chunks, (BlockPos) args[0]);
            case "isStateAtPosition" -> {
                @SuppressWarnings("unchecked")
                Predicate<BlockState> predicate = (Predicate<BlockState>) args[1];
                yield predicate.test(state(chunks, (BlockPos) args[0]));
            }
            case "setBlock" -> {
                BlockPos pos = (BlockPos) args[0];
                chunks.get(ChunkPos.containing(pos)).getSections()[HEIGHT.getSectionIndex(pos.getY())]
                        .setBlockState(pos.getX() & 15, pos.getY() & 15, pos.getZ() & 15, (BlockState) args[1], false);
                yield true;
            }
            case "getMinY" -> HEIGHT.getMinY();
            case "getHeight" -> HEIGHT.getHeight();
            case "getSeaLevel" -> 63;
            default -> InvocationHandler.invokeDefault(proxy, method, args);
        };
        return (WorldGenLevel) Proxy.newProxyInstance(WorldGenLevel.class.getClassLoader(),
                new Class<?>[]{WorldGenLevel.class}, handler);
    }

    private static BlockState state(Map<ChunkPos, ProtoChunk> chunks, BlockPos pos) {
        return chunks.get(ChunkPos.containing(pos)).getBlockState(pos);
    }

    private static VegetationPatchFeature feature(Function<Codec<VegetationPatchConfiguration>, VegetationPatchFeature> constructor) {
        return constructor.apply(VegetationPatchConfiguration.CODEC);
    }

    private static VegetationPatchConfiguration config(float edgeChance, Recorder vegetation) {
        return new VegetationPatchConfiguration(replaceable, BlockStateProvider.simple(Blocks.GRASS_BLOCK),
                Holder.direct(new PlacedFeature(Holder.direct(new ConfiguredFeature<>(vegetation, NoneFeatureConfiguration.INSTANCE)), List.of())),
                CaveSurface.FLOOR, ConstantInt.of(1), 0.0F, 5, 0.4F, ConstantInt.of(4), edgeChance);
    }
}
