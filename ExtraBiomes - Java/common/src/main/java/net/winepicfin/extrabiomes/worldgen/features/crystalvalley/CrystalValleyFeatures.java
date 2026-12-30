package net.winepicfin.extrabiomes.worldgen.features.crystalvalley;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.winepicfin.extrabiomes.ExtraBiomes;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;

public class CrystalValleyFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(ExtraBiomes.MOD_ID, Registry.FEATURE_REGISTRY);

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

    private static ResourceKey<ConfiguredFeature<?, ?>> featureKey(String name) {
        return ResourceKey.create(Registry.CONFIGURED_FEATURE_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, name));
    }

    private static ResourceKey<PlacedFeature> placedKey(String name) {
        return ResourceKey.create(Registry.PLACED_FEATURE_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, name));
    }
}
