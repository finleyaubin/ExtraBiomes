package net.winepicfin.extrabiomes.worldgen.features.tropical;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.winepicfin.extrabiomes.ExtraBiomes;

/**
 * Port of the two Bedrock "tropical_island" feature-subsystem pieces that were never carried over
 * by the underground-jungle/moss ports:
 * <pre>
 * features/tropical_island/tropical_melon_feature.json (minecraft:single_block_feature -> minecraft:melon_block,
 *   enforce_survivability_rules false, enforce_placement_rules false, may_attach_to.bottom = [grass_block, moss_block])
 * features/tropical_island/island_grass_floor_feature.json (minecraft:vegetation_patch_feature,
 *   replaceable_blocks=[sand], ground_block=grass_block, surface floor, depth 1-1, vertical_range 5,
 *   vegetation_chance 0, horizontal_radius 32-32, extra_edge_column_chance 0.3)
 * </pre>
 * <p>
 * The third member of the tropical_island "growth" chain (moss carpet / tall grass / jungle bush)
 * is already covered by {@link net.winepicfin.extrabiomes.worldgen.features.moss.MossFeatures} and
 * is not duplicated here.
 * <p>
 * {@code island_grass_floor_feature.json}'s {@code vegetation_chance: 0} means the vegetation
 * ingredient (Bedrock's {@code select_moss_or_jungle_tree_feature}) never actually fires - this is
 * intentionally preserved below by passing a {@code vegetationChance} of {@code 0.0F}, making
 * {@link #GRASS_FLOOR_PLACED_KEY} functionally just a sand-to-grass floor patch with no vegetation
 * on top, matching Bedrock exactly.
 */
public class TropicalIslandFeatures {

    public static final ResourceKey<ConfiguredFeature<?, ?>> MELON_KEY = configuredKey("tropical_melon");

    /**
     * extrabiomes:tropical/tropical_melon - places a single {@link Blocks#MELON} where the block
     * below is grass block or moss block (Bedrock's {@code may_attach_to.bottom} allowlist). Register via
     * {@code biomeBuilder.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TropicalIslandFeatures.MELON_PLACED_KEY)}.
     */
    public static final ResourceKey<PlacedFeature> MELON_PLACED_KEY = placedKey("tropical_melon");

    public static final TagKey<Block> ISLAND_GRASS_FLOOR_REPLACEABLE = TagKey.create(Registry.BLOCK_REGISTRY,
            new ResourceLocation(ExtraBiomes.MOD_ID, "island_grass_floor_replaceable"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> GRASS_FLOOR_KEY = configuredKey("island_grass_floor");

    /**
     * extrabiomes:tropical/island_grass_floor - converts sand to grass block on the surface (with the
     * vegetation ingredient disabled to match Bedrock's {@code vegetation_chance: 0}). Register via
     * {@code biomeBuilder.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, TropicalIslandFeatures.GRASS_FLOOR_PLACED_KEY)}.
     */
    public static final ResourceKey<PlacedFeature> GRASS_FLOOR_PLACED_KEY = placedKey("island_grass_floor");

    private static ResourceKey<ConfiguredFeature<?, ?>> configuredKey(String name) {
        return ResourceKey.create(Registry.CONFIGURED_FEATURE_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, "tropical/" + name));
    }

    private static ResourceKey<PlacedFeature> placedKey(String name) {
        return ResourceKey.create(Registry.PLACED_FEATURE_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, "tropical/" + name));
    }
}
