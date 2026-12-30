package net.winepicfin.extrabiomes.worldgen.features.mystic;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.winepicfin.extrabiomes.ExtraBiomes;

/**
 * Java equivalent of Bedrock's mystic_forest.biome.json "sea_material": "extrabiomes:goo"
 * override - see {@link GooConversionFeature} for why this needs a feature rather than a direct
 * per-biome fluid swap. Placed once per column across the chunk (CountPlacement.of(256) is one
 * attempt per each of the 16x16 columns, same idea as vanilla's own FREEZE_TOP_LAYER coverage),
 * anchored to the world surface heightmap so it only ever starts at surface level.
 */
public class MysticFeatures {

    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(ExtraBiomes.MOD_ID, Registry.FEATURE_REGISTRY);

    public static final RegistrySupplier<GooConversionFeature> GOO_CONVERSION_FEATURE =
            FEATURES.register("mystic_goo_conversion", () -> new GooConversionFeature(NoneFeatureConfiguration.CODEC));

    /** Must be called once from the mod's main class, e.g. {@code MysticFeatures.register(modEventBus);}. */
    public static void register() {
        FEATURES.register();
    }

    public static final ResourceKey<ConfiguredFeature<?, ?>> MYSTIC_GOO_KEY = registerKey("mystic_goo_conversion");
    public static final ResourceKey<PlacedFeature> MYSTIC_GOO_PLACED_KEY = createKey("mystic_goo_conversion_placed");

    // Own flower patch rather than vanilla's shared minecraft:forest_flowers/flower_default -
    // MysticForest.java used to call BiomeDefaultFeatures.addForestFlowers/addDefaultFlowers, which
    // wired mystic_forest into those two PlacedFeatures' shared global VEGETAL_DECORATION ordering
    // graph. That graph spans every biome (vanilla, this mod's, and every other mod's) that also
    // uses either feature, and one such combination (mystic_forest plus Biomes We've Gone's
    // coconino_meadow/temperate_grove/ebony_woods) produced a "Feature order cycle found" world-load
    // crash that reordering couldn't resolve (a multi-hop contradiction elsewhere in that huge
    // shared graph, not a direct disagreement with any single biome - see the biome modifiers'
    // ARS_ELEMENTAL comment for the same class of bug). A PlacedFeature only this mod's code ever
    // references can't be pulled into anyone else's ordering graph, so it can never be part of a
    // cross-mod cycle again. Richer palette than either vanilla feature it replaces (includes
    // allium, absent from both).
    public static final ResourceKey<ConfiguredFeature<?, ?>> MYSTIC_FLOWERS_KEY = registerKey("mystic_flowers");
    public static final ResourceKey<PlacedFeature> MYSTIC_FLOWERS_PLACED_KEY = createKey("mystic_flowers_placed");

    // Same reasoning as MYSTIC_FLOWERS_KEY above - swapping the flowers alone didn't clear the
    // cycle (still involved the same 4 biomes afterward), so grass and both mushroom patches -
    // mystic_forest's other remaining vanilla-shared VEGETAL_DECORATION features (forestGrass's
    // patch_grass_forest, defaultMushrooms' brown_mushroom_normal/red_mushroom_normal) - get the
    // same private-feature treatment. Recipes copied from vanilla's real VegetationFeatures/
    // VegetationPlacements (grassPatch/simplePatchConfiguration/getMushroomPlacement helpers,
    // checked against decompiled 1.21.1 bytecode) so behavior matches exactly; only the
    // PlacedFeature identity is now private to this mod.
    public static final ResourceKey<ConfiguredFeature<?, ?>> MYSTIC_GRASS_KEY = registerKey("mystic_grass");
    public static final ResourceKey<PlacedFeature> MYSTIC_GRASS_PLACED_KEY = createKey("mystic_grass_placed");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MYSTIC_BROWN_MUSHROOM_KEY = registerKey("mystic_brown_mushroom");
    public static final ResourceKey<PlacedFeature> MYSTIC_BROWN_MUSHROOM_PLACED_KEY = createKey("mystic_brown_mushroom_placed");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MYSTIC_RED_MUSHROOM_KEY = registerKey("mystic_red_mushroom");
    public static final ResourceKey<PlacedFeature> MYSTIC_RED_MUSHROOM_PLACED_KEY = createKey("mystic_red_mushroom_placed");

    private static ResourceKey<ConfiguredFeature<?, ?>> registerKey(String name) {
        return ResourceKey.create(Registry.CONFIGURED_FEATURE_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, name));
    }

    private static ResourceKey<PlacedFeature> createKey(String name) {
        return ResourceKey.create(Registry.PLACED_FEATURE_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, name));
    }
}
