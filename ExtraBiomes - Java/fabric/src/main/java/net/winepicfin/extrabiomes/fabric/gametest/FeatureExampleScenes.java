package net.winepicfin.extrabiomes.fabric.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.commands.FillBiomeCommand;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.winepicfin.extrabiomes.ExtraBiomes;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static net.minecraft.world.level.block.Blocks.*;

// Small test plots that give each feature the ground it needs, for TreeExampleGameTests to save.
final class FeatureExampleScenes {
    private static final int SURFACE_Y = 120;
    private static final int PLOT_SPACING = 160;
    private static final int MARGIN = 16;
    private static final int HEADROOM = 130;
    private static final int PLACE_QUIETLY = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
    // Modifiers that depend on the biome, on luck or on world position, none of which a test plot has.
    private static final Set<String> IGNORED_MODIFIERS = Set.of(
            "BiomeFilter", "RarityFilter", "InBiomeChunkSample", "ChunkOriginSnap", "RiverNoiseFilter",
            "MinYFilter", "LakeSafeOrigin", "SurfaceRelativeThresholdFilter", "HeightRangePlacement",
            "EnvironmentScanPlacement");

    private final ServerLevel level;
    private final Path dir;
    private final List<String> failures = new ArrayList<>();
    private int plots;

    private BlockPos corner;
    private int size;
    private int depth;
    private RandomSource random;

    FeatureExampleScenes(ServerLevel level, Path dir) {
        this.level = level;
        this.dir = dir;
    }

    private interface Body { void run(); }

    private void scene(String name, int size, int depth, Block ground, List<Block> hidden, Body body) {
        this.size = size;
        this.depth = depth;
        this.random = RandomSource.create(name.hashCode());
        corner = new BlockPos(100_000 + PLOT_SPACING * plots++, SURFACE_Y, 100_000);
        fill(0, -depth, 0, size - 1, -1, size - 1, ground);
        try {
            body.run();
            if (isBare(ground)) throw new IllegalStateException("only bare ground");
            save(name, hidden);
        } catch (RuntimeException e) {
            failures.add(name + ": " + e);
        }
    }

    private boolean isBare(Block ground) {
        for (BlockPos pos : BlockPos.betweenClosed(corner.offset(0, -depth, 0), corner.offset(size - 1, HEADROOM, size - 1))) {
            Block expected = pos.getY() < SURFACE_Y ? ground : AIR;
            if (!level.getBlockState(pos).is(expected)) return false;
        }
        return true;
    }

    // Some features check which biome they are in before placing anything.
    private void inBiome(String path) {
        var biome = level.registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(ResourceKey.create(Registries.BIOME, id(path)));
        FillBiomeCommand.fill(level, corner.offset(0, -4, 0), corner.offset(size - 1, 8, size - 1), biome)
                .ifRight(error -> { throw new IllegalStateException(error); });
    }

    private void fill(int x1, int y1, int z1, int x2, int y2, int z2, Block block) {
        for (BlockPos pos : BlockPos.betweenClosed(corner.offset(x1, y1, z1), corner.offset(x2, y2, z2))) {
            level.setBlock(pos, block.defaultBlockState(), PLACE_QUIETLY);
        }
    }

    private static Identifier id(String path) {
        return path.contains(":") ? Identifier.parse(path) : Identifier.fromNamespaceAndPath(ExtraBiomes.MOD_ID, path);
    }

    // Wide templates refuse to place unless their rotated footprint fits near the origin's chunk.
    private void placeWhereItFits(String path) {
        for (int x = 2; x < 48; x += 3) {
            for (int z = 2; z < 48; z += 3) {
                if (feature(path, x, 0, z)) return;
            }
        }
        throw new IllegalStateException(path + " did not fit anywhere on the plot");
    }

    private boolean feature(String path, int x, int y, int z) {
        Feature feature = level.registryAccess().lookupOrThrow(Registries.FEATURE)
                .getValueOrThrow(ResourceKey.create(Registries.FEATURE, id(path)));
        return feature.place(level, level.getChunkSource().getGenerator(), random, corner.offset(x, y, z));
    }

    private void placed(String path, int x, int y, int z, int times) {
        PlacedFeature original = level.registryAccess().lookupOrThrow(Registries.PLACED_FEATURE)
                .getValueOrThrow(ResourceKey.create(Registries.PLACED_FEATURE, id(path)));
        List<PlacementModifier> modifiers = original.placement().stream()
                .filter(m -> !IGNORED_MODIFIERS.contains(m.getClass().getSimpleName())).toList();
        PlacedFeature feature = new PlacedFeature(original.feature(), modifiers);
        for (int i = 0; i < times; i++) {
            feature.place(level, level.getChunkSource().getGenerator(), random, corner.offset(x, y, z));
        }
    }

    private void save(String name, List<Block> hidden) {
        BlockPos low = null, high = null;
        for (BlockPos pos : BlockPos.betweenClosed(corner.offset(-MARGIN, -depth, -MARGIN), corner.offset(size + MARGIN, HEADROOM, size + MARGIN))) {
            BlockState state = level.getBlockState(pos);
            if (state.isAir() || hidden.contains(state.getBlock())) continue;
            low = low == null ? pos.immutable() : BlockPos.min(low, pos);
            high = high == null ? pos.immutable() : BlockPos.max(high, pos);
        }
        if (low == null) throw new IllegalStateException("nothing to show");
        List<Block> ignored = new ArrayList<>(hidden);
        ignored.add(AIR);
        ignored.add(CAVE_AIR);
        Vec3i extent = high.subtract(low).offset(1, 1, 1);
        StructureTemplate template = StructureTemplate.createFromWorld(level, low, extent, "", false, ignored);
        try {
            Files.createDirectories(dir);
            NbtIo.writeCompressed(template.save(new CompoundTag()), dir.resolve(name + ".nbt"));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static Block mod(String path) {
        return BuiltInRegistries.BLOCK.getValue(id(path));
    }

    List<String> growAll() {
        List<Block> none = List.of();
        for (String rock : List.of("sand", "stone", "terracotta", "tuff")) {
            Block ground = switch (rock) { case "sand" -> SMOOTH_SANDSTONE; case "terracotta" -> TERRACOTTA; default -> STONE; };
            scene("bryce_pillars_" + rock, 112, 2, ground, none, () -> {
                for (int x = 0; x < 112; x += 16) {
                    for (int z = 0; z < 112; z += 16) feature("bryce_pillars_" + rock, x, 0, z);
                }
            });
        }
        for (int variant = 2; variant <= 3; variant++) {
            String pillar = "stone_pillar_" + variant;
            scene(pillar, 64, 12, STONE, List.of(DIRT), () -> {
                fill(0, -3, 0, size - 1, -1, size - 1, DIRT);
                placeWhereItFits(pillar);
                // Only the pillar should be left standing, not the stone it embedded itself into.
                fill(0, -12, 0, size - 1, -4, size - 1, AIR);
            });
        }
        scene("mud_stalagmites", 16, 2, PACKED_MUD, none, () -> {
            placed("desert_bryce_short_mud_stalagmite", 0, 0, 0, 2);
            placed("desert_bryce_tall_mud_stalagmite", 0, 0, 0, 2);
        });
        scene("erratic_glacier", 12, 2, SNOW_BLOCK, none, () -> feature("glacier_erratic", 6, 0, 6));
        scene("erratic_larch", 12, 2, GRASS_BLOCK, none, () -> feature("larch_forest_erratic", 6, 0, 6));
        scene("moraine", 16, 4, SNOW_BLOCK, none, () -> placed("glacier_moraine", 0, 0, 0, 2));
        scene("mossy_rock", 12, 2, GRASS_BLOCK, none, () -> feature("minecraft:forest_rock", 6, 0, 6));
        scene("glacier_ice", 24, 20, STONE, List.of(STONE), () -> {
            for (int i = 0; i < 4; i++) {
                feature("glacier_ice", 4 + random.nextInt(16), -4 - random.nextInt(12), 4 + random.nextInt(16));
                feature("glacier_packed_ice", 4 + random.nextInt(16), -4 - random.nextInt(12), 4 + random.nextInt(16));
                feature("glacier_blue_ice", 4 + random.nextInt(16), -4 - random.nextInt(12), 4 + random.nextInt(16));
            }
        });
        scene("crevasse", 40, 38, PACKED_ICE, none, () -> {
            feature("glacier_crevasse", 20, 0, 20);
            fill(20, -depth, 20, size - 1, -1, size - 1, AIR);
        });
        scene("ice_encased_chest", 20, 20, STONE, List.of(STONE), () -> {
            feature("glacier_ice_encased_loot", 10, -10, 10);
            // Open up one corner of the ice so the chest inside is visible.
            fill(10, -10, 11, 11, -9, 11, AIR);
            fill(11, -10, 10, 11, -9, 10, AIR);
            fill(10, -9, 10, 10, -9, 10, AIR);
        });
        scene("snow_patch", 16, 2, GRASS_BLOCK, none, () -> feature("larch_forest_snow_patch", 8, 0, 8));
        scene("icicles", 16, 3, PACKED_ICE, none, () -> {
            placed("standing_icicle", 0, 0, 0, 6);
            placed("surface_ice_crystal", 0, 0, 0, 2);
        });
        scene("kettle_lake", 32, 12, GRASS_BLOCK, none, () -> feature("larch_forest_kettle_lake", 16, -2, 16));
        scene("crystal_spire", 24, 5, GRASS_BLOCK, none, () -> feature("crystal_spire", 12, 0, 12));
        scene("crystal_outcrop", 12, 5, GRASS_BLOCK, none, () -> {
            feature("crystal_outcrop", 3, 0, 3);
            feature("crystal_outcrop", 8, 0, 8);
        });
        scene("glacier_surface_pond", 32, 12, SNOW_BLOCK, none, () -> feature("glacier_surface_pond", 16, -2, 16));
        scene("glacier_meltwater_pool", 32, 12, STONE, none, () -> feature("glacier_meltwater_pool", 16, -2, 16));
        scene("meltwater_stream", 32, 8, PACKED_ICE, none, () -> {
            for (int x = 0; x < 32; x++) fill(x, 0, 0, x, (31 - x) / 5, 31, PACKED_ICE);
            feature("glacier_meltwater_stream", 3, 6, 16);
        });
        scene("glacier_lava_pool", 32, 12, STONE, none, () -> feature("glacier_lava_pool", 16, -2, 16));
        scene("glacier_magma_fissure", 16, 12, STONE, List.of(STONE), () -> {
            for (int i = 0; i < 10; i++) feature("glacier_magma_fissure", 3 + random.nextInt(10), -2 - random.nextInt(8), 3 + random.nextInt(10));
        });
        scene("glacier_lavafall", 16, 3, STONE, List.of(STONE), () -> {
            fill(0, 6, 0, 15, 9, 15, STONE);
            feature("glacier_ceiling_lavafall", 8, 6, 8);
        });
        scene("lava_river", 32, 4, mod("black_sand"), none, () -> {
            for (int x = 0; x < 32; x += 3) {
                int z = 16 + (int) Math.round(4 * Math.sin(x * 0.25));
                feature("volcanic_moss_tundra/lava_river_bank", x, 0, z);
            }
            for (int x = 0; x < 32; x += 3) {
                int z = 16 + (int) Math.round(4 * Math.sin(x * 0.25));
                feature("volcanic_moss_tundra/lava_river_core", x, 0, z);
            }
            feature("volcanic_moss_tundra/basalt_bank", 0, 0, 8);
            feature("volcanic_moss_tundra/basalt_bank", 16, 0, 8);
        });
        scene("burning_ground", 16, 6, DIRT, none, () -> {
            placed("charred/burnt_basalt", 0, 0, 0, 6);
            placed("charred/burnt_magma", 0, 0, 0, 6);
            placed("charred/smoking_ground", 0, 0, 0, 1);
            placed("charred/scatter_fire", 8, 0, 8, 1);
        });
        scene("goo", 16, 5, GRASS_BLOCK, none, () -> {
            fill(3, -3, 3, 12, -1, 12, WATER);
            placed("mystic_goo_conversion_placed", 0, 0, 0, 3);
        });
        scene("jungle_floor", 24, 4, STONE, none, () -> placed("underground_jungle/grass_floor", 12, 0, 12, 4));
        scene("lush_grass", 16, 4, TERRACOTTA, none, () -> placed("lush_grass_placed", 0, 0, 0, 1));
        scene("dead_bushes", 16, 2, SAND, none, () -> placed("grand_oasis_dead_bush_placed", 0, 0, 0, 8));
        scene("dry_grass", 16, 2, GRASS_BLOCK, none, () -> {
            placed("larch_forest_short_dry_grass", 0, 0, 0, 2);
            placed("larch_forest_tall_dry_grass", 0, 0, 0, 3);
        });
        scene("double_tall_grass", 16, 2, GRASS_BLOCK, none, () -> {
            inBiome("moorlands");
            placed("moorland_double_tall_grass_placed", 0, 0, 0, 1);
        });
        scene("water_lilies", 16, 4, GRASS_BLOCK, none, () -> {
            fill(1, -3, 1, 14, -1, 14, WATER);
            placed("moorland_waterlily_placed", 0, 0, 0, 6);
        });
        scene("moss_and_bushes", 16, 2, GRASS_BLOCK, none, () -> {
            placed("moss/jungle_bush", 4, 0, 4, 1);
            placed("moss/jungle_bush", 12, 0, 11, 1);
            placed("moss/tall_grass_scatter", 8, 0, 8, 2);
            for (int i = 0; i < 25; i++) placed("moss/moss_carpet_scatter", random.nextInt(16), 0, random.nextInt(16), 1);
        });
        scene("island_grass", 32, 4, SAND, none, () -> placed("tropical/island_grass_floor", 8, 0, 8, 3));
        scene("melons", 12, 2, GRASS_BLOCK, none, () -> {
            for (int i = 0; i < 6; i++) placed("tropical/tropical_melon", random.nextInt(12), 0, random.nextInt(12), 1);
        });
        scene("bamboo", 16, 2, GRASS_BLOCK, none, () -> placed("shatteredswamp/shattered_swamp_bamboo", 0, 0, 0, 2));
        scene("mycelium_floor", 20, 4, STONE, none, () -> placed("mushroom_surface_mycelium_floor", 3, -1, 3, 1));
        scene("mystic_plants", 16, 2, GRASS_BLOCK, none, () -> {
            placed("mystic_flowers_placed", 0, 0, 0, 1);
            placed("mystic_grass_placed", 0, 0, 0, 1);
        });
        scene("tulip_field", 16, 2, GRASS_BLOCK, none, () -> {
            inBiome("the_netherlands");
            placed("netherlands_tulip_field", 0, 0, 0, 1);
        });
        scene("wheat_field", 16, 3, NETHERRACK, none, () -> {
            fill(0, -1, 0, 15, -1, 15, FARMLAND);
            inBiome("the_netherlands");
            placed("netherlands_wheat_floor", 0, 0, 0, 1);
        });
        scene("volcanic_moss", 16, 2, mod("black_sand"), none, () -> {
            placed("volcanic_moss_tundra/high_elevation_moss_floor", 0, 0, 0, 1);
            placed("volcanic_moss_tundra/elevation_moss", 0, 0, 0, 2);
        });
        scene("circuit_board", 48, 2, CONCRETE.white(), none, () -> {
            for (int i = 0; i < 6; i++) feature("future_desert_circuit_board", 20, 0, 20);
        });
        for (String fossil : List.of("skull_1", "skull_2", "skull_3", "skull_4", "spine_1", "spine_2", "spine_3", "spine_4")) {
            scene("fossil_" + fossil, 32, 30, SAND, List.of(SAND, SANDSTONE), () -> placed("oasis/" + fossil, 16, 0, 16, 1));
        }
        scene("cave_vines", 16, 1, STONE, List.of(STONE), () -> {
            fill(0, 14, 0, 15, 15, 15, STONE);
            placed("underground_jungle/cave_vine", 0, 13, 0, 12);
        });
        scene("glacier_snow_pillars", 16, 3, STONE, List.of(STONE), () -> {
            for (int i = 0; i < 9; i++) feature("glacier_snow_pillar", 2 + 5 * (i % 3), 0, 2 + 5 * (i / 3));
        });
        scene("glacier_basalt_pillars", 16, 1, STONE, List.of(STONE), () -> {
            fill(0, 12, 0, 15, 14, 15, STONE);
            for (int i = 0; i < 9; i++) feature("glacier_basalt_pillar", 2 + 5 * (i % 3), 11, 2 + 5 * (i / 3));
        });
        scene("netherrack_underground", 32, 28, NETHERRACK, List.of(NETHERRACK), () -> {
            feature("netherlands_basalt_blobs", 9, -12, 9);
            feature("netherlands_blackstone_blobs", 22, -12, 22);
        });
        for (String ore : List.of("coal", "copper", "diamond", "gold", "iron", "lapis", "quartz", "redstone")) {
            scene("nether_" + ore + "_ore", 16, 16, NETHERRACK, List.of(NETHERRACK), () -> {
                for (int i = 0; i < 6; i++) feature("netherlands_" + ore + "_ore", 4 + random.nextInt(8), -4 - random.nextInt(8), 4 + random.nextInt(8));
            });
        }
        for (String tree : List.of("jungle_tree_with_cocoa", "mega_jungle_tree", "fallen_jungle_tree")) {
            scene(tree, 24, 2, GRASS_BLOCK, List.of(GRASS_BLOCK, DIRT), () -> placed("underground_jungle/" + tree, 10, 0, 10, 1));
        }
        scene("sky_tree", 16, 2, GRASS_BLOCK, List.of(GRASS_BLOCK, DIRT), () -> feature("sky", 8, 0, 8));
        return failures;
    }
}
