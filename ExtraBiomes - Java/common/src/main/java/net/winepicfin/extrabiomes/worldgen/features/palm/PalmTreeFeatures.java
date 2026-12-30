package net.winepicfin.extrabiomes.worldgen.features.palm;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.winepicfin.extrabiomes.ExtraBiomes;

/**
 * Port of Bedrock's palm tree subsystem (features/palm/select_palm_tree_feature.json, a
 * minecraft:weighted_random_feature over palm_tree_{1,2,3,4}.mcstructure - each a
 * minecraft:structure_template_feature).
 * <p>
 * WHY THIS IS PLACED AS RAW STRUCTURES RATHER THAN A PROCEDURAL {@code Feature.TREE}: the 4
 * palm_tree_*.mcstructure files (see tools/viz_tree.py / a horizontal-slice dump of them) are hand
 * authored, not a symmetric trunk+blob canopy - the trunk itself leans/kinks sideways a block or two
 * partway up (palm_tree_1's log column walks from (5,2) at the base to (3,2) by the crown), and the
 * crown is an irregular, non-radially-symmetric spray of individual frond leaves rather than a
 * filled disc (compare palm_tree_1's y=5 layer, a sparse 5-block cross offset from the trunk, to its
 * y=7 layer, a near-solid plus shape). No combination of vanilla TrunkPlacer/FoliagePlacer produces
 * that lean + irregular spray - it needs the literal block layout, which is exactly what
 * {@link net.winepicfin.extrabiomes.worldgen.features.structurescatter.SingleStructureFeature}
 * (already used for stone_pillars/taigaspike/glacier/jellycoral) provides.
 * <p>
 * Each structure was converted with tools/mc2java.py into data/extrabiomes/structures/palm/
 * palm_tree_{1,2,3,4}.nbt (block ids extrabiomes:palm_log/palm_leaves both map cleanly via
 * tools/block_map.py - zero warnings from the converter). Random rotation per placement (Bedrock's
 * structure_template_feature entries specify no fixed facing_direction) actually helps here, since
 * it also randomizes which way each tree's lean points.
 * <p>
 * Weights mirror Bedrock's aggregate (which tries structures in order and keeps whichever fits,
 * naturally favoring the smaller ones) via the same sequential-trial RANDOM_SELECTOR chain used by
 * StonePillarsFeature/TaigaSpikeFeatures/BoulderFeatures/MesaFeatures/MushroomFeatures: palm_tree_4
 * (large) 10%, palm_tree_3 (wide) 20%, palm_tree_1 (medium) 45%, palm_tree_2 (small) the guaranteed
 * default (remaining 25%).
 */
public class PalmTreeFeatures {

    public static final ResourceKey<ConfiguredFeature<?, ?>> SELECT_PALM_KEY =
            ResourceKey.create(Registry.CONFIGURED_FEATURE_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, "select_palm_tree"));

}
