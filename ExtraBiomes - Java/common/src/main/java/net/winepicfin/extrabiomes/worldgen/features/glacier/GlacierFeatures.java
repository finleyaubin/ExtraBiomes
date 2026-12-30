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

/**
 * Port of the Bedrock "extrabiomes:glacier/*" feature set:
 * <ul>
 *     <li>glacier_ice_feature / glacier_packed_ice_feature / glacier_top_ice_feature -
 *         {@code minecraft:ore_feature} entries that replace stone-family/dirt/sand blocks with
 *         ice, packed ice, and ice respectively, gated on the "glacier" biome tag.</li>
 *     <li>select_snow_drift_feature - a {@code minecraft:weighted_random_feature} between sixteen
 *         snow_drift_N_feature entries (weights 20:10:20:20:10:20:20:20:20:10:10:10:10:10:6:3 for drifts 1-16), each a
 *         {@code minecraft:structure_template_feature}, gated on the broader "frozen" biome tag
 *         (Glacier, ColdMesa/ColdMesaBryce/ColdMesaPlateau, ShatteredTiagaSpikes, TiagaSpikes).
 *         snow_drift_1/2 are the original spiky hash-noise drifts; snow_drift_3-6 (ridge dune,
 *         rounded mound, s-curve wave bank, low broad drift) were added later, generated from a
 *         smooth sine-summed height field (see tools/build_snow_drifts.py) for a more natural,
 *         wind-sculpted look instead of per-voxel jaggedness. snow_drift_7-11 (cornice ridge,
 *         sastrugi field, barchan crescent, moraine drift, giant swirl) extend that with powder
 *         snow, wind-scoured ice and glacial debris; snow_drift_12-15 (twisting spire, breaking
 *         wave, spiral cone, 40-tall giant spire, 150-tall colossal spire) are the tall ones. Java-only for now: generated with
 *         {@code tools/build_snow_drifts.py --java}.</li>
 * </ul>
 * Bedrock source: "ExtraBiomes - Bedrock/packs/BP/features/glacier/*.json" +
 * "ExtraBiomes - Bedrock/packs/BP/feature_rules/glacier/*.json".
 * <p>
 * The snow-drift structures reuse the "structurescatter" subsystem's shared
 * SingleStructureFeature/SingleStructureConfiguration infrastructure rather than defining a new
 * Feature class. Since Feature.RANDOM_SELECTOR's RandomFeatureConfiguration needs a
 * Holder&lt;PlacedFeature&gt; per sub-feature (not a registry key), each sub-feature is built
 * as an unregistered inline holder via {@link PlacementUtils#inlinePlaced} - exactly the pattern
 * vanilla itself uses for its own weighted/degenerate features (see e.g. vanilla's
 * TreePlacements) - rather than going through the CONFIGURED_FEATURE/PLACED_FEATURE registries,
 * which would create a registration-order problem (PLACED_FEATURE bootstrap normally runs after
 * CONFIGURED_FEATURE bootstrap, so a same-pass lookup of a not-yet-registered PlacedFeature would
 * fail).
 * <p>
 * RandomFeatureConfiguration evaluates its weighted entries sequentially (each a raw
 * random.nextFloat() &lt; chance test, not a normalized weight), so the target weight ratios are
 * converted to conditional chances up front: chance_i = w_i / (sum of weights from entry i on).
 */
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
