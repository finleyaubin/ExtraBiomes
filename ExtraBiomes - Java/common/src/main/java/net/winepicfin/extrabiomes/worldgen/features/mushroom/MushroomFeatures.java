package net.winepicfin.extrabiomes.worldgen.features.mushroom;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.winepicfin.extrabiomes.ExtraBiomes;

/**
 * Port of Bedrock's shared "huge mushroom select" chain
 * ("ExtraBiomes - Bedrock/packs/BP/features/mushroom/**") plus the underground
 * glow-mushroom and mycelium-floor chain ("feature_rules/underground_mushroom/*").
 * <p>
 * Bedrock source overview:
 * <ul>
 *   <li>{@code features/mushroom/select_huge_mushroom.json} ({@code minecraft:weighted_random_feature}):
 *       vanilla {@code minecraft:huge_mushroom_feature} weight 10, plus 11 custom colored huge mushroom
 *       structures ({@code huge_red_mushroom1}, {@code huge_brown_mushroom1}, {@code huge_purple_mushroom},
 *       {@code huge_blue_mushroom}, {@code huge_yellow_mushroom}, {@code huge_green_mushroom},
 *       {@code huge_cyan_mushroom}, {@code huge_white_mushroom}, {@code huge_black_mushroom},
 *       {@code huge_orange_mushroom}, {@code huge_glow_mushroom}) each weight 1 -> total weight 21.
 *       Each colored variant is a {@code minecraft:structure_template_feature} referencing a converted
 *       .nbt under {@code data/extrabiomes/structures/mushroom/}; {@code huge_brown_mushroom1} and
 *       {@code huge_red_mushroom1} pin {@code facing_direction: "south"} (fixed rotation), every other
 *       colored variant leaves it random.</li>
 *   <li>{@code feature_rules/mushroom_island_surface_huge_mushroom_feature.json}: places
 *       {@code select_huge_mushroom} once per chunk at {@code query.above_top_solid} for biomes tagged
 *       {@code mooshroom_island} -&gt; {@link #MUSHROOM_ISLAND_HUGE_MUSHROOM_PLACED_KEY}.</li>
 *   <li>{@code feature_rules/shattered_swamp/swamp_huge_mushroom_feature.json}: places
 *       {@code select_huge_mushroom} once per chunk (1/4 chance) at {@code query.above_top_solid} for
 *       biomes tagged {@code swamp} or {@code roofed} -&gt; {@link #SWAMP_HUGE_MUSHROOM_PLACED_KEY}.</li>
 *   <li>{@code feature_rules/underground_mushroom/huge_glow_mushroom_feature.json}: places ONLY
 *       {@code extrabiomes:mushroom/huge_glow_mushroom} (not the full weighted selector), 25
 *       iterations/chunk, y in [-64, heightmap-10], for overworld biomes -&gt;
 *       {@link #HUGE_GLOW_MUSHROOM_UNDERGROUND_PLACED_KEY}.</li>
 *   <li>{@code feature_rules/underground_mushroom/mushroom_surface_mycelium_floor_feature.json} (via
 *       {@code features/underground_mushroom/mycelium_floor_snap_to_floor_feature.json} ->
 *       {@code mycelium_floor_feature.json}, a {@code minecraft:vegetation_patch_feature}): scatters
 *       mycelium floor patches (400 iterations/chunk, y in [-64,60]) for {@code mooshroom_island} biomes,
 *       growing {@code features/underground_mushroom/select_mushroom_feature.json} on top of each patch
 *       cell - a {@code minecraft:weighted_random_feature} of {@code select_huge_mushroom} (weight 3)
 *       vs. vanilla {@code minecraft:legacy:small_mushrooms_feature} (weight 3) -&gt;
 *       {@link #MUSHROOM_SURFACE_MYCELIUM_FLOOR_PLACED_KEY}.</li>
 * </ul>
 * <p>
 * Bedrock's per-color small-mushroom scatter chain ({@code features/mushroom/scatter_<color>_mushroom.json}
 * / {@code <color>_mushroom_patch.json} etc., each placing a small individual "{@code <color>_mushroom_placed}"
 * decoration distinct from the huge-mushroom cap) is folded into {@link #VANILLA_SMALL_MUSHROOM_KEY}
 * below rather than kept as Bedrock's separate always-on scatter feature: {@code ModBlocks.<COLOR>_MUSHROOM}
 * (each a vanilla {@code MushroomBlock} that bonemeal-grows into the matching {@code HUGE_<COLOR>_MUSHROOM_KEY})
 * is mixed into the small-mushroom weighted pool alongside vanilla red/brown, same ~3:1 custom-favoring
 * convention as {@link #SELECT_HUGE_MUSHROOM_KEY}.
 */
public class MushroomFeatures {

    public static final ResourceKey<ConfiguredFeature<?, ?>> HUGE_BLACK_MUSHROOM_KEY = cfKey("huge_black_mushroom");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HUGE_BLUE_MUSHROOM_KEY = cfKey("huge_blue_mushroom");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HUGE_BROWN_MUSHROOM1_KEY = cfKey("huge_brown_mushroom1");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HUGE_CYAN_MUSHROOM_KEY = cfKey("huge_cyan_mushroom");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HUGE_GLOW_MUSHROOM_KEY = cfKey("huge_glow_mushroom");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HUGE_GREEN_MUSHROOM_KEY = cfKey("huge_green_mushroom");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HUGE_ORANGE_MUSHROOM_KEY = cfKey("huge_orange_mushroom");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HUGE_PURPLE_MUSHROOM_KEY = cfKey("huge_purple_mushroom");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HUGE_RED_MUSHROOM1_KEY = cfKey("huge_red_mushroom1");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HUGE_WHITE_MUSHROOM_KEY = cfKey("huge_white_mushroom");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HUGE_YELLOW_MUSHROOM_KEY = cfKey("huge_yellow_mushroom");

    public static final ResourceKey<PlacedFeature> HUGE_BLACK_MUSHROOM_PLACED_KEY = pfKey("huge_black_mushroom");
    public static final ResourceKey<PlacedFeature> HUGE_BLUE_MUSHROOM_PLACED_KEY = pfKey("huge_blue_mushroom");
    public static final ResourceKey<PlacedFeature> HUGE_BROWN_MUSHROOM1_PLACED_KEY = pfKey("huge_brown_mushroom1");
    public static final ResourceKey<PlacedFeature> HUGE_CYAN_MUSHROOM_PLACED_KEY = pfKey("huge_cyan_mushroom");
    public static final ResourceKey<PlacedFeature> HUGE_GLOW_MUSHROOM_PLACED_KEY = pfKey("huge_glow_mushroom");
    public static final ResourceKey<PlacedFeature> HUGE_GREEN_MUSHROOM_PLACED_KEY = pfKey("huge_green_mushroom");
    public static final ResourceKey<PlacedFeature> HUGE_ORANGE_MUSHROOM_PLACED_KEY = pfKey("huge_orange_mushroom");
    public static final ResourceKey<PlacedFeature> HUGE_PURPLE_MUSHROOM_PLACED_KEY = pfKey("huge_purple_mushroom");
    public static final ResourceKey<PlacedFeature> HUGE_RED_MUSHROOM1_PLACED_KEY = pfKey("huge_red_mushroom1");
    public static final ResourceKey<PlacedFeature> HUGE_WHITE_MUSHROOM_PLACED_KEY = pfKey("huge_white_mushroom");
    public static final ResourceKey<PlacedFeature> HUGE_YELLOW_MUSHROOM_PLACED_KEY = pfKey("huge_yellow_mushroom");

    // Re-registered locally (not referencing vanilla's placed features) so these can sit inside our own RANDOM_SELECTOR alongside the colored variants.
    public static final ResourceKey<ConfiguredFeature<?, ?>> VANILLA_HUGE_RED_MUSHROOM_KEY = cfKey("vanilla_huge_red_mushroom");
    public static final ResourceKey<ConfiguredFeature<?, ?>> VANILLA_HUGE_BROWN_MUSHROOM_KEY = cfKey("vanilla_huge_brown_mushroom");
    public static final ResourceKey<PlacedFeature> VANILLA_HUGE_RED_MUSHROOM_PLACED_KEY = pfKey("vanilla_huge_red_mushroom");
    public static final ResourceKey<PlacedFeature> VANILLA_HUGE_BROWN_MUSHROOM_PLACED_KEY = pfKey("vanilla_huge_brown_mushroom");

    public static final ResourceKey<ConfiguredFeature<?, ?>> SELECT_HUGE_MUSHROOM_KEY = cfKey("select_huge_mushroom");
    /** Generic placement (just a biome filter) - use this as an ingredient of other features. */
    public static final ResourceKey<PlacedFeature> SELECT_HUGE_MUSHROOM_PLACED_KEY = pfKey("select_huge_mushroom");
    /** Bedrock's {@code mushroom_island_surface_huge_mushroom_feature.json} distribution. */
    public static final ResourceKey<PlacedFeature> MUSHROOM_ISLAND_HUGE_MUSHROOM_PLACED_KEY = pfKey("mushroom_island_huge_mushroom");
    /** Bedrock's {@code shattered_swamp/swamp_huge_mushroom_feature.json} distribution (1/4 chance, once per chunk, on the surface). */
    public static final ResourceKey<PlacedFeature> SWAMP_HUGE_MUSHROOM_PLACED_KEY = pfKey("swamp_huge_mushroom");

    public static final ResourceKey<PlacedFeature> HUGE_GLOW_MUSHROOM_UNDERGROUND_PLACED_KEY = pfKey("huge_glow_mushroom_underground");

    // Vanilla small mushroom stand-in for Bedrock's legacy small_mushrooms_feature.
    public static final ResourceKey<ConfiguredFeature<?, ?>> VANILLA_SMALL_RED_MUSHROOM_KEY = cfKey("vanilla_small_red_mushroom");
    public static final ResourceKey<ConfiguredFeature<?, ?>> VANILLA_SMALL_BROWN_MUSHROOM_KEY = cfKey("vanilla_small_brown_mushroom");
    public static final ResourceKey<PlacedFeature> VANILLA_SMALL_RED_MUSHROOM_PLACED_KEY = pfKey("vanilla_small_red_mushroom");
    public static final ResourceKey<PlacedFeature> VANILLA_SMALL_BROWN_MUSHROOM_PLACED_KEY = pfKey("vanilla_small_brown_mushroom");
    public static final ResourceKey<ConfiguredFeature<?, ?>> VANILLA_SMALL_MUSHROOM_KEY = cfKey("vanilla_small_mushroom");
    public static final ResourceKey<PlacedFeature> VANILLA_SMALL_MUSHROOM_PLACED_KEY = pfKey("vanilla_small_mushroom");

    // This mod's own colour variants of the small mushroom (ModBlocks.<COLOR>_MUSHROOM) - each bonemeal-grows into the matching HUGE_<COLOR>_MUSHROOM_KEY above.
    public static final ResourceKey<ConfiguredFeature<?, ?>> SMALL_BLACK_MUSHROOM_KEY = cfKey("small_black_mushroom");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SMALL_BLUE_MUSHROOM_KEY = cfKey("small_blue_mushroom");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SMALL_CYAN_MUSHROOM_KEY = cfKey("small_cyan_mushroom");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SMALL_GREEN_MUSHROOM_KEY = cfKey("small_green_mushroom");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SMALL_ORANGE_MUSHROOM_KEY = cfKey("small_orange_mushroom");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SMALL_PURPLE_MUSHROOM_KEY = cfKey("small_purple_mushroom");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SMALL_WHITE_MUSHROOM_KEY = cfKey("small_white_mushroom");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SMALL_YELLOW_MUSHROOM_KEY = cfKey("small_yellow_mushroom");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SMALL_GLOW_MUSHROOM_KEY = cfKey("small_glow_mushroom");
    public static final ResourceKey<PlacedFeature> SMALL_BLACK_MUSHROOM_PLACED_KEY = pfKey("small_black_mushroom");
    public static final ResourceKey<PlacedFeature> SMALL_BLUE_MUSHROOM_PLACED_KEY = pfKey("small_blue_mushroom");
    public static final ResourceKey<PlacedFeature> SMALL_CYAN_MUSHROOM_PLACED_KEY = pfKey("small_cyan_mushroom");
    public static final ResourceKey<PlacedFeature> SMALL_GREEN_MUSHROOM_PLACED_KEY = pfKey("small_green_mushroom");
    public static final ResourceKey<PlacedFeature> SMALL_ORANGE_MUSHROOM_PLACED_KEY = pfKey("small_orange_mushroom");
    public static final ResourceKey<PlacedFeature> SMALL_PURPLE_MUSHROOM_PLACED_KEY = pfKey("small_purple_mushroom");
    public static final ResourceKey<PlacedFeature> SMALL_WHITE_MUSHROOM_PLACED_KEY = pfKey("small_white_mushroom");
    public static final ResourceKey<PlacedFeature> SMALL_YELLOW_MUSHROOM_PLACED_KEY = pfKey("small_yellow_mushroom");
    public static final ResourceKey<PlacedFeature> SMALL_GLOW_MUSHROOM_PLACED_KEY = pfKey("small_glow_mushroom");

    public static final ResourceKey<ConfiguredFeature<?, ?>> SELECT_MUSHROOM_KEY = cfKey("select_mushroom");
    public static final ResourceKey<PlacedFeature> SELECT_MUSHROOM_PLACED_KEY = pfKey("select_mushroom");
    /** Standalone underground scatter for {@link #SELECT_MUSHROOM_PLACED_KEY}, used directly by {@code ModBiomes} - the bare key above has no modifiers since it also serves as {@link #MYCELIUM_FLOOR_KEY}'s nested vegetation feature. */
    public static final ResourceKey<PlacedFeature> SELECT_MUSHROOM_UNDERGROUND_PLACED_KEY = pfKey("select_mushroom_underground");

    public static final TagKey<Block> MYCELIUM_FLOOR_REPLACEABLE = TagKey.create(Registry.BLOCK_REGISTRY,
            new ResourceLocation(ExtraBiomes.MOD_ID, "mycelium_floor_replaceable"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> MYCELIUM_FLOOR_KEY = cfKey("mycelium_floor");
    /** Bedrock's {@code mushroom_surface_mycelium_floor_feature.json} distribution. */
    public static final ResourceKey<PlacedFeature> MUSHROOM_SURFACE_MYCELIUM_FLOOR_PLACED_KEY = pfKey("mushroom_surface_mycelium_floor");
    public static final ResourceKey<PlacedFeature> FUNGLE_JUNGLE_MYCELIUM_PATCH_PLACED_KEY = pfKey("fungle_jungle_mycelium_patch");

    private static ResourceKey<ConfiguredFeature<?, ?>> cfKey(String name) {
        return ResourceKey.create(Registry.CONFIGURED_FEATURE_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, name));
    }

    private static ResourceKey<PlacedFeature> pfKey(String name) {
        return ResourceKey.create(Registry.PLACED_FEATURE_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, name));
    }

}
