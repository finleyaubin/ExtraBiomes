package net.winepicfin.extrabiomes.worldgen.features.oasis;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.winepicfin.extrabiomes.ExtraBiomes;

/**
 * Surface fossils for Grand Oasis, in the spirit of Soul Sand Valley's exposed bone piles rather
 * than vanilla desert/swamp's buried {@code Feature.FOSSIL} (which generates encased in stone
 * underground and is never visible without digging). Reuses vanilla's own eight
 * {@code minecraft:fossil/spine_*}/{@code skull_*} structure templates - the same bone pieces
 * desert fossils are built from - via the mod's {@link net.winepicfin.extrabiomes.worldgen.features.structurescatter.SingleStructureFeature}
 * infrastructure, but placed directly on the sand heightmap instead of underground.
 */
public class OasisFossilFeatures {

    public static final ResourceKey<ConfiguredFeature<?, ?>> SPINE_1_KEY = configuredKey("spine_1");
    public static final ResourceKey<PlacedFeature> SPINE_1_PLACED_KEY = placedKey("spine_1");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SPINE_2_KEY = configuredKey("spine_2");
    public static final ResourceKey<PlacedFeature> SPINE_2_PLACED_KEY = placedKey("spine_2");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SPINE_3_KEY = configuredKey("spine_3");
    public static final ResourceKey<PlacedFeature> SPINE_3_PLACED_KEY = placedKey("spine_3");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SPINE_4_KEY = configuredKey("spine_4");
    public static final ResourceKey<PlacedFeature> SPINE_4_PLACED_KEY = placedKey("spine_4");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SKULL_1_KEY = configuredKey("skull_1");
    public static final ResourceKey<PlacedFeature> SKULL_1_PLACED_KEY = placedKey("skull_1");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SKULL_2_KEY = configuredKey("skull_2");
    public static final ResourceKey<PlacedFeature> SKULL_2_PLACED_KEY = placedKey("skull_2");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SKULL_3_KEY = configuredKey("skull_3");
    public static final ResourceKey<PlacedFeature> SKULL_3_PLACED_KEY = placedKey("skull_3");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SKULL_4_KEY = configuredKey("skull_4");
    public static final ResourceKey<PlacedFeature> SKULL_4_PLACED_KEY = placedKey("skull_4");

    /**
     * extrabiomes:oasis/select_fossil - the single feature GrandOasis registers via
     * {@code biomeBuilder.addFeature(GenerationStep.Decoration.SURFACE_STRUCTURES, SELECT_FOSSIL_PLACED_KEY)}.
     */
    public static final ResourceKey<ConfiguredFeature<?, ?>> SELECT_FOSSIL_KEY = configuredKey("select_fossil");
    public static final ResourceKey<PlacedFeature> SELECT_FOSSIL_PLACED_KEY = placedKey("select_fossil");

    private static ResourceKey<ConfiguredFeature<?, ?>> configuredKey(String name) {
        return ResourceKey.create(Registry.CONFIGURED_FEATURE_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, "oasis/" + name));
    }

    private static ResourceKey<PlacedFeature> placedKey(String name) {
        return ResourceKey.create(Registry.PLACED_FEATURE_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, "oasis/" + name));
    }
}
