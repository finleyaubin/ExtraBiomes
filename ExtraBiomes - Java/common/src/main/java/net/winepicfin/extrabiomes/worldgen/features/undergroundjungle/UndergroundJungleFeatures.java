package net.winepicfin.extrabiomes.worldgen.features.undergroundjungle;

import net.minecraft.core.Registry;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.data.worldgen.features.VegetationFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.VegetationPatchConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.winepicfin.extrabiomes.ExtraBiomes;
import net.winepicfin.extrabiomes.worldgen.features.moss.MossFeatures;

/**
 * Java port of the Bedrock "underground_jungle" feature subsystem:
 * <pre>
 * features/underground_jungle/select_moss_or_jungle_tree_feature.json       (minecraft:weighted_random_feature)
 * features/underground_jungle/select_moss_or_jungle_tree_upper_feature.json (minecraft:aggregate_feature)
 * features/underground_jungle/cave_vine_feature.json                       (minecraft:growing_plant_feature)
 * features/underground_jungle/cave_vine_snap_to_ceiling_feature.json       (minecraft:snap_to_surface_feature)
 * features/underground_jungle/grass_floor_feature.json + _upper            (minecraft:vegetation_patch_feature)
 * features/underground_jungle/grass_floor_snap_to_floor_feature.json + _upper (minecraft:snap_to_surface_feature)
 * feature_rules/underground_jungle/jungle_after_surface_cave_vines_feature.json
 * feature_rules/underground_jungle/jungle_surface_grass_floor_feature.json + _upper
 * </pre>
 * Applies to FloatingJungle, FungleJungle, JungleMarsh, JunglePillars, LushMesa, LushMesaBryce and
 * DeepDarkGreen (wiring left to the biome-wiring pass; see class-level {@code addFeature} calls
 * documented below).
 * <p>
 * Not ported from this directory's feature_rules (all reference vanilla-only, non-{@code extrabiomes}
 * features and are out of scope): {@code jungle_after_surface_vines_feature.json} (places vanilla's
 * own {@code minecraft:fixup_vines_position_feature}) and {@code jungle_podzol_floor_feature.json}
 * (places vanilla's own {@code minecraft:optional_podzol_feature} for {@code bamboo}-tagged biomes) -
 * both are Bedrock's stock vanilla-parity feature_rules, not specific to this mod's content.
 * <p>
 * Mapping notes / simplifications:
 * <ul>
 *   <li>{@code cave_vine_feature.json} + its {@code snap_to_ceiling} wrapper -&gt;
 *       {@link CaveVineFeature}, a single custom feature that folds the ceiling search directly in
 *       (see its own javadoc for the height/age/block-weight mapping).</li>
 *   <li>{@code minecraft:optional_fallen_jungle_tree_feature} and
 *       {@code minecraft:jungle_tree_with_cocoa_feature} are Bedrock built-ins with no shipped JSON
 *       body. {@code jungle_tree_with_cocoa_feature} is mapped onto vanilla's own
 *       {@link TreeFeatures#JUNGLE_TREE} (a regular jungle tree that already carries a
 *       {@code CocoaDecorator(0.2F)} - an exact behavioral match). {@code optional_fallen_jungle_tree}
 *       has no vanilla equivalent at all and is approximated by {@link FallenJungleTreeFeature} (see
 *       its javadoc). {@code mega_jungle_tree_feature} reuses vanilla's
 *       {@link TreeFeatures#MEGA_JUNGLE_TREE} directly (already vine-decorated, matching Bedrock's
 *       plain giant jungle tree). {@code bamboo_feature} reuses vanilla's
 *       {@link VegetationFeatures#BAMBOO_NO_PODZOL} (a single bamboo plant with no podzol
 *       side-effect, the closest match to Bedrock's bare bamboo placement).</li>
 *   <li>{@code extrabiomes:custom_moss_patch_feature} (from the "moss" subsystem, referenced here as
 *       {@code select_moss_or_jungle_tree}'s moss entry) is rebuilt fresh in this class rather than
 *       reused from {@link MossFeatures}: that class deliberately left the outer
 *       {@code custom_moss_patch_feature.json} vegetation-patch wrapper out of scope and instead
 *       registered its three {@code custom_moss_select_feature.json} aggregate members
 *       ({@link MossFeatures#TALL_GRASS_PATCH_KEY}, {@link MossFeatures#MOSS_CARPET_KEY}, vanilla
 *       {@link TreeFeatures#JUNGLE_BUSH}) as independent top-level {@code PlacedFeature}s carrying
 *       their own chunk-wide scatter/heightmap-surface placement modifiers - exactly wrong for
 *       nesting inside another patch's single-slot {@code vegetation_feature} (which needs a
 *       no-modifier placement invoked once at an already-chosen underground column; a heightmap
 *       modifier here would send it to the overworld surface). This class instead wraps the same
 *       three underlying <em>configured</em> features (reusing {@link MossFeatures}'s configured
 *       features directly, so no logic is duplicated) with fresh no-modifier placements and combines
 *       them with the new {@link MultiFeature} (a minimal aggregate-feature runner - see its javadoc)
 *       to reproduce {@code custom_moss_select_feature.json}'s "run all three unconditionally"
 *       semantics, then wraps that in a fresh {@link net.minecraft.world.level.levelgen.feature.configurations.VegetationPatchConfiguration}
 *       matching {@code custom_moss_patch_feature.json} exactly.</li>
 *   <li>{@code select_moss_or_jungle_tree_feature.json}'s {@code minecraft:weighted_random_feature}
 *       (mega_jungle_tree 1, optional_fallen_jungle_tree 5, jungle_tree_with_cocoa 10,
 *       custom_moss_patch 9, bamboo 1; total 26) is converted to {@link Feature#RANDOM_SELECTOR} the
 *       same way as other ported subsystems: each entry's chance is {@code weight / (remaining total
 *       from this entry onward)}, which reproduces the same distribution as a true weighted pick and
 *       leaves the last entry (bamboo) with chance 1.0, usable directly as the mandatory default.</li>
 *   <li>{@code select_moss_or_jungle_tree_upper_feature.json}'s {@code minecraft:aggregate_feature}
 *       (fallen tree + cocoa tree + moss patch, all unconditional, no bamboo/mega tree) is likewise
 *       built with {@link MultiFeature}.</li>
 *   <li>Both {@code grass_floor_feature.json} variants' {@code minecraft:snap_to_surface_feature}
 *       wrapper is folded into {@link VegetationPatchConfiguration}'s own {@code surface}/
 *       {@code vertical_range} floor search, per project convention (see e.g. {@code MushroomFeatures}
 *       / {@code BoulderFeatures}). Both {@code replaceable_blocks} lists are ported as block tags;
 *       Bedrock's separate {@code cave_vines}/{@code cave_vines_body_with_berries}/
 *       {@code cave_vines_head_with_berries} block ids all collapse onto Java's two
 *       {@link Blocks#CAVE_VINES} (head)/{@link Blocks#CAVE_VINES_PLANT} (body) blocks (the "with
 *       berries" distinction is just a boolean block-state in Java), so {@code grass_floor_upper}'s
 *       replaceable list (which lists only the berry variants, not the plain head/body ids) is
 *       approximated by tagging the whole head/body block pair - a minor over-approximation noted
 *       here rather than silently.</li>
 * </ul>
 * <p>
 * Biome wiring (left to the separate wiring pass, not touched by this class):
 * <pre>
 * biomeBuilder.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, UndergroundJungleFeatures.GRASS_FLOOR_PLACED_KEY);
 * biomeBuilder.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, UndergroundJungleFeatures.GRASS_FLOOR_UPPER_PLACED_KEY);
 * biomeBuilder.addFeature(GenerationStep.Decoration.UNDERGROUND_DECORATION, UndergroundJungleFeatures.CAVE_VINE_PLACED_KEY);
 * </pre>
 */
public class UndergroundJungleFeatures {

    // Custom Feature<?> implementations must be registered in Registry.FEATURE_REGISTRY (mirrors MoorlandFeatures) so their codec has a stable registry name for datagen.
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(ExtraBiomes.MOD_ID, Registry.FEATURE_REGISTRY);

    public static final RegistrySupplier<CaveVineFeature> CAVE_VINE_FEATURE =
            FEATURES.register("underground_jungle_cave_vine", () -> new CaveVineFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistrySupplier<FallenJungleTreeFeature> FALLEN_JUNGLE_TREE_FEATURE =
            FEATURES.register("underground_jungle_fallen_jungle_tree", () -> new FallenJungleTreeFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistrySupplier<MultiFeature> MULTI_FEATURE =
            FEATURES.register("underground_jungle_multi", () -> new MultiFeature(MultiFeatureConfiguration.CODEC));
    public static final RegistrySupplier<GrassFloorPatchFeature> GRASS_FLOOR_FEATURE =
            FEATURES.register("underground_jungle_grass_floor", () -> new GrassFloorPatchFeature(VegetationPatchConfiguration.CODEC));

    /** Must be called once from the mod's main class, e.g. {@code UndergroundJungleFeatures.register(modEventBus);}. */
    public static void register() {
        FEATURES.register();
    }

    public static final TagKey<Block> GRASS_FLOOR_REPLACEABLE =
            tagKey("underground_jungle_grass_floor_replaceable");
    public static final TagKey<Block> GRASS_FLOOR_UPPER_REPLACEABLE =
            tagKey("underground_jungle_grass_floor_upper_replaceable");
    public static final TagKey<Block> MOSS_PATCH_REPLACEABLE =
            tagKey("underground_jungle_moss_patch_replaceable");

    public static final ResourceKey<ConfiguredFeature<?, ?>> FALLEN_JUNGLE_TREE_KEY = cfKey("fallen_jungle_tree");
    public static final ResourceKey<PlacedFeature> FALLEN_JUNGLE_TREE_PLACED_KEY = pfKey("fallen_jungle_tree");

    public static final ResourceKey<ConfiguredFeature<?, ?>> CAVE_VINE_KEY = cfKey("cave_vine");
    /** Bedrock's {@code jungle_after_surface_cave_vines_feature.json} distribution - register in UNDERGROUND_DECORATION. */
    public static final ResourceKey<PlacedFeature> CAVE_VINE_PLACED_KEY = pfKey("cave_vine");

    // custom_moss_select_feature.json equivalent: fresh no-modifier wrappers around MossFeatures' configured features + vanilla's jungle bush, combined with MultiFeature.
    public static final ResourceKey<PlacedFeature> MOSS_SELECT_TALL_GRASS_PLACED_KEY = pfKey("moss_select_tall_grass");
    public static final ResourceKey<PlacedFeature> MOSS_SELECT_CARPET_PLACED_KEY = pfKey("moss_select_carpet");
    public static final ResourceKey<PlacedFeature> MOSS_SELECT_JUNGLE_BUSH_PLACED_KEY = pfKey("moss_select_jungle_bush");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MOSS_SELECT_KEY = cfKey("moss_select");
    public static final ResourceKey<PlacedFeature> MOSS_SELECT_PLACED_KEY = pfKey("moss_select");

    public static final ResourceKey<ConfiguredFeature<?, ?>> CUSTOM_MOSS_PATCH_KEY = cfKey("custom_moss_patch");
    public static final ResourceKey<PlacedFeature> CUSTOM_MOSS_PATCH_PLACED_KEY = pfKey("custom_moss_patch");

    // vanilla tree building blocks, re-keyed locally so they can sit in our own RANDOM_SELECTOR/MultiFeature
    public static final ResourceKey<PlacedFeature> MEGA_JUNGLE_TREE_PLACED_KEY = pfKey("mega_jungle_tree");
    public static final ResourceKey<PlacedFeature> JUNGLE_TREE_WITH_COCOA_PLACED_KEY = pfKey("jungle_tree_with_cocoa");
    public static final ResourceKey<PlacedFeature> BAMBOO_PLACED_KEY = pfKey("bamboo");
    /**
     * A jungle tree matching vanilla {@link TreeFeatures#JUNGLE_TREE} but with the {@code CocoaDecorator}
     * removed. Vanilla's cocoa decorator does {@code logs.get(0)} on the placed trunk; when this tree is
     * nested inside {@code grass_floor}'s {@link net.minecraft.world.level.levelgen.feature.VegetationPatchFeature}
     * and lands underground with no room to grow, the log list is empty and it throws
     * {@code IndexOutOfBoundsException}, crashing chunk generation. Dropping cocoa (a purely cosmetic
     * fruit) makes the underground placement safe; the trunk/leaf vines are kept.
     */
    public static final ResourceKey<ConfiguredFeature<?, ?>> JUNGLE_TREE_NO_COCOA_KEY = cfKey("jungle_tree_no_cocoa");

    public static final ResourceKey<ConfiguredFeature<?, ?>> SELECT_MOSS_OR_JUNGLE_TREE_KEY = cfKey("select_moss_or_jungle_tree");
    public static final ResourceKey<PlacedFeature> SELECT_MOSS_OR_JUNGLE_TREE_PLACED_KEY = pfKey("select_moss_or_jungle_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SELECT_MOSS_OR_JUNGLE_TREE_UPPER_KEY = cfKey("select_moss_or_jungle_tree_upper");
    public static final ResourceKey<PlacedFeature> SELECT_MOSS_OR_JUNGLE_TREE_UPPER_PLACED_KEY = pfKey("select_moss_or_jungle_tree_upper");

    // top-level features - wire these into biomes
    public static final ResourceKey<ConfiguredFeature<?, ?>> GRASS_FLOOR_KEY = cfKey("grass_floor");
    /** Bedrock's {@code jungle_surface_grass_floor_feature.json} distribution - register in VEGETAL_DECORATION. */
    public static final ResourceKey<PlacedFeature> GRASS_FLOOR_PLACED_KEY = pfKey("grass_floor");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GRASS_FLOOR_UPPER_KEY = cfKey("grass_floor_upper");
    /** Bedrock's {@code jungle_surface_grass_floor_upper_feature.json} distribution - register in VEGETAL_DECORATION. */
    public static final ResourceKey<PlacedFeature> GRASS_FLOOR_UPPER_PLACED_KEY = pfKey("grass_floor_upper");

    private static ResourceKey<ConfiguredFeature<?, ?>> cfKey(String name) {
        return ResourceKey.create(Registry.CONFIGURED_FEATURE_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, "underground_jungle/" + name));
    }

    private static ResourceKey<PlacedFeature> pfKey(String name) {
        return ResourceKey.create(Registry.PLACED_FEATURE_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, "underground_jungle/" + name));
    }

    private static TagKey<Block> tagKey(String name) {
        return TagKey.create(Registry.BLOCK_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, name));
    }
}
