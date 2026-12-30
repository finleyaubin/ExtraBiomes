package net.winepicfin.extrabiomes.worldgen.features.moss;

import net.minecraft.core.Registry;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;
import net.minecraft.world.level.levelgen.placement.BlockPredicateFilter;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.winepicfin.extrabiomes.ExtraBiomes;

// Java port of the Bedrock moss features used by tropical_island.
public class MossFeatures {

    public static final ResourceKey<ConfiguredFeature<?, ?>> MOSS_CARPET_KEY = configuredKey("moss_carpet");

    /**
     * extrabiomes:moss/moss_carpet_scatter - places a single {@link Blocks#MOSS_CARPET} on top of
     * whatever block the heightmap finds, guarded by an air check.
     */
    public static final ResourceKey<PlacedFeature> MOSS_CARPET_SCATTER_PLACED_KEY = placedKey("moss_carpet_scatter");

    public static final ResourceKey<ConfiguredFeature<?, ?>> TALL_GRASS_KEY = configuredKey("tall_grass");
    /** Inner air-guarded placement of a single {@link Blocks#GRASS} block - not a top-level decoration by itself. */
    public static final ResourceKey<PlacedFeature> TALL_GRASS_INNER_PLACED_KEY = placedKey("tall_grass_inner");

    public static final ResourceKey<ConfiguredFeature<?, ?>> TALL_GRASS_PATCH_KEY = configuredKey("tall_grass_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> UNDERGROUND_TALL_GRASS_PATCH_KEY = configuredKey("underground_tall_grass_patch");

    /**
     * extrabiomes:moss/tall_grass_scatter - the moorland-style tall-grass scatter (30 tries,
     * xz_spread 8, y_spread 3) reused by this subsystem.
     */
    public static final ResourceKey<PlacedFeature> TALL_GRASS_SCATTER_PLACED_KEY = placedKey("tall_grass_scatter");

    /**
     * extrabiomes:moss/jungle_bush - one vanilla jungle bush per chunk on the surface.
     */
    public static final ResourceKey<PlacedFeature> JUNGLE_BUSH_PLACED_KEY = placedKey("jungle_bush");

    private static ResourceKey<ConfiguredFeature<?, ?>> configuredKey(String name) {
        return ResourceKey.create(Registry.CONFIGURED_FEATURE_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, "moss/" + name));
    }

    private static ResourceKey<PlacedFeature> placedKey(String name) {
        return ResourceKey.create(Registry.PLACED_FEATURE_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, "moss/" + name));
    }
}
