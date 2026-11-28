package net.winepicfin.extrabiomes.worldgen.features.future;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.BlockPredicateFilter;
import net.minecraft.world.level.levelgen.placement.HeightmapPlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.winepicfin.extrabiomes.ExtraBiomes;
import net.winepicfin.extrabiomes.worldgen.features.structurescatter.ModStructureScatterFeatures;
import net.winepicfin.extrabiomes.worldgen.features.structurescatter.SingleStructureConfiguration;

import java.util.List;

/**
 * Ports Bedrock's two "future" tagged tree structure features - only ever placed by the
 * FutureDesert biome (Bedrock BP feature_rules gate on {@code has_biome_tag "future"}).
 * <p>
 * Bedrock source:
 * <pre>
 * features/tree/future_tree_feature_2.json / future_tree_feature_3.json:
 *   minecraft:structure_template_feature
 *   structure_name: "extrabiomes:2_tall_white_tree" / "extrabiomes:3_tall_white_tree"
 *   constraints: { unburied: {}, block_intersection.block_allowlist: [minecraft:air], grounded: {} }
 *
 * feature_rules/tree/future_tree_feature_2.json / future_tree_feature_3.json:
 *   places_feature: "extrabiomes:tree/future_tree_feature_2" / "_3"
 *   conditions.minecraft:biome_filter: has_biome_tag "future"
 *   distribution: iterations 1, scatter_chance 10, x/z uniform [0,16],
 *                 y = query.heightmap(worldx, worldz) (i.e. directly on the surface, no offset)
 * </pre>
 * Despite the name "tree", both converted structures ({@code dump_structure.py}) turn out to be
 * small hand-built shapes made purely of {@code minecraft:azalea_leaves} + a single
 * {@code minecraft:end_rod} (no log/trunk block at all) - 2 blocks tall and 3 blocks tall
 * respectively. That is exactly what is ported here; nothing was substituted or guessed.
 * <p>
 * Mapping notes:
 * <ul>
 *   <li>{@code structure_name} -> the converted .nbt at
 *       data/extrabiomes/structures/future/2_tall_white_tree.nbt and .../3_tall_white_tree.nbt,
 *       reusing the shared {@link net.winepicfin.extrabiomes.worldgen.features.structurescatter.SingleStructureFeature}
 *       / {@link SingleStructureConfiguration} infrastructure (this is a raw
 *       {@code minecraft:structure_template_feature}, not a proceduraly-grown tree, so
 *       {@code Feature.TREE}/{@code TreeConfiguration} do not apply here - there is no
 *       trunk/foliage placer shape to reproduce).</li>
 *   <li>No {@code facing_direction} is specified on either Bedrock feature -> random rotation
 *       ({@link SingleStructureConfiguration}'s default, {@code Optional.empty()}).</li>
 *   <li>{@code y = heightmap(worldx, worldz)} -> {@link HeightmapPlacement#onHeightmap(Heightmap.Types)} on
 *       {@code OCEAN_FLOOR_WG}; the air-only predicate covers Bedrock's air-intersection constraint, so a tree
 *       can't land in water or cut into a circuit chip (which that heightmap doesn't see).</li>
 *   <li>{@code iterations: 1}, {@code x/z uniform [0,16]} -> {@link InSquarePlacement#spread()}
 *       (once per chunk, spread across it).</li>
 *   <li>{@code scatter_chance: 10} -> deliberately made a little more common than Bedrock's.</li>
 *   <li>{@code has_biome_tag "future"} -> intentionally NOT baked in here; per project convention
 *       the biome-wiring pass adds these PlacedFeatures to FutureDesert directly via
 *       {@code biomeBuilder.addFeature(...)}, and {@link BiomeFilter#biome()} (included below) is
 *       what makes that per-biome registration take effect during generation.</li>
 * </ul>
 */
public class FutureTreeFeatures {
    public static final ResourceKey<ConfiguredFeature<?, ?>> FUTURE_TREE_2_KEY =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath(ExtraBiomes.MOD_ID, "future_tree_2"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> FUTURE_TREE_3_KEY =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath(ExtraBiomes.MOD_ID, "future_tree_3"));

    /** These are the keys the biome-wiring pass should addFeature(...) with. */
    public static final ResourceKey<PlacedFeature> FUTURE_TREE_2_PLACED_KEY =
            ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath(ExtraBiomes.MOD_ID, "future_tree_2"));
    public static final ResourceKey<PlacedFeature> FUTURE_TREE_3_PLACED_KEY =
            ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath(ExtraBiomes.MOD_ID, "future_tree_3"));

    private static final int CHUNKS_PER_TREE = 7;

    public static void bootstrapConfigured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        context.register(FUTURE_TREE_2_KEY, new ConfiguredFeature<>(
                ModStructureScatterFeatures.SINGLE_STRUCTURE.get(),
                new SingleStructureConfiguration(ResourceLocation.fromNamespaceAndPath(ExtraBiomes.MOD_ID, "future/2_tall_white_tree"))
        ));
        context.register(FUTURE_TREE_3_KEY, new ConfiguredFeature<>(
                ModStructureScatterFeatures.SINGLE_STRUCTURE.get(),
                new SingleStructureConfiguration(ResourceLocation.fromNamespaceAndPath(ExtraBiomes.MOD_ID, "future/3_tall_white_tree"))
        ));
    }

    public static void bootstrapPlaced(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configuredFeatures = context.lookup(Registries.CONFIGURED_FEATURE);

        context.register(FUTURE_TREE_2_PLACED_KEY, new PlacedFeature(
                configuredFeatures.getOrThrow(FUTURE_TREE_2_KEY),
                List.of(
                        RarityFilter.onAverageOnceEvery(CHUNKS_PER_TREE),
                        InSquarePlacement.spread(),
                        HeightmapPlacement.onHeightmap(Heightmap.Types.OCEAN_FLOOR_WG),
                        BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE),
                        BiomeFilter.biome()
                )
        ));
        context.register(FUTURE_TREE_3_PLACED_KEY, new PlacedFeature(
                configuredFeatures.getOrThrow(FUTURE_TREE_3_KEY),
                List.of(
                        RarityFilter.onAverageOnceEvery(CHUNKS_PER_TREE),
                        InSquarePlacement.spread(),
                        HeightmapPlacement.onHeightmap(Heightmap.Types.OCEAN_FLOOR_WG),
                        BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE),
                        BiomeFilter.biome()
                )
        ));
    }
}
