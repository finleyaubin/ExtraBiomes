package net.winepicfin.extrabiomes.worldgen.features.crystalvalley;

import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.data.worldgen.placement.TreePlacements;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.random.WeightedList;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerBedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.blockpredicates.SolidPredicate;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.configurations.RandomFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.WeightedPlacedFeature;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.BlockPredicateFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightmapPlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.RandomOffsetPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraft.world.level.levelgen.placement.SurfaceWaterDepthFilter;
import net.winepicfin.extrabiomes.ExtraBiomes;
import net.winepicfin.extrabiomes.block.ModBlocks;
import net.winepicfin.extrabiomes.worldgen.ModConfigureFeatures;
import net.winepicfin.extrabiomes.worldgen.features.mushroom.MushroomFeatures;
import net.winepicfin.extrabiomes.worldgen.features.structurescatter.ModStructureScatterFeatures;
import net.winepicfin.extrabiomes.worldgen.features.structurescatter.SingleStructureConfiguration;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;

import java.util.List;
import java.util.Optional;

public class CrystalValleyFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(ExtraBiomes.MOD_ID, Registries.FEATURE);

    public static final RegistrySupplier<CrystalClusterFeature> CRYSTAL_CLUSTER_FEATURE =
            FEATURES.register("crystal_cluster", () -> new CrystalClusterFeature(CrystalClusterFeature.Configuration.CODEC));

    public static void register() {
        FEATURES.register();
    }

    public static final ResourceKey<ConfiguredFeature<?, ?>> CRYSTAL_SPIRE_KEY = featureKey("crystal_spire");
    public static final ResourceKey<ConfiguredFeature<?, ?>> QUARTZ_SPIRE_KEY = featureKey("quartz_spire");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CRYSTAL_OUTCROP_KEY = featureKey("crystal_outcrop");
    public static final ResourceKey<ConfiguredFeature<?, ?>> OBELISK_KEY = featureKey("crystal_valley_obelisk");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MUSHROOM_TREE_KEY = featureKey("crystal_valley_mushroom_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLOSSOM_TREE_KEY = featureKey("crystal_valley_blossom_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FLOWERS_KEY = featureKey("crystal_valley_flowers");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SMALL_MUSHROOMS_KEY = featureKey("crystal_valley_small_mushrooms");
    public static final ResourceKey<ConfiguredFeature<?, ?>> WATER_BED_KEY = featureKey("crystal_valley_water_bed");
    public static final ResourceKey<ConfiguredFeature<?, ?>> UNDERGROWTH_KEY = featureKey("crystal_valley_undergrowth");

    public static final ResourceKey<PlacedFeature> CRYSTAL_SPIRES_PLACED_KEY = placedKey("crystal_spires");
    public static final ResourceKey<PlacedFeature> QUARTZ_SPIRES_PLACED_KEY = placedKey("quartz_spires");
    public static final ResourceKey<PlacedFeature> CRYSTAL_OUTCROPS_PLACED_KEY = placedKey("crystal_outcrops");
    public static final ResourceKey<PlacedFeature> OBELISKS_PLACED_KEY = placedKey("crystal_valley_obelisks");
    public static final ResourceKey<PlacedFeature> MUSHROOM_TREES_PLACED_KEY = placedKey("crystal_valley_mushroom_trees");
    public static final ResourceKey<PlacedFeature> BLOSSOM_TREES_PLACED_KEY = placedKey("crystal_valley_blossom_trees");
    public static final ResourceKey<PlacedFeature> FLOWERS_PLACED_KEY = placedKey("crystal_valley_flowers");
    public static final ResourceKey<PlacedFeature> SMALL_MUSHROOMS_PLACED_KEY = placedKey("crystal_valley_small_mushrooms");
    public static final ResourceKey<PlacedFeature> WATER_BED_PLACED_KEY = placedKey("crystal_valley_water_bed");
    public static final ResourceKey<PlacedFeature> UNDERGROWTH_PLACED_KEY = placedKey("crystal_valley_undergrowth");

    private static final int CHUNKS_PER_SPIRE = 6;
    private static final int CHUNKS_PER_QUARTZ_SPIRE = 12;
    private static final int CHUNKS_PER_OBELISK = 160;
    private static final int OBELISK_FOUNDATION_DEPTH = 4;
    private static final int OBELISK_BASE_REACH = 3;
    private static final int MAX_OUTCROPS_PER_CHUNK = 1;
    private static final int CHUNKS_PER_HUGE_MUSHROOM = 3;
    private static final int CHUNKS_PER_BLOSSOM_TREE = 3;
    private static final int FLOWER_PATCHES_PER_CHUNK = 4;
    private static final int FLOWERS_PER_PATCH = 64;
    private static final int SMALL_MUSHROOM_PATCHES_PER_CHUNK = 3;
    private static final int SMALL_MUSHROOMS_PER_PATCH = 12;
    private static final int WATER_BED_PATCHES_PER_CHUNK = 3;
    private static final int WATER_BED_PLANTS_PER_PATCH = 24;
    private static final int UNDERGROWTH_PATCHES_PER_CHUNK = 8;
    private static final int PLANTS_PER_UNDERGROWTH_PATCH = 32;

    public static void bootstrapConfigured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        BlockState amethyst = Blocks.AMETHYST_BLOCK.defaultBlockState();
        BlockState purpleGlass = Blocks.STAINED_GLASS.purple().defaultBlockState();
        BlockState magentaGlass = Blocks.STAINED_GLASS.magenta().defaultBlockState();
        BlockState quartz = Blocks.QUARTZ_BLOCK.defaultBlockState();
        BlockState whiteGlass = Blocks.STAINED_GLASS.white().defaultBlockState();
        BlockState bud = Blocks.AMETHYST_CLUSTER.defaultBlockState();

        context.register(CRYSTAL_SPIRE_KEY, new ConfiguredFeature<>(CRYSTAL_CLUSTER_FEATURE.get(), new CrystalClusterFeature.Configuration(
                amethyst, Blocks.PEARLESCENT_FROGLIGHT.defaultBlockState(), List.of(amethyst, purpleGlass, magentaGlass), bud,
                13, 22, 2.8F, 3, 5, 8)));
        context.register(QUARTZ_SPIRE_KEY, new ConfiguredFeature<>(CRYSTAL_CLUSTER_FEATURE.get(), new CrystalClusterFeature.Configuration(
                quartz, Blocks.SEA_LANTERN.defaultBlockState(), List.of(quartz, whiteGlass, Blocks.SMOOTH_QUARTZ.defaultBlockState()), bud,
                13, 22, 2.8F, 3, 5, 4)));
        context.register(CRYSTAL_OUTCROP_KEY, new ConfiguredFeature<>(CRYSTAL_CLUSTER_FEATURE.get(), new CrystalClusterFeature.Configuration(
                amethyst, amethyst, List.of(amethyst, amethyst, purpleGlass), bud,
                3, 6, 1.0F, 1, 3, 4)));
        context.register(OBELISK_KEY, new ConfiguredFeature<>(ModStructureScatterFeatures.SINGLE_STRUCTURE.get(), new SingleStructureConfiguration(
                ResourceLocation.fromNamespaceAndPath(ExtraBiomes.MOD_ID, "crystal_valley/obelisk"),
                Optional.empty(), -OBELISK_FOUNDATION_DEPTH, true)));

        HolderGetter<PlacedFeature> placedFeatures = context.lookup(Registries.PLACED_FEATURE);
        // Each chance only applies to what the entries above it passed over: 45% purple, 30% blue, 15% cyan, 10% white.
        context.register(MUSHROOM_TREE_KEY, new ConfiguredFeature<>(Feature.RANDOM_SELECTOR, new RandomFeatureConfiguration(
                List.of(
                        new WeightedPlacedFeature(placedFeatures.getOrThrow(MushroomFeatures.HUGE_PURPLE_MUSHROOM_PLACED_KEY), 45f / 100f),
                        new WeightedPlacedFeature(placedFeatures.getOrThrow(MushroomFeatures.HUGE_BLUE_MUSHROOM_PLACED_KEY), 30f / 55f),
                        new WeightedPlacedFeature(placedFeatures.getOrThrow(MushroomFeatures.HUGE_CYAN_MUSHROOM_PLACED_KEY), 15f / 25f)
                ),
                placedFeatures.getOrThrow(MushroomFeatures.HUGE_WHITE_MUSHROOM_PLACED_KEY))));

        context.register(BLOSSOM_TREE_KEY, new ConfiguredFeature<>(Feature.RANDOM_SELECTOR, new RandomFeatureConfiguration(
                List.of(new WeightedPlacedFeature(placedFeatures.getOrThrow(TreePlacements.CHERRY_BEES_005), 0.5F)),
                PlacementUtils.inlinePlaced(context.lookup(Registries.CONFIGURED_FEATURE).getOrThrow(ModConfigureFeatures.MYSTIC_SELECT_KEY)))));

        context.register(FLOWERS_KEY, new ConfiguredFeature<>(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(new WeightedStateProvider(flowers()))));
        context.register(SMALL_MUSHROOMS_KEY, new ConfiguredFeature<>(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(new WeightedStateProvider(WeightedList.<BlockState>builder()
                .add(ModBlocks.PURPLE_MUSHROOM.get().defaultBlockState(), 3)
                .add(ModBlocks.BLUE_MUSHROOM.get().defaultBlockState(), 3)
                .add(ModBlocks.CYAN_MUSHROOM.get().defaultBlockState(), 2)
                .add(ModBlocks.WHITE_MUSHROOM.get().defaultBlockState(), 1)))));
        context.register(WATER_BED_KEY, new ConfiguredFeature<>(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(new WeightedStateProvider(WeightedList.<BlockState>builder()
                .add(Blocks.SEAGRASS.defaultBlockState(), 6)
                .add(Blocks.MEDIUM_AMETHYST_BUD.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true), 1)
                .add(Blocks.AMETHYST_CLUSTER.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true), 1)))));
        context.register(UNDERGROWTH_KEY, new ConfiguredFeature<>(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(new WeightedStateProvider(WeightedList.<BlockState>builder()
                .add(Blocks.SHORT_GRASS.defaultBlockState(), 6)
                .add(Blocks.FERN.defaultBlockState(), 3)
                .add(Blocks.TALL_GRASS.defaultBlockState(), 2)
                .add(Blocks.LARGE_FERN.defaultBlockState(), 1)
                .add(Blocks.BUSH.defaultBlockState(), 1)))));
    }

    private static WeightedList.Builder<BlockState> flowers() {
        WeightedList.Builder<BlockState> flowers = WeightedList.<BlockState>builder()
                .add(Blocks.ALLIUM.defaultBlockState(), 7)
                .add(Blocks.AZURE_BLUET.defaultBlockState(), 4)
                .add(Blocks.CORNFLOWER.defaultBlockState(), 4)
                .add(Blocks.LILAC.defaultBlockState(), 3)
                .add(Blocks.FIREFLY_BUSH.defaultBlockState(), 1);
        for (int petals : FlowerBedBlock.AMOUNT.getPossibleValues()) {
            for (Direction facing : Direction.Plane.HORIZONTAL) {
                flowers.add(Blocks.PINK_PETALS.defaultBlockState().setValue(FlowerBedBlock.AMOUNT, petals).setValue(FlowerBedBlock.FACING, facing), 1);
            }
        }
        return flowers;
    }

    public static void bootstrapPlaced(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configuredFeatures = context.lookup(Registries.CONFIGURED_FEATURE);

        PlacementUtils.register(context, CRYSTAL_SPIRES_PLACED_KEY, configuredFeatures.getOrThrow(CRYSTAL_SPIRE_KEY), oneSpireEvery(CHUNKS_PER_SPIRE));
        PlacementUtils.register(context, QUARTZ_SPIRES_PLACED_KEY, configuredFeatures.getOrThrow(QUARTZ_SPIRE_KEY), oneSpireEvery(CHUNKS_PER_QUARTZ_SPIRE));

        PlacementUtils.register(context, CRYSTAL_OUTCROPS_PLACED_KEY, configuredFeatures.getOrThrow(CRYSTAL_OUTCROP_KEY),
                List.of(
                        CountPlacement.of(UniformInt.of(0, MAX_OUTCROPS_PER_CHUNK)),
                        InSquarePlacement.spread(),
                        HeightmapPlacement.onHeightmap(Heightmap.Types.WORLD_SURFACE_WG),
                        BiomeFilter.biome()));

        PlacementUtils.register(context, OBELISKS_PLACED_KEY, configuredFeatures.getOrThrow(OBELISK_KEY),
                List.of(
                        RarityFilter.onAverageOnceEvery(CHUNKS_PER_OBELISK),
                        InSquarePlacement.spread(),
                        HeightmapPlacement.onHeightmap(Heightmap.Types.WORLD_SURFACE_WG),
                        BlockPredicateFilter.forPredicate(obeliskCornersReachGround()),
                        BiomeFilter.biome()));

        // Not routed through ModTags.Biomes.GETS_MUSHROOM_ISLAND_FEATURES: its javadoc explains the feature-order cycle.
        PlacementUtils.register(context, MUSHROOM_TREES_PLACED_KEY, configuredFeatures.getOrThrow(MUSHROOM_TREE_KEY),
                List.of(
                        RarityFilter.onAverageOnceEvery(CHUNKS_PER_HUGE_MUSHROOM),
                        InSquarePlacement.spread(),
                        SurfaceWaterDepthFilter.forMaxDepth(0),
                        // The live heightmap, unlike the _WG ones, sees the crystals, so the soil check keeps mushrooms off them.
                        HeightmapPlacement.onHeightmap(Heightmap.Types.OCEAN_FLOOR),
                        BlockPredicateFilter.forPredicate(BlockPredicate.matchesTag(Direction.DOWN.getUnitVec3i(), BlockTags.SUBSTRATE_OVERWORLD)),
                        BiomeFilter.biome()));

        PlacementUtils.register(context, BLOSSOM_TREES_PLACED_KEY, configuredFeatures.getOrThrow(BLOSSOM_TREE_KEY),
                VegetationPlacements.treePlacement(RarityFilter.onAverageOnceEvery(CHUNKS_PER_BLOSSOM_TREE), ModBlocks.MYSTIC_SAPLING.get()));

        PlacementUtils.register(context, FLOWERS_PLACED_KEY, configuredFeatures.getOrThrow(FLOWERS_KEY),
                plantPatches(FLOWER_PATCHES_PER_CHUNK, FLOWERS_PER_PATCH));
        PlacementUtils.register(context, SMALL_MUSHROOMS_PLACED_KEY, configuredFeatures.getOrThrow(SMALL_MUSHROOMS_KEY),
                plantPatches(SMALL_MUSHROOM_PATCHES_PER_CHUNK, SMALL_MUSHROOMS_PER_PATCH));
        PlacementUtils.register(context, WATER_BED_PLACED_KEY, configuredFeatures.getOrThrow(WATER_BED_KEY),
                List.of(
                        CountPlacement.of(WATER_BED_PATCHES_PER_CHUNK),
                        InSquarePlacement.spread(),
                        HeightmapPlacement.onHeightmap(Heightmap.Types.OCEAN_FLOOR),
                        BiomeFilter.biome(),
                        CountPlacement.of(WATER_BED_PLANTS_PER_PATCH),
                        RandomOffsetPlacement.ofTriangle(7, 2),
                        BlockPredicateFilter.forPredicate(BlockPredicate.matchesBlocks(Blocks.WATER))));
        PlacementUtils.register(context, UNDERGROWTH_PLACED_KEY, configuredFeatures.getOrThrow(UNDERGROWTH_KEY),
                plantPatches(UNDERGROWTH_PATCHES_PER_CHUNK, PLANTS_PER_UNDERGROWTH_PATCH));
    }

    private static List<PlacementModifier> oneSpireEvery(int chunks) {
        return List.of(
                RarityFilter.onAverageOnceEvery(chunks),
                InSquarePlacement.spread(),
                HeightmapPlacement.onHeightmap(Heightmap.Types.WORLD_SURFACE_WG),
                BiomeFilter.biome());
    }

    private static List<PlacementModifier> plantPatches(int patchesPerChunk, int plantsPerPatch) {
        return List.of(
                CountPlacement.of(patchesPerChunk),
                InSquarePlacement.spread(),
                HeightmapPlacement.onHeightmap(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES),
                BiomeFilter.biome(),
                CountPlacement.of(plantsPerPatch),
                RandomOffsetPlacement.ofTriangle(7, 3),
                BlockPredicateFilter.forPredicate(BlockPredicate.allOf(
                        BlockPredicate.ONLY_IN_AIR_PREDICATE,
                        BlockPredicate.matchesTag(Direction.DOWN.getUnitVec3i(), BlockTags.SUBSTRATE_OVERWORLD))));
    }

    private static BlockPredicate obeliskCornersReachGround() {
        int reach = OBELISK_BASE_REACH;
        return BlockPredicate.allOf(
                new SolidPredicate(new Vec3i(reach, -OBELISK_FOUNDATION_DEPTH, reach)),
                new SolidPredicate(new Vec3i(reach, -OBELISK_FOUNDATION_DEPTH, -reach)),
                new SolidPredicate(new Vec3i(-reach, -OBELISK_FOUNDATION_DEPTH, reach)),
                new SolidPredicate(new Vec3i(-reach, -OBELISK_FOUNDATION_DEPTH, -reach)),
                new SolidPredicate(new Vec3i(0, -1, 0)));
    }

    private static ResourceKey<ConfiguredFeature<?, ?>> featureKey(String name) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath(ExtraBiomes.MOD_ID, name));
    }

    private static ResourceKey<PlacedFeature> placedKey(String name) {
        return ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath(ExtraBiomes.MOD_ID, name));
    }
}
