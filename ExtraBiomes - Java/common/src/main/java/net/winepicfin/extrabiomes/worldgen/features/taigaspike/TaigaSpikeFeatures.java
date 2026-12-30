package net.winepicfin.extrabiomes.worldgen.features.taigaspike;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.BlockPredicateFilter;
import net.minecraft.world.level.levelgen.placement.HeightmapPlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RandomOffsetPlacement;
import net.winepicfin.extrabiomes.ExtraBiomes;
import net.winepicfin.extrabiomes.worldgen.features.structurescatter.SingleStructureConfiguration;

/**
 * Port of Bedrock's "taiga_spike" subsystem, converted from:
 * <pre>
 * features/taiga_spike/select_spike.json (minecraft:weighted_random_feature):
 *   weighted 1:1:7 between taiga_spike/spike_1 / spike_2 / spike_3
 * features/taiga_spike/spike_{1,2,3}.json (minecraft:structure_template_feature):
 *   structure_name: "extrabiomes:ice_spikes/{1,2,3}"
 *   constraints.block_intersection.block_allowlist:
 *     [air, water, snow_layer, grass_block, snow, dirt, stone]
 * feature_rules/taiga_spike/taiga_spike_feature.json:
 *   biome_filter: all_of has_biome_tag taiga + frozen + mutated (i.e. Shattered/Ice Spikes taiga)
 *   distribution: iterations 1, x/z uniform [0,16],
 *                 y = query.above_top_solid(worldx, worldz) + uniform[-13, -4]
 * </pre>
 *
 * WHY THIS WAS PORTED RATHER THAN KEPT AS THE VANILLA STAND-IN:
 * dump_structure.py on the three converted .mcstructure files shows they are small, fully
 * hand-authored packed_ice + snow_layer shapes (spike_1: 7x44x7, spike_2: 7x76x7, spike_3: 5x14x5),
 * not vanilla's procedurally-generated {@code Feature.ICE_SPIKE} column (which uses a randomized
 * per-placement radius/height algorithm with no fixed silhouette). Bedrock also intentionally biases
 * heavily toward the small spike_3 shape (weight 7 of 9) with the two larger, more elaborate shapes
 * (spike_1, spike_2 - the latter taller than any vanilla ice spike ever generates) as rare accents.
 * That's a meaningfully different, authored visual identity from vanilla's uniform noise-based spikes,
 * so it is ported properly here rather than left as the vanilla {@code minecraft:ice_spike} stand-in.
 * <p>
 * Each structure was converted with tools/mc2java.py into
 * data/extrabiomes/structures/taigaspike/spike_{1,2,3}.nbt (block ids minecraft:packed_ice and
 * minecraft:snow_layer both map cleanly - zero warnings from the converter).
 * <p>
 * Reuses the shared {@link net.winepicfin.extrabiomes.worldgen.features.structurescatter.SingleStructureFeature}/
 * {@link SingleStructureConfiguration} infra (one ConfiguredFeature per spike variant, random rotation
 * since Bedrock's structure_template_feature entries specify no fixed facing_direction), wrapped in a
 * single vanilla {@link Feature#RANDOM_SELECTOR} ConfiguredFeature for the 1:1:7 weighting (as a
 * sequential-trial chain: spike_1 chance 1/9, spike_2 chance (1/9)/(8/9)=1/8 conditional on spike_1
 * not being chosen, spike_3 as the guaranteed RANDOM_SELECTOR default - this reproduces the exact
 * same 1:1:7 marginal probabilities as Bedrock's true weighted pick, the same trick already used by
 * StonePillarsFeature/BoulderFeatures/MesaFeatures/MushroomFeatures in this codebase).
 * <p>
 * Bedrock's y = above_top_solid + uniform[-13, -4] (a *range* of embed depths, unlike stone_pillars'
 * fixed -5) is reproduced with {@code HeightmapPlacement.onHeightmap(WORLD_SURFACE_WG)} followed by
 * {@code RandomOffsetPlacement.vertical(UniformInt.of(-13, -4))} - groundOffset in
 * SingleStructureConfiguration is left at 0 for all three variants since the vertical randomness is
 * handled by the placement modifier instead.
 * <p>
 * Bedrock's constraints.block_intersection.block_allowlist [air, water, snow_layer, grass_block, snow,
 * dirt, stone] is approximated with a BlockPredicateFilter testing the block at the (randomized)
 * placement origin itself against that same block list - this list is broad enough (essentially "any
 * common taiga surface/near-surface block") that it is a light touch rather than a hard restriction,
 * matching Bedrock's intent of "don't stamp a spike through a cave/structure/water body unexpectedly".
 */
public class TaigaSpikeFeatures {

    public static final ResourceKey<ConfiguredFeature<?, ?>> SELECT_TAIGA_SPIKE_KEY =
            ResourceKey.create(Registry.CONFIGURED_FEATURE_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, "select_taiga_spike"));
    public static final ResourceKey<PlacedFeature> TAIGA_SPIKE_PLACED_KEY =
            ResourceKey.create(Registry.PLACED_FEATURE_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, "select_taiga_spike"));

}
