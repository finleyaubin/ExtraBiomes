package net.winepicfin.extrabiomes.worldgen.features.tropical;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.winepicfin.extrabiomes.ExtraBiomes;

/**
 * Everything the Tropical Island scatters. The surface rules lay a sand beach with turf above it, and each plant
 * picks its zone by the ground it needs: palms and dead bushes on the beach, a grove of palms and jungle trees inland.
 * <p>
 * Kept to templates, trees and single blocks so that Bedrock, which has no custom feature code, can match it.
 */
public class TropicalIslandFeatures {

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

    private static ResourceKey<ConfiguredFeature<?, ?>> configuredKey(String name) {
        return ResourceKey.create(Registry.CONFIGURED_FEATURE_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, "tropical/" + name));
    }

    private static ResourceKey<PlacedFeature> placedKey(String name) {
        return ResourceKey.create(Registry.PLACED_FEATURE_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, "tropical/" + name));
    }
}
