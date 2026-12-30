package net.winepicfin.extrabiomes.worldgen.features.glacier;

import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.feature.LakeFeature;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.core.Registry;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.RandomFeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.winepicfin.extrabiomes.ExtraBiomes;
import net.winepicfin.extrabiomes.worldgen.features.structurescatter.SingleStructureConfiguration;

// Java port of the Bedrock "extrabiomes:glacier/*" feature set.
public class GlacierFeatures {

    public static final ResourceKey<ConfiguredFeature<?, ?>> GLACIER_ICE_KEY =
            configuredKey("glacier_ice");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GLACIER_PACKED_ICE_KEY =
            configuredKey("glacier_packed_ice");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GLACIER_TOP_ICE_KEY =
            configuredKey("glacier_top_ice");

    public static final ResourceKey<PlacedFeature> GLACIER_ICE_PLACED_KEY =
            placedKey("glacier_ice");
    public static final ResourceKey<PlacedFeature> GLACIER_PACKED_ICE_PLACED_KEY =
            placedKey("glacier_packed_ice");
    public static final ResourceKey<PlacedFeature> GLACIER_TOP_ICE_PLACED_KEY =
            placedKey("glacier_top_ice");

    public static final ResourceKey<ConfiguredFeature<?, ?>> SELECT_SNOW_DRIFT_KEY =
            configuredKey("select_snow_drift");
    /** This is the key the biome-wiring pass should addFeature(...) with. */
    public static final ResourceKey<PlacedFeature> SELECT_SNOW_DRIFT_PLACED_KEY =
            placedKey("select_snow_drift");

    public static final ResourceKey<ConfiguredFeature<?, ?>> GLACIER_BLUE_ICE_KEY = configuredKey("glacier_blue_ice");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GLACIER_MAGMA_FISSURE_KEY = configuredKey("glacier_magma_fissure");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GLACIER_LAVA_POOL_KEY = configuredKey("glacier_lava_pool");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GLACIER_MELTWATER_POOL_KEY = configuredKey("glacier_meltwater_pool");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GLACIER_CEILING_LAVAFALL_KEY = configuredKey("glacier_ceiling_lavafall");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GLACIER_ICE_ENCASED_LOOT_KEY = configuredKey("glacier_ice_encased_loot");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GLACIER_CREVASSE_KEY = configuredKey("glacier_crevasse");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GLACIER_FINISH_KEY = configuredKey("glacier_finish");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GLACIER_SNOW_PILLAR_KEY = configuredKey("glacier_snow_pillar");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GLACIER_BASALT_PILLAR_KEY = configuredKey("glacier_basalt_pillar");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GLACIER_MELTWATER_STREAM_KEY = configuredKey("glacier_meltwater_stream");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GLACIER_SURFACE_POND_KEY = configuredKey("glacier_surface_pond");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GLACIER_ERRATIC_KEY = configuredKey("glacier_erratic");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GLACIER_MORAINE_KEY = configuredKey("glacier_moraine");

    public static final ResourceKey<PlacedFeature> GLACIER_BLUE_ICE_PLACED_KEY = placedKey("glacier_blue_ice");
    public static final ResourceKey<PlacedFeature> GLACIER_MAGMA_FISSURE_PLACED_KEY = placedKey("glacier_magma_fissure");
    public static final ResourceKey<PlacedFeature> GLACIER_LAVA_POOL_PLACED_KEY = placedKey("glacier_lava_pool");
    public static final ResourceKey<PlacedFeature> GLACIER_MELTWATER_POOL_PLACED_KEY = placedKey("glacier_meltwater_pool");
    public static final ResourceKey<PlacedFeature> GLACIER_CEILING_LAVAFALL_PLACED_KEY = placedKey("glacier_ceiling_lavafall");
    public static final ResourceKey<PlacedFeature> GLACIER_ICE_ENCASED_LOOT_PLACED_KEY = placedKey("glacier_ice_encased_loot");
    public static final ResourceKey<PlacedFeature> GLACIER_CREVASSE_PLACED_KEY = placedKey("glacier_crevasse");
    public static final ResourceKey<PlacedFeature> GLACIER_FINISH_PLACED_KEY = placedKey("glacier_finish");
    public static final ResourceKey<PlacedFeature> GLACIER_SNOW_PILLAR_PLACED_KEY = placedKey("glacier_snow_pillar");
    public static final ResourceKey<PlacedFeature> GLACIER_BASALT_PILLAR_PLACED_KEY = placedKey("glacier_basalt_pillar");
    public static final ResourceKey<PlacedFeature> GLACIER_MELTWATER_STREAM_PLACED_KEY = placedKey("glacier_meltwater_stream");
    public static final ResourceKey<PlacedFeature> GLACIER_SURFACE_POND_PLACED_KEY = placedKey("glacier_surface_pond");
    public static final ResourceKey<PlacedFeature> GLACIER_ERRATIC_PLACED_KEY = placedKey("glacier_erratic");
    public static final ResourceKey<PlacedFeature> GLACIER_MORAINE_PLACED_KEY = placedKey("glacier_moraine");

    public static ConfiguredFeature<?, ?> pool(Block fluid, Block barrier) {
        return new ConfiguredFeature<>(Feature.LAKE,
                new LakeFeature.Configuration(BlockStateProvider.simple(fluid), BlockStateProvider.simple(barrier)));
    }

    private static ResourceKey<ConfiguredFeature<?, ?>> configuredKey(String name) {
        return ResourceKey.create(Registry.CONFIGURED_FEATURE_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, name));
    }

    private static ResourceKey<PlacedFeature> placedKey(String name) {
        return ResourceKey.create(Registry.PLACED_FEATURE_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, name));
    }
}
