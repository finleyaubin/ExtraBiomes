package net.winepicfin.extrabiomes.worldgen.features.larchforest;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.winepicfin.extrabiomes.ExtraBiomes;

/**
 * Everything the Larch Forest scatters, modelled on the reference photo in issue #388: a dense belt of
 * golden larches with dark spruces (some 2x2 giants) mixed in, open meadow clearings dotted with young conifers,
 * mossy rocks and a patchy first dusting of snow. Ground the ice sheet left behind shows through as erratic
 * boulders and kettle lakes. The dry grass tufts of the 26.x original don't exist in 1.20.1.
 */
public class LarchForestFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(ExtraBiomes.MOD_ID, Registry.FEATURE_REGISTRY);

    public static final RegistrySupplier<SnowPatchFeature> SNOW_PATCH_FEATURE =
            FEATURES.register("snow_patch", () -> new SnowPatchFeature(NoneFeatureConfiguration.CODEC));

    public static void register() {
        FEATURES.register();
    }

    public static final ResourceKey<ConfiguredFeature<?, ?>> TALL_LARCH_KEY = configuredKey("tall_larch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> YOUNG_LARCH_KEY = configuredKey("young_larch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> YOUNG_SPRUCE_KEY = configuredKey("young_spruce");
    public static final ResourceKey<ConfiguredFeature<?, ?>> TREES_KEY = configuredKey("larch_forest_trees");
    public static final ResourceKey<ConfiguredFeature<?, ?>> YOUNG_TREES_KEY = configuredKey("larch_forest_young_trees");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SNOW_PATCH_KEY = configuredKey("larch_forest_snow_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ERRATIC_KEY = configuredKey("larch_forest_erratic");
    public static final ResourceKey<ConfiguredFeature<?, ?>> KETTLE_LAKE_KEY = configuredKey("larch_forest_kettle_lake");

    public static final ResourceKey<PlacedFeature> TREES_PLACED_KEY = placedKey("larch_forest_trees");
    public static final ResourceKey<PlacedFeature> YOUNG_TREES_PLACED_KEY = placedKey("larch_forest_young_trees");
    public static final ResourceKey<PlacedFeature> SNOW_PATCH_PLACED_KEY = placedKey("larch_forest_snow_patch");
    public static final ResourceKey<PlacedFeature> MOSSY_ROCK_PLACED_KEY = placedKey("larch_forest_mossy_rock");
    public static final ResourceKey<PlacedFeature> ERRATIC_PLACED_KEY = placedKey("larch_forest_erratic");
    public static final ResourceKey<PlacedFeature> KETTLE_LAKE_PLACED_KEY = placedKey("larch_forest_kettle_lake");

    private static ResourceKey<ConfiguredFeature<?, ?>> configuredKey(String name) {
        return ResourceKey.create(Registry.CONFIGURED_FEATURE_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, name));
    }

    private static ResourceKey<PlacedFeature> placedKey(String name) {
        return ResourceKey.create(Registry.PLACED_FEATURE_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, name));
    }

}
