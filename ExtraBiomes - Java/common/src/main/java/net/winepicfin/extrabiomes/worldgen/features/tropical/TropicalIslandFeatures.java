package net.winepicfin.extrabiomes.worldgen.features.tropical;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.WeightedPlacedFeature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.ProbabilityFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.BlockPredicateFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.HeightmapPlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.NoiseThresholdCountPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraft.world.level.levelgen.placement.SurfaceWaterDepthFilter;
import net.winepicfin.extrabiomes.ExtraBiomes;
import net.winepicfin.extrabiomes.block.ModBlocks;
import net.winepicfin.extrabiomes.worldgen.features.glacier.GlacierFeatures;
import net.winepicfin.extrabiomes.worldgen.features.palm.PalmTreeFeatures;
import net.winepicfin.extrabiomes.worldgen.features.structurescatter.ModStructureScatterFeatures;
import net.winepicfin.extrabiomes.worldgen.features.structurescatter.SingleStructureConfiguration;
import net.winepicfin.extrabiomes.worldgen.placement.LakeSafeOrigin;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Everything the Tropical Island scatters. The surface rules lay a sand beach with turf above it, and each plant
 * picks its zone by the ground it needs: palms and dry grass on the beach, a grove of palms and jungle trees inland.
 * <p>
 * Kept to templates, trees and single blocks so that Bedrock, which has no custom feature code, can match it.
 */
public class TropicalIslandFeatures {
    // Below this value of vanilla's biome-info noise the grove opens into a flowery clearing.
    private static final double CLEARING_NOISE_LEVEL = -0.2;
    private static final int TREES_PER_CHUNK_IN_CLEARING = 1;
    private static final int TREES_PER_CHUNK_IN_GROVE = 8;
    private static final int UNDERGROWTH_PATCHES_PER_CHUNK = 10;
    private static final int UNDERGROWTH_PLANTS_PER_PATCH = 32;
    private static final int FLOWER_PATCHES_PER_CHUNK = 2;
    private static final int FLOWERS_PER_PATCH = 24;
    private static final int SHRUBS_PER_PATCH = 6;
    private static final int BEACH_GRASS_TUFTS_PER_PATCH = 12;
    private static final int CHUNKS_PER_BAMBOO_CLUMP = 5;
    private static final int BAMBOO_STALKS_PER_CLUMP = 24;
    private static final int CHUNKS_PER_MELON_PATCH = 8;
    private static final int MELONS_PER_PATCH = 10;
    private static final int PATCH_HEIGHT_SPREAD = 3;
    private static final int CHUNKS_PER_DRIFTWOOD = 2;
    private static final int CHUNKS_PER_FRESHWATER_POOL = 12;
    private static final int CHUNKS_PER_VOLCANO = 60;
    private static final int CHUNKS_PER_SHALLOWS_LANDFORM = 2;
    private static final int DEEPEST_SHALLOWS = 8;
    private static final int LANDFORM_CLEARANCE = 7;
    // Above this value of the same noise, the shore turns to lava rock for a long stretch.
    private static final double LAVA_COAST_NOISE_LEVEL = 0.15;
    private static final int LAVA_ROCK_TRIES_PER_CHUNK = 5;
    private static final int LAVA_ROCK_REACH_FROM_WATERLINE = 5;
    private static final int FIRST_LAYER_ABOVE_SEA = 63;

    // Fixed by tools/build_tropical_island.py, which pads every template of a kind around the same origin block.
    private static final BlockPos PALM_ANCHOR = new BlockPos(10, 0, 10);
    private static final BlockPos SHALLOWS_ANCHOR = new BlockPos(14, 9, 14);
    private static final BlockPos VOLCANO_ANCHOR = new BlockPos(15, 7, 15);
    private static final int VOLCANO_BASE_REACH = 13;

    public static final ResourceKey<ConfiguredFeature<?, ?>> COCONUT_PALM_KEY = configuredKey("coconut_palm");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GROVE_KEY = configuredKey("grove");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BAMBOO_KEY = configuredKey("bamboo");
    public static final ResourceKey<ConfiguredFeature<?, ?>> UNDERGROWTH_KEY = configuredKey("undergrowth");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWERS_KEY = configuredKey("flowers");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SHRUBS_KEY = configuredKey("shrubs");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MELON_KEY = configuredKey("tropical_melon");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BEACH_GRASS_KEY = configuredKey("beach_grass");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DRIFTWOOD_KEY = configuredKey("driftwood");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FRESHWATER_POOL_KEY = configuredKey("freshwater_pool");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SHALLOWS_LANDFORM_KEY = configuredKey("shallows_landform");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LAVA_ROCK_KEY = configuredKey("lava_rock");
    public static final ResourceKey<ConfiguredFeature<?, ?>> VOLCANO_KEY = configuredKey("volcano");

    public static final ResourceKey<PlacedFeature> BEACH_PALMS_PLACED_KEY = placedKey("beach_palms");
    public static final ResourceKey<PlacedFeature> GROVE_PLACED_KEY = placedKey("grove");
    public static final ResourceKey<PlacedFeature> BAMBOO_PLACED_KEY = placedKey("bamboo");
    public static final ResourceKey<PlacedFeature> UNDERGROWTH_PLACED_KEY = placedKey("undergrowth");
    public static final ResourceKey<PlacedFeature> FLOWERS_PLACED_KEY = placedKey("flowers");
    public static final ResourceKey<PlacedFeature> SHRUBS_PLACED_KEY = placedKey("shrubs");
    public static final ResourceKey<PlacedFeature> MELON_PLACED_KEY = placedKey("tropical_melon");
    public static final ResourceKey<PlacedFeature> BEACH_GRASS_PLACED_KEY = placedKey("beach_grass");
    public static final ResourceKey<PlacedFeature> DRIFTWOOD_PLACED_KEY = placedKey("driftwood");
    public static final ResourceKey<PlacedFeature> FRESHWATER_POOL_PLACED_KEY = placedKey("freshwater_pool");
    public static final ResourceKey<PlacedFeature> SHALLOWS_LANDFORM_PLACED_KEY = placedKey("shallows_landform");
    public static final ResourceKey<PlacedFeature> LAVA_ROCK_PLACED_KEY = placedKey("lava_rock");
    public static final ResourceKey<PlacedFeature> VOLCANO_PLACED_KEY = placedKey("volcano");

    public static void bootstrapConfigured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        HolderGetter<ConfiguredFeature<?, ?>> features = context.lookup(Registries.CONFIGURED_FEATURE);

        context.register(COCONUT_PALM_KEY, anyOf(List.of(
                coconutPalm(1), coconutPalm(2), coconutPalm(3), coconutPalm(4), coconutPalm(5))));
        // Each chance only applies to what the entries above it passed over: 30% coconut palm, 20% bushy palm, 25% jungle tree, 25% bush.
        context.register(GROVE_KEY, new ConfiguredFeature<>(Feature.RANDOM_SELECTOR, new RandomFeatureConfiguration(
                List.of(
                        new WeightedPlacedFeature(PlacementUtils.inlinePlaced(features.getOrThrow(COCONUT_PALM_KEY)), 30F / 100F),
                        new WeightedPlacedFeature(PlacementUtils.inlinePlaced(features.getOrThrow(PalmTreeFeatures.SELECT_PALM_KEY)), 20F / 70F),
                        new WeightedPlacedFeature(PlacementUtils.inlinePlaced(features.getOrThrow(TreeFeatures.JUNGLE_TREE)), 25F / 50F)),
                PlacementUtils.inlinePlaced(features.getOrThrow(TreeFeatures.JUNGLE_BUSH)))));

        context.register(BAMBOO_KEY, patch(Feature.BAMBOO, new ProbabilityFeatureConfiguration(0.0F),
                BAMBOO_STALKS_PER_CLUMP, 4, onSoil()));
        context.register(UNDERGROWTH_KEY, plants(WeightedList.<BlockState>builder()
                        .add(Blocks.SHORT_GRASS.defaultBlockState(), 8)
                        .add(Blocks.FERN.defaultBlockState(), 6)
                        .add(Blocks.TALL_GRASS.defaultBlockState(), 2)
                        .add(Blocks.LARGE_FERN.defaultBlockState(), 3)
                        .add(Blocks.MOSS_CARPET.defaultBlockState(), 2)
                        .add(Blocks.BUSH.defaultBlockState(), 2),
                UNDERGROWTH_PLANTS_PER_PATCH, 7, onSoil()));
        context.register(FLOWERS_KEY, plants(WeightedList.<BlockState>builder()
                        .add(Blocks.PINK_TULIP.defaultBlockState(), 4)
                        .add(Blocks.RED_TULIP.defaultBlockState(), 3)
                        .add(Blocks.ORANGE_TULIP.defaultBlockState(), 3)
                        .add(Blocks.BLUE_ORCHID.defaultBlockState(), 2)
                        .add(Blocks.ALLIUM.defaultBlockState(), 1),
                FLOWERS_PER_PATCH, 6, onSoil()));
        context.register(SHRUBS_KEY, plants(WeightedList.<BlockState>builder()
                        .add(Blocks.FLOWERING_AZALEA.defaultBlockState(), 3)
                        .add(Blocks.AZALEA.defaultBlockState(), 1),
                SHRUBS_PER_PATCH, 6, onSoil()));
        context.register(MELON_KEY, patch(Feature.SIMPLE_BLOCK,
                new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.MELON)), MELONS_PER_PATCH, 5, onSoil()));
        context.register(BEACH_GRASS_KEY, patch(Feature.SIMPLE_BLOCK,
                new SimpleBlockConfiguration(new WeightedStateProvider(WeightedList.<BlockState>builder()
                        .add(Blocks.SHORT_DRY_GRASS.defaultBlockState(), 3)
                        .add(Blocks.TALL_DRY_GRASS.defaultBlockState(), 1))), BEACH_GRASS_TUFTS_PER_PATCH, 5, onBeach()));

        context.register(DRIFTWOOD_KEY, anyOf(List.of(driftwood("driftwood_1"), driftwood("driftwood_2"))));
        context.register(FRESHWATER_POOL_KEY, GlacierFeatures.pool(Blocks.WATER, Blocks.SANDSTONE));
        context.register(SHALLOWS_LANDFORM_KEY, anyOf(List.of(
                template("islet_1", SHALLOWS_ANCHOR), template("islet_2", SHALLOWS_ANCHOR),
                template("sea_stack_1", SHALLOWS_ANCHOR), template("sea_stack_2", SHALLOWS_ANCHOR), template("sea_stack_3", SHALLOWS_ANCHOR),
                template("lava_arch", SHALLOWS_ANCHOR))));
        context.register(LAVA_ROCK_KEY, anyOf(List.of(
                template("lava_rock_1", SHALLOWS_ANCHOR), template("lava_rock_2", SHALLOWS_ANCHOR), template("lava_rock_3", SHALLOWS_ANCHOR),
                template("lava_rock_4", SHALLOWS_ANCHOR), template("lava_rock_5", SHALLOWS_ANCHOR))));
        context.register(VOLCANO_KEY, template("volcano", VOLCANO_ANCHOR));
    }

    public static void bootstrapPlaced(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> features = context.lookup(Registries.CONFIGURED_FEATURE);

        PlacementUtils.register(context, FRESHWATER_POOL_PLACED_KEY, features.getOrThrow(FRESHWATER_POOL_KEY),
                List.of(
                        RarityFilter.onAverageOnceEvery(CHUNKS_PER_FRESHWATER_POOL),
                        InSquarePlacement.spread(),
                        LakeSafeOrigin.INSTANCE,
                        HeightmapPlacement.onHeightmap(Heightmap.Types.WORLD_SURFACE_WG),
                        BlockPredicateFilter.forPredicate(BlockPredicate.matchesBlocks(Direction.DOWN.getUnitVec3i(), Blocks.GRASS_BLOCK, Blocks.MOSS_BLOCK)),
                        BiomeFilter.biome()));
        PlacementUtils.register(context, VOLCANO_PLACED_KEY, features.getOrThrow(VOLCANO_KEY),
                List.of(
                        RarityFilter.onAverageOnceEvery(CHUNKS_PER_VOLCANO),
                        InSquarePlacement.spread(),
                        SurfaceWaterDepthFilter.forMaxDepth(0),
                        HeightmapPlacement.onHeightmap(Heightmap.Types.WORLD_SURFACE_WG),
                        BlockPredicateFilter.forPredicate(volcanoFootReachesGround()),
                        BiomeFilter.biome()));
        PlacementUtils.register(context, SHALLOWS_LANDFORM_PLACED_KEY, features.getOrThrow(SHALLOWS_LANDFORM_KEY),
                List.of(
                        RarityFilter.onAverageOnceEvery(CHUNKS_PER_SHALLOWS_LANDFORM),
                        InSquarePlacement.spread(),
                        SurfaceWaterDepthFilter.forMaxDepth(DEEPEST_SHALLOWS),
                        HeightmapPlacement.onHeightmap(Heightmap.Types.WORLD_SURFACE_WG),
                        BlockPredicateFilter.forPredicate(surroundedByWater()),
                        BiomeFilter.biome()));

        PlacementUtils.register(context, LAVA_ROCK_PLACED_KEY, features.getOrThrow(LAVA_ROCK_KEY),
                List.of(
                        NoiseThresholdCountPlacement.of(LAVA_COAST_NOISE_LEVEL, 0, LAVA_ROCK_TRIES_PER_CHUNK),
                        InSquarePlacement.spread(),
                        HeightRangePlacement.uniform(VerticalAnchor.absolute(FIRST_LAYER_ABOVE_SEA), VerticalAnchor.absolute(FIRST_LAYER_ABOVE_SEA)),
                        BlockPredicateFilter.forPredicate(BlockPredicate.allOf(
                                waterOnAnySide(LAVA_ROCK_REACH_FROM_WATERLINE, -1), BlockPredicate.not(waterOnEverySide(LAVA_ROCK_REACH_FROM_WATERLINE, -1)))),
                        BiomeFilter.biome()));

        PlacementUtils.register(context, BEACH_PALMS_PLACED_KEY, features.getOrThrow(COCONUT_PALM_KEY),
                List.of(
                        PlacementUtils.countExtra(1, 0.5F, 1),
                        InSquarePlacement.spread(),
                        SurfaceWaterDepthFilter.forMaxDepth(0),
                        HeightmapPlacement.onHeightmap(Heightmap.Types.OCEAN_FLOOR),
                        BlockPredicateFilter.forPredicate(BlockPredicate.allOf(BlockPredicate.ONLY_IN_AIR_PREDICATE, onBeach())),
                        BiomeFilter.biome()));
        PlacementUtils.register(context, GROVE_PLACED_KEY, features.getOrThrow(GROVE_KEY),
                VegetationPlacements.treePlacement(
                        NoiseThresholdCountPlacement.of(CLEARING_NOISE_LEVEL, TREES_PER_CHUNK_IN_CLEARING, TREES_PER_CHUNK_IN_GROVE), Blocks.JUNGLE_SAPLING));

        PlacementUtils.register(context, BAMBOO_PLACED_KEY, features.getOrThrow(BAMBOO_KEY),
                patches(RarityFilter.onAverageOnceEvery(CHUNKS_PER_BAMBOO_CLUMP)));
        PlacementUtils.register(context, SHRUBS_PLACED_KEY, features.getOrThrow(SHRUBS_KEY), patches(CountPlacement.of(1)));
        PlacementUtils.register(context, MELON_PLACED_KEY, features.getOrThrow(MELON_KEY),
                patches(RarityFilter.onAverageOnceEvery(CHUNKS_PER_MELON_PATCH)));
        PlacementUtils.register(context, FLOWERS_PLACED_KEY, features.getOrThrow(FLOWERS_KEY),
                patches(CountPlacement.of(FLOWER_PATCHES_PER_CHUNK)));
        PlacementUtils.register(context, UNDERGROWTH_PLACED_KEY, features.getOrThrow(UNDERGROWTH_KEY),
                patches(CountPlacement.of(UNDERGROWTH_PATCHES_PER_CHUNK)));
        PlacementUtils.register(context, BEACH_GRASS_PLACED_KEY, features.getOrThrow(BEACH_GRASS_KEY), patches(CountPlacement.of(1)));
        PlacementUtils.register(context, DRIFTWOOD_PLACED_KEY, features.getOrThrow(DRIFTWOOD_KEY),
                List.of(
                        RarityFilter.onAverageOnceEvery(CHUNKS_PER_DRIFTWOOD),
                        InSquarePlacement.spread(),
                        HeightmapPlacement.onHeightmap(Heightmap.Types.WORLD_SURFACE),
                        BiomeFilter.biome()));
    }

    private static ConfiguredFeature<?, ?> singleStructure(SingleStructureConfiguration configuration) {
        return new ConfiguredFeature<>(ModStructureScatterFeatures.SINGLE_STRUCTURE.get(), configuration);
    }

    private static ConfiguredFeature<?, ?> template(String name, BlockPos anchor) {
        return singleStructure(new SingleStructureConfiguration(templateId(name), anchor));
    }

    private static ConfiguredFeature<?, ?> coconutPalm(int shape) {
        return singleStructure(SingleStructureConfiguration.onlyReplacingAir(templateId("coconut_palm_" + shape), PALM_ANCHOR, 0));
    }

    private static ConfiguredFeature<?, ?> driftwood(String name) {
        return singleStructure(new SingleStructureConfiguration(templateId(name), Optional.empty(), 0, true, List.of(Blocks.SAND)));
    }

    private static ResourceLocation templateId(String name) {
        return ResourceLocation.fromNamespaceAndPath(ExtraBiomes.MOD_ID, "tropical_island/" + name);
    }

    // The selector tries its entries in order, so each needs a rising chance for all of them to come out equally likely.
    private static ConfiguredFeature<?, ?> anyOf(List<ConfiguredFeature<?, ?>> options) {
        List<Holder<PlacedFeature>> placed = options.stream().map(option -> PlacementUtils.inlinePlaced(Holder.direct(option))).toList();
        List<WeightedPlacedFeature> allButLast = new ArrayList<>();
        for (int i = 0; i < placed.size() - 1; i++) {
            allButLast.add(new WeightedPlacedFeature(placed.get(i), 1F / (placed.size() - i)));
        }
        return new ConfiguredFeature<>(Feature.RANDOM_SELECTOR,
                new RandomFeatureConfiguration(allButLast, placed.get(placed.size() - 1)));
    }

    private static ConfiguredFeature<?, ?> plants(WeightedList.Builder<BlockState> plants, int perPatch, int spread, BlockPredicate onGround) {
        return patch(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(new WeightedStateProvider(plants)), perPatch, spread, onGround);
    }

    private static <C extends FeatureConfiguration> ConfiguredFeature<?, ?> patch(
            Feature<C> feature, C configuration, int perPatch, int spread, BlockPredicate onGround) {
        return new ConfiguredFeature<>(Feature.RANDOM_PATCH, new RandomPatchConfiguration(perPatch, spread, PATCH_HEIGHT_SPREAD,
                PlacementUtils.inlinePlaced(feature, configuration,
                        BlockPredicateFilter.forPredicate(BlockPredicate.allOf(BlockPredicate.ONLY_IN_AIR_PREDICATE, onGround)))));
    }

    private static List<PlacementModifier> patches(PlacementModifier frequency) {
        return List.of(
                frequency,
                InSquarePlacement.spread(),
                HeightmapPlacement.onHeightmap(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES),
                BiomeFilter.biome());
    }

    private static BlockPredicate onSoil() {
        return BlockPredicate.matchesTag(Direction.DOWN.getUnitVec3i(), BlockTags.DIRT);
    }

    private static BlockPredicate onBeach() {
        return BlockPredicate.matchesBlocks(Direction.DOWN.getUnitVec3i(), Blocks.SAND, ModBlocks.BLACK_SAND.get());
    }

    // Keeps islets, stacks and arches standing free of the shore.
    private static BlockPredicate surroundedByWater() {
        return BlockPredicate.allOf(
                BlockPredicate.matchesBlocks(new Vec3i(0, -3, 0), List.of(Blocks.WATER)),
                waterOnEverySide(LANDFORM_CLEARANCE, -1));
    }

    private static BlockPredicate waterOnEverySide(int distance, int height) {
        return BlockPredicate.allOf(waterOnSides(distance, height));
    }

    private static BlockPredicate waterOnAnySide(int distance, int height) {
        return BlockPredicate.anyOf(waterOnSides(distance, height));
    }

    private static List<BlockPredicate> waterOnSides(int distance, int height) {
        return Direction.Plane.HORIZONTAL.stream()
                .map(side -> BlockPredicate.matchesBlocks(side.getUnitVec3i().multiply(distance).above(height), List.of(Blocks.WATER)))
                .toList();
    }

    private static BlockPredicate volcanoFootReachesGround() {
        int buriedLayer = -VOLCANO_ANCHOR.getY() + 1;
        return BlockPredicate.allOf(
                BlockPredicate.solid(new Vec3i(VOLCANO_BASE_REACH, buriedLayer, 0)),
                BlockPredicate.solid(new Vec3i(-VOLCANO_BASE_REACH, buriedLayer, 0)),
                BlockPredicate.solid(new Vec3i(0, buriedLayer, VOLCANO_BASE_REACH)),
                BlockPredicate.solid(new Vec3i(0, buriedLayer, -VOLCANO_BASE_REACH)));
    }

    private static ResourceKey<ConfiguredFeature<?, ?>> configuredKey(String name) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath(ExtraBiomes.MOD_ID, "tropical/" + name));
    }

    private static ResourceKey<PlacedFeature> placedKey(String name) {
        return ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath(ExtraBiomes.MOD_ID, "tropical/" + name));
    }
}
