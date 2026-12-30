package net.winepicfin.extrabiomes.worldgen.features.volcanicmosstundra;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.VegetationPatchConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.winepicfin.extrabiomes.ExtraBiomes;
import net.winepicfin.extrabiomes.worldgen.features.moss.MossFeatures;

/**
 * Port of the Bedrock "extrabiomes:volcanic_moss_tundra/*" feature subsystem (see
 * "ExtraBiomes - Bedrock/packs/BP/features/volcanic_moss_tundra/*" and its
 * "feature_rules/volcanic_moss_tundra/*"):
 * <ul>
 *   <li>lava_river_core / lava_river_bank - two {@link net.minecraft.world.level.levelgen.feature.VegetationPatchFeature}s
 *       gated by {@link RiverNoiseFilter} on the same shared multi-sine "shore" noise field
 *       (core &lt;0.003 = the lava channel itself; bank 0.003-0.006 = the magma rim around it) -
 *       together these render as a winding lava river with magma banks.</li>
 *   <li>basalt_bank - {@link BasaltBankFeature}, a fixed grid of basalt columns, gated by the
 *       same noise field's next ring out (0.006-0.01), clustering basalt pillars along the
 *       river's outer shore.</li>
 *   <li>high_elevation_moss_floor - a {@link net.minecraft.world.level.levelgen.feature.VegetationPatchFeature}
 *       laying down a moss_block floor patch, restricted to Y&gt;=75 via {@link MinYFilter}.</li>
 *   <li>elevation_moss - reuses {@link MossFeatures#MOSS_CARPET_KEY} (moss carpet) with the same
 *       Y&gt;=75 restriction, for moss carpet scattered on top of that high ground.</li>
 *   <li>select_rock_formation / select_volcano - two {@link Feature#RANDOM_SELECTOR}s over the
 *       converted pillar/boulder/elephant_rock and volcano_1/2 .nbt structures respectively, via
 *       the shared {@link net.winepicfin.extrabiomes.worldgen.features.structurescatter.SingleStructureFeature}
 *       infrastructure (same pattern as {@link net.winepicfin.extrabiomes.worldgen.features.boulder.BoulderFeatures}).
 *       Bedrock specifies no facing_direction for any of these structures, so all use random
 *       rotation.</li>
 * </ul>
 * Bedrock's {@code vegetation_chance: 0} on all three VegetationPatchConfiguration ports below
 * means their "vegetation_feature" sub-placement never actually fires - {@link #NO_OP_PLACED_KEY}
 * exists purely to satisfy the required {@code Holder<PlacedFeature>} parameter.
 */
public class VolcanicMossTundraFeatures {

    // Bedrock gives lava_river_core, lava_river_bank, and high_elevation_moss_floor three different
    // replaceable_blocks lists (see the *.json under ExtraBiomes - Bedrock/packs/BP/features/
    // volcanic_moss_tundra/) - critically, magma_block is only replaceable by core (never by bank,
    // and never by the moss floor), and moss_block is not in the moss floor's own list either.
    // Sharing one merged tag across all three let the moss-floor patch carve straight through the
    // magma bank and repaint it as moss_block, which is what caused moss to visibly sit "on lava".
    public static final TagKey<Block> VOLCANIC_TUNDRA_REPLACEABLE =
            TagKey.create(Registry.BLOCK_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, "volcanic_moss_tundra_replaceable"));
    public static final TagKey<Block> VOLCANIC_TUNDRA_BANK_REPLACEABLE =
            TagKey.create(Registry.BLOCK_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, "volcanic_moss_tundra_bank_replaceable"));
    public static final TagKey<Block> VOLCANIC_TUNDRA_MOSS_FLOOR_REPLACEABLE =
            TagKey.create(Registry.BLOCK_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, "volcanic_moss_tundra_moss_floor_replaceable"));

    public static final ResourceKey<ConfiguredFeature<?, ?>> NO_OP_KEY = configuredKey("no_op");
    public static final ResourceKey<PlacedFeature> NO_OP_PLACED_KEY = placedKey("no_op");

    public static final ResourceKey<ConfiguredFeature<?, ?>> LAVA_RIVER_CORE_KEY = configuredKey("lava_river_core");
    public static final ResourceKey<PlacedFeature> LAVA_RIVER_CORE_PLACED_KEY = placedKey("lava_river_core");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LAVA_RIVER_BANK_KEY = configuredKey("lava_river_bank");
    public static final ResourceKey<PlacedFeature> LAVA_RIVER_BANK_PLACED_KEY = placedKey("lava_river_bank");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HIGH_ELEVATION_MOSS_FLOOR_KEY = configuredKey("high_elevation_moss_floor");
    public static final ResourceKey<PlacedFeature> HIGH_ELEVATION_MOSS_FLOOR_PLACED_KEY = placedKey("high_elevation_moss_floor");

    public static final ResourceKey<PlacedFeature> ELEVATION_MOSS_PLACED_KEY = placedKey("elevation_moss");

    public static final ResourceKey<ConfiguredFeature<?, ?>> BASALT_BANK_KEY = configuredKey("basalt_bank");
    public static final ResourceKey<PlacedFeature> BASALT_BANK_PLACED_KEY = placedKey("basalt_bank");

    public static final ResourceKey<ConfiguredFeature<?, ?>> LAVA_FLOW_KICKSTART_KEY = configuredKey("lava_flow_kickstart");
    public static final ResourceKey<PlacedFeature> LAVA_FLOW_KICKSTART_PLACED_KEY = placedKey("lava_flow_kickstart");

    public static final ResourceKey<ConfiguredFeature<?, ?>> SELECT_ROCK_FORMATION_KEY = configuredKey("select_rock_formation");
    public static final ResourceKey<PlacedFeature> SELECT_ROCK_FORMATION_PLACED_KEY = placedKey("select_rock_formation");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SELECT_VOLCANO_KEY = configuredKey("select_volcano");
    public static final ResourceKey<PlacedFeature> SELECT_VOLCANO_PLACED_KEY = placedKey("select_volcano");

    private static ResourceKey<ConfiguredFeature<?, ?>> configuredKey(String name) {
        return ResourceKey.create(Registry.CONFIGURED_FEATURE_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, "volcanic_moss_tundra/" + name));
    }

    private static ResourceKey<PlacedFeature> placedKey(String name) {
        return ResourceKey.create(Registry.PLACED_FEATURE_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, "volcanic_moss_tundra/" + name));
    }
}
