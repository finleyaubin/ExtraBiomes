package net.winepicfin.extrabiomes.worldgen.features.floatingjungle;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.winepicfin.extrabiomes.ExtraBiomes;

public class FloatingJungleFeatures {
    public static final ResourceKey<ConfiguredFeature<?, ?>> SELECT_ISLAND_KEY = configuredKey("select_floating_island");
    public static final ResourceKey<PlacedFeature> SELECT_ISLAND_PLACED_KEY = placedKey("select_floating_island");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SELECT_GIANT_TREE_KEY = configuredKey("select_giant_jungle_tree");
    public static final ResourceKey<PlacedFeature> SELECT_GIANT_TREE_PLACED_KEY = placedKey("select_giant_jungle_tree");

    private static ResourceKey<ConfiguredFeature<?, ?>> configuredKey(String name) {
        return ResourceKey.create(Registry.CONFIGURED_FEATURE_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, name));
    }

    private static ResourceKey<PlacedFeature> placedKey(String name) {
        return ResourceKey.create(Registry.PLACED_FEATURE_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, name));
    }
}
