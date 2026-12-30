package net.winepicfin.extrabiomes.worldgen.biomes.surface;

import net.minecraft.core.HolderGetter;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.placement.CaveSurface;
import net.winepicfin.extrabiomes.worldgen.biomes.ModBiomes;

/**
 * Surface rules derived from each biome's "minecraft:surface_builder" component in the
 * Bedrock BP (ExtraBiomes - Bedrock/packs/BP/biomes/*.biome.json).
 *
 * Bedrock's surface_builder gives us three materials per biome: top_material, mid_material
 * and foundation_material. Java's default deep-terrain material is already stone, so a rule
 * is only added below when a biome's top/mid materials differ from vanilla's default
 * grass_block-over-dirt. Biomes whose Bedrock top/mid already match that default (dirt
 * forests, jungles, plains-like biomes, etc.) only get a {@code shore} entry, for their water beds and banks.
 * <p>
 * Some biomes additionally have a "minecraft:surface_material_adjustments" component: one or
 * more patchy top/mid/sea_floor material overrides gated by a Perlin noise band. Those are
 * layered on top of (checked before, in the same SurfaceRules.sequence) the base material rule
 * above, using {@link ModNoiseParameters}'s shared noises to control patch size - see that
 * class's javadoc for how Bedrock's per-adjustment noise_frequency_scale maps onto them.
 */
public class ModSurfaceRules {
    // Depth split for sand-topped biomes: top material for the shallow band, foundation for the deeper band below it, then normal stone resumes.
    private static final int TOP_DEPTH = 3;
    private static final int FOUNDATION_DEPTH = 10;
    private static final int SEA_LEVEL = 63;
    private static final int GLACIER_ICE_BOTTOM = 60;
    private static final int GLACIER_ICE_TOP = 101;
    // Compared against one above the surface block, as yStartCheck counts that block as one deep.
    private static final int LOWEST_ISLAND_TURF = 66;
    private static final int LOWEST_UNBROKEN_ISLAND_TURF = 68;
    private static final double TUFF_EDGE = 0.22;
    private static final double CALCITE_EDGE = 0.4;
    private static final double AMETHYST_EDGE = 0.8;
    private static final double DITHER_WIDTH = 0.08;

    private static final SurfaceRules.RuleSource DIRT = makeStateRule(Blocks.DIRT);
    private static final SurfaceRules.RuleSource GRASS_BLOCK = makeStateRule(Blocks.GRASS_BLOCK);
    private static final SurfaceRules.RuleSource GRAVEL = makeStateRule(Blocks.GRAVEL);
    private static final SurfaceRules.RuleSource STONE = makeStateRule(Blocks.STONE);
    private static final SurfaceRules.RuleSource ANDESITE = makeStateRule(Blocks.ANDESITE);
    private static final SurfaceRules.RuleSource SAND = makeStateRule(Blocks.SAND);
    private static final SurfaceRules.RuleSource RED_SAND = makeStateRule(Blocks.RED_SAND);
    private static final SurfaceRules.RuleSource SNOW_BLOCK = makeStateRule(Blocks.SNOW_BLOCK);
    private static final SurfaceRules.RuleSource ICE = makeStateRule(Blocks.ICE);
    private static final SurfaceRules.RuleSource WHITE_CONCRETE_POWDER = makeStateRule(Blocks.CONCRETE_POWDER.white());
    private static final SurfaceRules.RuleSource WHITE_CONCRETE = makeStateRule(Blocks.CONCRETE.white());
    private static final SurfaceRules.RuleSource NETHERRACK = makeStateRule(Blocks.NETHERRACK);
    private static final SurfaceRules.RuleSource BEDROCK = makeStateRule(Blocks.BEDROCK);
    // moisture=7 (not defaultBlockState's 0) so the whole field starts fully hydrated rather than
    // waiting on random ticks to notice the buried water pockets one at a time.
    private static final SurfaceRules.RuleSource FARMLAND = SurfaceRules.state(Blocks.FARMLAND.defaultBlockState().setValue(FarmlandBlock.MOISTURE, 7));
    private static final SurfaceRules.RuleSource MUD = makeStateRule(Blocks.MUD);
    private static final SurfaceRules.RuleSource COARSE_DIRT = makeStateRule(Blocks.COARSE_DIRT);
    private static final SurfaceRules.RuleSource PODZOL = makeStateRule(Blocks.PODZOL);
    private static final SurfaceRules.RuleSource PACKED_MUD = makeStateRule(Blocks.PACKED_MUD);
    private static final SurfaceRules.RuleSource MYCELIUM = makeStateRule(Blocks.MYCELIUM);
    private static final SurfaceRules.RuleSource GRASS_STONE = makeStateRule(net.winepicfin.extrabiomes.block.ModBlocks.GRASS_STONE.get());
    private static final SurfaceRules.RuleSource MOSS_BLOCK = makeStateRule(Blocks.MOSS_BLOCK);
    private static final SurfaceRules.RuleSource CALCITE = makeStateRule(Blocks.CALCITE);
    private static final SurfaceRules.RuleSource CLAY = makeStateRule(Blocks.CLAY);
    private static final SurfaceRules.RuleSource TUFF = makeStateRule(Blocks.TUFF);
    private static final SurfaceRules.RuleSource SMOOTH_BASALT = makeStateRule(Blocks.SMOOTH_BASALT);
    private static final SurfaceRules.RuleSource AMETHYST_BLOCK = makeStateRule(Blocks.AMETHYST_BLOCK);
    private static final SurfaceRules.RuleSource MOSSY_COBBLESTONE = makeStateRule(Blocks.MOSSY_COBBLESTONE);
    private static final SurfaceRules.RuleSource BLACKSTONE = makeStateRule(Blocks.BLACKSTONE);
    private static final SurfaceRules.RuleSource SANDSTONE = makeStateRule(Blocks.SANDSTONE);
    private static final SurfaceRules.RuleSource BLACK_SAND = makeStateRule(net.winepicfin.extrabiomes.block.ModBlocks.BLACK_SAND.get());
    private static final SurfaceRules.RuleSource BLACK_SANDSTONE = makeStateRule(net.winepicfin.extrabiomes.block.ModBlocks.BLACK_SANDSTONE.get());
    private static final SurfaceRules.RuleSource WHITE_GLAZED_TERRACOTTA = makeStateRule(Blocks.GLAZED_TERRACOTTA.white());
    private static final SurfaceRules.RuleSource ORANGE_GLAZED_TERRACOTTA = makeStateRule(Blocks.GLAZED_TERRACOTTA.orange());
    private static final SurfaceRules.RuleSource RED_GLAZED_TERRACOTTA = makeStateRule(Blocks.GLAZED_TERRACOTTA.red());
    private static final SurfaceRules.RuleSource BLACK_GLAZED_TERRACOTTA = makeStateRule(Blocks.GLAZED_TERRACOTTA.black());
    private static final SurfaceRules.RuleSource MAGENTA_TERRACOTTA = makeStateRule(Blocks.DYED_TERRACOTTA.magenta());
    private static final SurfaceRules.RuleSource LIGHT_BLUE_TERRACOTTA = makeStateRule(Blocks.DYED_TERRACOTTA.lightBlue());
    private static final SurfaceRules.RuleSource LIME_TERRACOTTA = makeStateRule(Blocks.DYED_TERRACOTTA.lime());
    private static final SurfaceRules.RuleSource PINK_TERRACOTTA = makeStateRule(Blocks.DYED_TERRACOTTA.pink());
    private static final SurfaceRules.RuleSource GRAY_TERRACOTTA = makeStateRule(Blocks.DYED_TERRACOTTA.gray());
    private static final SurfaceRules.RuleSource PURPLE_TERRACOTTA = makeStateRule(Blocks.DYED_TERRACOTTA.purple());
    private static final SurfaceRules.RuleSource GREEN_TERRACOTTA = makeStateRule(Blocks.DYED_TERRACOTTA.green());

    // Single-block-thick glazed terracotta layers spread through the deepslate range (rather than
    // one contiguous band at the bottom), each an entire uniform colour - white shows up most,
    // orange/red/black once each. Kept clear of the -59..-61 bedrock margin (see clearOfBedrock).
    private static final int[] GLAZED_LAYER_Y = {-8, -20, -32, -44, -56};

    // Extra single-block regular-terracotta layers, in colours bandlands()/the glazed layers above
    // don't already use (magenta/light_blue/lime/pink/gray/purple/green - white/orange/yellow/
    // light_gray/cyan/blue/brown/red/black/plain terracotta are all already in play elsewhere).
    // Split into three depth tiers with more layers the deeper the tier (1, then 2, then 4), same
    // "clear of bedrock" limit as the rest, and offset from GLAZED_LAYER_Y so nothing overlaps.
    private static final int[] EXTRA_TERRACOTTA_LAYER_Y = {-5, -24, -30, -40, -46, -49, -52};

    // bandlands() has no built-in depth guard and can match down into the randomized bedrock layer (y=-64 to -59), so this gate keeps it clear.
    private static SurfaceRules.ConditionSource clearOfBedrock()
    {
        return SurfaceRules.not(SurfaceRules.verticalGradient(
                "extrabiomes_mesa_bedrock_margin",
                VerticalAnchor.absolute(-61), VerticalAnchor.absolute(-59)));
    }

    // Checked ahead of bandlands() in each sequence, so each single-block layer wins over the
    // usual banding at that exact Y only. Glazed: white at 2 of the 5 layers, orange/red/black once
    // each. Regular terracotta: colours bandlands() doesn't already use, more layers the deeper the
    // tier (1 shallow, 2 mid, 4 deep).
    private static SurfaceRules.RuleSource depthBands()
    {
        SurfaceRules.RuleSource glazedTerracottaBand = SurfaceRules.sequence(
                singleYBand(GLAZED_LAYER_Y[0], WHITE_GLAZED_TERRACOTTA),
                singleYBand(GLAZED_LAYER_Y[1], ORANGE_GLAZED_TERRACOTTA),
                singleYBand(GLAZED_LAYER_Y[2], BLACK_GLAZED_TERRACOTTA),
                singleYBand(GLAZED_LAYER_Y[3], RED_GLAZED_TERRACOTTA),
                singleYBand(GLAZED_LAYER_Y[4], WHITE_GLAZED_TERRACOTTA));

        SurfaceRules.RuleSource extraTerracottaBands = SurfaceRules.sequence(
                singleYBand(EXTRA_TERRACOTTA_LAYER_Y[0], MAGENTA_TERRACOTTA),
                singleYBand(EXTRA_TERRACOTTA_LAYER_Y[1], LIGHT_BLUE_TERRACOTTA),
                singleYBand(EXTRA_TERRACOTTA_LAYER_Y[2], LIME_TERRACOTTA),
                singleYBand(EXTRA_TERRACOTTA_LAYER_Y[3], PINK_TERRACOTTA),
                singleYBand(EXTRA_TERRACOTTA_LAYER_Y[4], GRAY_TERRACOTTA),
                singleYBand(EXTRA_TERRACOTTA_LAYER_Y[5], PURPLE_TERRACOTTA),
                singleYBand(EXTRA_TERRACOTTA_LAYER_Y[6], GREEN_TERRACOTTA));

        // Every band sits at or below the first extra layer, so blocks above it skip the whole list.
        return SurfaceRules.ifTrue(SurfaceRules.not(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(EXTRA_TERRACOTTA_LAYER_Y[0] + 1), 0)),
                SurfaceRules.sequence(extraTerracottaBands, glazedTerracottaBand));
    }

    /**
     * TerraBlender's {@code addSurfaceRules} only ever applies {@link #makeRules()} to biomes whose
     * registry key namespace is this mod's own ("extrabiomes") - vanilla's badlands/eroded_badlands/
     * wooded_badlands (namespace "minecraft") always use vanilla's own default ruleset instead,
     * tags or not. To reach them too, this is registered separately via
     * {@code SurfaceRuleManager.addToDefaultSurfaceRulesAtStage}, which injects into that shared
     * default ruleset used by every biome that doesn't have its own namespaced entry - so it must
     * scope itself to the three vanilla badlands biomes explicitly.
     * <p>
     * TerraBlender's own copy of vanilla's badlands rules only bands terracotta near the local
     * generated surface (it's nested inside an {@code abovePreliminarySurface()} check deep in that
     * default ruleset) - deep caves stay plain stone/deepslate there. This runs earlier in the
     * overall sequence, unwrapped, exactly like {@link #makeRules()} already does for this mod's own
     * badlands biomes, so {@code bandlands()} bands the full depth here too; the later, surface-only
     * vanilla copy just never gets reached for these three biomes once this matches.
     */
    public static SurfaceRules.RuleSource makeVanillaBadlandsAdditions(HolderGetter<Biome> biomes)
    {
        return SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, Biomes.BADLANDS, Biomes.ERODED_BADLANDS, Biomes.WOODED_BADLANDS),
                SurfaceRules.ifTrue(clearOfBedrock(), SurfaceRules.sequence(depthBands(), SurfaceRules.bandlands())));
    }

    public static SurfaceRules.RuleSource makeRules(HolderGetter<Biome> biomes)
    {
        SurfaceRules.ConditionSource isAtOrBelowWaterLevel = SurfaceRules.waterBlockCheck(-1, 0);
        // waterBlockCheck is true when dry (at/above the water table), so "submerged" needs the negation.
        SurfaceRules.ConditionSource isSubmerged = SurfaceRules.not(SurfaceRules.waterBlockCheck(0, 0));

        // grass on exposed land, dirt underwater -> used by biomes with a dirt mid layer (default vanilla behaviour)
        SurfaceRules.RuleSource grassOverDirt = SurfaceRules.ifTrue(SurfaceRules.stoneDepthCheck(0, false, CaveSurface.FLOOR),
                SurfaceRules.sequence(SurfaceRules.ifTrue(isAtOrBelowWaterLevel, GRASS_BLOCK), DIRT));
        // grass on exposed land, bare stone underneath -> used by biomes whose Bedrock mid_material is stone (no dirt layer)
        SurfaceRules.RuleSource grassOverStone = SurfaceRules.ifTrue(SurfaceRules.stoneDepthCheck(0, false, CaveSurface.FLOOR),
                SurfaceRules.sequence(SurfaceRules.ifTrue(isAtOrBelowWaterLevel, GRASS_BLOCK), STONE));

        SurfaceRules.RuleSource lushMesaTop = SurfaceRules.ifTrue(SurfaceRules.stoneDepthCheck(0, false, CaveSurface.FLOOR),
                SurfaceRules.ifTrue(SurfaceRules.abovePreliminarySurface(),
                        SurfaceRules.sequence(SurfaceRules.ifTrue(isAtOrBelowWaterLevel, GRASS_BLOCK), GRAVEL)));

        SurfaceRules.RuleSource mudShore = shore(patchyMix(MUD, MOSS_BLOCK, CLAY));
        SurfaceRules.RuleSource taigaSpikeShore = shore(patchyMix(GRAVEL, COARSE_DIRT, STONE));

        SurfaceRules.ConditionSource clearOfBedrock = clearOfBedrock();
        SurfaceRules.RuleSource depthBands = depthBands();
        // Our rules run before vanilla's bedrock rule, so it's repeated here (same gradient name = same bedrock pattern) or netherrack would replace it.
        SurfaceRules.RuleSource netherrackDownToBedrock = SurfaceRules.sequence(
                SurfaceRules.ifTrue(SurfaceRules.verticalGradient("bedrock_floor", VerticalAnchor.bottom(), VerticalAnchor.aboveBottom(5)), BEDROCK),
                NETHERRACK);

        // Where this doesn't match, at sea level and below, the solid foundation rule takes the top blocks too.
        SurfaceRules.RuleSource powderAboveSeaLevel = SurfaceRules.ifTrue(
                SurfaceRules.yBlockCheck(VerticalAnchor.absolute(SEA_LEVEL), 0), WHITE_CONCRETE_POWDER);

        return SurfaceRules.sequence(
                SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, ModBiomes.CHARRED_FOREST),
                        shore(patchyMix(TUFF, BLACKSTONE, SMOOTH_BASALT))),
                SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, ModBiomes.CHARRED_FOREST),
                        SurfaceRules.ifTrue(SurfaceRules.stoneDepthCheck(0, false, CaveSurface.FLOOR),
                                SurfaceRules.ifTrue(SurfaceRules.abovePreliminarySurface(), DIRT))),

                SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, ModBiomes.COLD_MESA),
                        SurfaceRules.ifTrue(clearOfBedrock, SurfaceRules.sequence(depthBands, SurfaceRules.bandlands()))),
                SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, ModBiomes.COLD_MESA_BRYCE),
                        SurfaceRules.ifTrue(clearOfBedrock, SurfaceRules.sequence(depthBands, SurfaceRules.bandlands()))),
                SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, ModBiomes.COLD_MESA_PLATEAU),
                        SurfaceRules.ifTrue(clearOfBedrock, SurfaceRules.sequence(depthBands, SurfaceRules.bandlands()))),

                SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, ModBiomes.LUSH_MESA),
                        SurfaceRules.ifTrue(clearOfBedrock, SurfaceRules.sequence(
                                lushMesaTop,
                                depthBands,
                                SurfaceRules.bandlands()))),
                SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, ModBiomes.LUSH_MESA_BRYCE),
                        SurfaceRules.ifTrue(clearOfBedrock, SurfaceRules.sequence(
                                lushMesaTop,
                                depthBands,
                                SurfaceRules.bandlands()))),

                // These sand rules previously had no depth guard (just isBiome(X) -> SAND), which replaced the entire column including load-bearing stone and collapsed the chunk on load.
                SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, ModBiomes.DESERT_BRYCE), patchySandOverSandstone(PACKED_MUD, -0.35, -0.15, 0.3, 0.6)),
                SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, ModBiomes.GRAND_OASIS), patchySandOverSandstone(RED_SAND, 0.15, 0.3, 0.45, 0.58)),
                SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, ModBiomes.TROPICAL_ISLAND), islandTurfAboveBeach()),

                SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, ModBiomes.FUTURE_DESERT),
                        sandOverFoundation(powderAboveSeaLevel, WHITE_CONCRETE)),

                SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, ModBiomes.GLACIER),
                        SurfaceRules.sequence(
                                SurfaceRules.ifTrue(SurfaceRules.stoneDepthCheck(0, false, CaveSurface.FLOOR), SNOW_BLOCK),
                                SurfaceRules.ifTrue(SurfaceRules.stoneDepthCheck(4, false, CaveSurface.FLOOR), ICE),
                                glacierIceBand())),

                // moss_block patch is sequenced before the grass_stone sea floor so it takes priority when its noise band matches.
                // abovePreliminarySurface() keeps grass, grass stone and moss off cave floors, which ON_FLOOR alone also matches.
                SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, ModBiomes.JELLYFISH_FIELDS),
                        SurfaceRules.ifTrue(SurfaceRules.abovePreliminarySurface(),
                                SurfaceRules.ifTrue(SurfaceRules.stoneDepthCheck(0, false, CaveSurface.FLOOR),
                                        SurfaceRules.sequence(
                                        SurfaceRules.ifTrue(isSubmerged,
                                                SurfaceRules.sequence(
                                                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(ModNoiseParameters.MEDIUM_PATCH, 0.1, 0.3), MOSS_BLOCK),
                                                        GRASS_STONE)),
                                grassOverStone)))),
                SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, ModBiomes.JUNGLE_PILLARS), grassOverStone),
                // mud patch is sequenced before grassOverStone so it takes priority when its noise band matches.
                // abovePreliminarySurface() keeps mud, podzol and grass off cave floors, since stoneDepthCheck/ON_FLOOR alone also match those underground.
                SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, ModBiomes.MOORLANDS),
                        SurfaceRules.ifTrue(SurfaceRules.abovePreliminarySurface(),
                                SurfaceRules.sequence(
                                        SurfaceRules.ifTrue(SurfaceRules.stoneDepthCheck(0, false, CaveSurface.FLOOR),
                                                SurfaceRules.ifTrue(isAtOrBelowWaterLevel,
                                                        SurfaceRules.sequence(
                                                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(ModNoiseParameters.MEDIUM_PATCH, 0.50, 0.6), MUD),
                                                                moorlandPodzol()))),
                                        grassOverStone))),

                // No base rule needed (vanilla default grass/dirt); only brown heath patches are added. abovePreliminarySurface() keeps them off cave floors.
                SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, ModBiomes.LARCH_FOREST),
                        SurfaceRules.ifTrue(SurfaceRules.stoneDepthCheck(0, false, CaveSurface.FLOOR),
                                SurfaceRules.ifTrue(SurfaceRules.abovePreliminarySurface(),
                                        SurfaceRules.ifTrue(isAtOrBelowWaterLevel,
                                                SurfaceRules.sequence(
                                                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(ModNoiseParameters.MEDIUM_PATCH, 0.3, 0.6), PODZOL),
                                                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(ModNoiseParameters.SMALL_PATCH, 0.4, 1.0), COARSE_DIRT)))))),

                SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, ModBiomes.CRYSTAL_VALLEY), SurfaceRules.sequence(exposedGeode(), crystalShore())),

                // No base rule needed (Bedrock top/mid already match vanilla default grass/dirt); only the mycelium noise patch is added.
                SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, ModBiomes.FUNGLE_JUNGLE),
                        SurfaceRules.ifTrue(SurfaceRules.stoneDepthCheck(0, false, CaveSurface.FLOOR),
                                SurfaceRules.ifTrue(isAtOrBelowWaterLevel,
                                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(ModNoiseParameters.SMALL_PATCH, 0.2, 0.4), MYCELIUM)))),

                // No base rule needed (top/mid already match vanilla default); two noise bands split nearly the whole range between packed_mud and mud.
                // abovePreliminarySurface() keeps these off cave floors, since ON_FLOOR alone also matches underground cave floors.
                SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, ModBiomes.DEEP_DARK_FOREST),
                        SurfaceRules.ifTrue(SurfaceRules.stoneDepthCheck(0, false, CaveSurface.FLOOR),
                                SurfaceRules.ifTrue(SurfaceRules.abovePreliminarySurface(),
                                        SurfaceRules.sequence(
                                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(ModNoiseParameters.REGIONAL_BAND, 0.212, 1.0), PACKED_MUD),
                                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(ModNoiseParameters.REGIONAL_BAND, -0.115, 0.212), MUD))))),

                // abovePreliminarySurface() keeps grass off cave floors, which ON_FLOOR alone also matches.
                // No dirt fallback underwater: Bedrock's sea_floor_depth is 0 here, so sea floors are bare netherrack.
                SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, ModBiomes.THE_NETHERLANDS),
                        SurfaceRules.sequence(
                                SurfaceRules.ifTrue(SurfaceRules.stoneDepthCheck(0, false, CaveSurface.FLOOR),
                                        SurfaceRules.ifTrue(SurfaceRules.abovePreliminarySurface(),
                                                SurfaceRules.ifTrue(isAtOrBelowWaterLevel, GRASS_BLOCK))),
                                netherrackDownToBedrock)),

                // Top layer is FARMLAND, not DIRT, so the whole floor is tillable ground and NetherlandsWheatFeatures'
                // crop scatter never has to convert terrain itself - it just needs a wheat block on top of every
                // column, so there are no untouched-dirt gaps between its (inherently probabilistic) patches.
                // Gated to dry columns only (isAtOrBelowWaterLevel) - without this, low points of this biome that
                // dip below sea level got farmland tilled straight onto the sea floor, since
                // ON_FLOOR/abovePreliminarySurface() alone don't distinguish dry land from underwater. Submerged
                // floors fall through to netherrack, matching Bedrock's sea_floor_depth of 0.
                SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, ModBiomes.THE_NETHERLANDS_MUTATED),
                        SurfaceRules.sequence(
                                SurfaceRules.ifTrue(SurfaceRules.stoneDepthCheck(0, false, CaveSurface.FLOOR),
                                        SurfaceRules.ifTrue(SurfaceRules.abovePreliminarySurface(),
                                                SurfaceRules.ifTrue(isAtOrBelowWaterLevel, FARMLAND))),
                                netherrackDownToBedrock)),

                SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, ModBiomes.VOLCANIC_MOSS_TUNDRA),
                        sandOverFoundation(BLACK_SAND, BLACK_SANDSTONE)),

                // Shores come after the rules above, so they only fill what those leave as plain dirt.
                SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, ModBiomes.FLOATING_JUNGLE, ModBiomes.FUNGLE_JUNGLE,
                        ModBiomes.JUNGLE_MARSH, ModBiomes.MYSTIC_FOREST), mudShore),
                SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, ModBiomes.SHATTERED_SWAMP),
                        shore(patchyMix(MUD, TUFF, CLAY))),
                SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, ModBiomes.DEEP_DARK_FOREST),
                        shore(patchyMix(MUD, MOSS_BLOCK, MOSSY_COBBLESTONE))),
                SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, ModBiomes.LARCH_FOREST),
                        shore(patchyMix(GRAVEL, COARSE_DIRT, MOSSY_COBBLESTONE))),
                SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, ModBiomes.TAIGA_SPIKES, ModBiomes.SHATTERED_TAIGA_SPIKES), taigaSpikeShore),
                SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, ModBiomes.JUNGLE_PILLARS),
                        shore(patchyMix(STONE, MOSSY_COBBLESTONE, MOSS_BLOCK))),
                SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, ModBiomes.MOORLANDS),
                        shore(patchyMix(GRAVEL, MUD, MOSSY_COBBLESTONE))),

                // Reference vanilla jungle rule kept from the original file.
                SurfaceRules.sequence(SurfaceRules.ifTrue(SurfaceRules.isBiome(biomes, Biomes.JUNGLE),
                        SurfaceRules.ifTrue(SurfaceRules.stoneDepthCheck(0, false, CaveSurface.FLOOR), grassOverDirt)))
        );
    }

    // A surface rule rather than ore veins: enough veins to fill this band cost far more, on the one-at-a-time feature queue.
    private static SurfaceRules.RuleSource glacierIceBand() {
        return SurfaceRules.ifTrue(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(GLACIER_ICE_BOTTOM), 0),
                SurfaceRules.ifTrue(SurfaceRules.not(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(GLACIER_ICE_TOP + 1), 0)), ICE));
    }

    // yBlockCheck(anchor, 0) is true when blockY >= anchor, so this pair bounds an exact single-Y layer.
    private static SurfaceRules.RuleSource singleYBand(int y, SurfaceRules.RuleSource color)
    {
        return SurfaceRules.ifTrue(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(y), 0),
                SurfaceRules.ifTrue(SurfaceRules.not(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(y + 1), 0)), color));
    }

    private static SurfaceRules.RuleSource sandOverFoundation(SurfaceRules.RuleSource top, SurfaceRules.RuleSource foundation)
    {
        // stoneDepthCheck(..., CaveSurface.FLOOR) also matches cave floors underground, so abovePreliminarySurface() is needed to keep this off cave walls.
        return SurfaceRules.ifTrue(SurfaceRules.abovePreliminarySurface(), SurfaceRules.sequence(
                SurfaceRules.ifTrue(SurfaceRules.stoneDepthCheck(TOP_DEPTH, false, CaveSurface.FLOOR), top),
                SurfaceRules.ifTrue(SurfaceRules.stoneDepthCheck(FOUNDATION_DEPTH, false, CaveSurface.FLOOR), foundation)));
    }

    // Turf reaches down to the lower edge only in patches, so the beach meets the grass along a ragged line.
    // Its soil is thin so that steep slopes show rock instead of bands of bare dirt.
    private static SurfaceRules.RuleSource islandTurfAboveBeach()
    {
        SurfaceRules.RuleSource turf = SurfaceRules.sequence(
                SurfaceRules.ifTrue(SurfaceRules.stoneDepthCheck(0, false, CaveSurface.FLOOR), SurfaceRules.sequence(
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(ModNoiseParameters.MEDIUM_PATCH, 0.4), MOSS_BLOCK),
                        GRASS_BLOCK)),
                SurfaceRules.ifTrue(SurfaceRules.stoneDepthCheck(1, false, CaveSurface.FLOOR), DIRT),
                SurfaceRules.ifTrue(SurfaceRules.stoneDepthCheck(FOUNDATION_DEPTH, false, CaveSurface.FLOOR),
                        patchyMix(STONE, MOSSY_COBBLESTONE, ANDESITE)));
        SurfaceRules.RuleSource beach = SurfaceRules.sequence(
                SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(ModNoiseParameters.SMALL_PATCH, 0.2),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(ModNoiseParameters.MEDIUM_PATCH, -0.12, 0.12),
                                SurfaceRules.ifTrue(randomBlocks("black_sand_streak", 0.7), BLACK_SAND))),
                SAND);

        return SurfaceRules.sequence(
                SurfaceRules.ifTrue(SurfaceRules.abovePreliminarySurface(), SurfaceRules.sequence(
                        SurfaceRules.ifTrue(SurfaceRules.yStartCheck(VerticalAnchor.absolute(LOWEST_UNBROKEN_ISLAND_TURF), 0), turf),
                        SurfaceRules.ifTrue(SurfaceRules.yStartCheck(VerticalAnchor.absolute(LOWEST_ISLAND_TURF), 0),
                                SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(ModNoiseParameters.MEDIUM_PATCH, 0.0), turf)))),
                sandOverFoundation(beach, SANDSTONE));
    }

    // The top patch only replaces the very top block (Bedrock's top_material scope); sandstone patches fill the whole top band (mid_material scope).
    private static SurfaceRules.RuleSource patchySandOverSandstone(SurfaceRules.RuleSource topPatch, double topPatchMinNoise, double topPatchMaxNoise, double sandstoneMinNoise, double sandstoneMaxNoise)
    {
        SurfaceRules.RuleSource patchyTop = SurfaceRules.sequence(
                SurfaceRules.ifTrue(SurfaceRules.stoneDepthCheck(0, false, CaveSurface.FLOOR),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(ModNoiseParameters.MEDIUM_PATCH, topPatchMinNoise, topPatchMaxNoise), topPatch)),
                SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(ModNoiseParameters.MEDIUM_PATCH, sandstoneMinNoise, sandstoneMaxNoise), SANDSTONE),
                SAND);
        return sandOverFoundation(patchyTop, SANDSTONE);
    }

    // Big podzol blobs; a larger-scale noise widens them in "dense" regions and shrinks them in "sparse" ones, like Bedrock's per-region podzol count.
    private static SurfaceRules.RuleSource moorlandPodzol() {
        return SurfaceRules.sequence(
                SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(ModNoiseParameters.PODZOL_REGION, 0.2, 1.0),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(ModNoiseParameters.PODZOL_PATCH, 0.0, 1.0), PODZOL)),
                SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(ModNoiseParameters.PODZOL_REGION, -0.2, 0.2),
                        SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(ModNoiseParameters.PODZOL_PATCH, 0.2, 1.0), PODZOL)),
                SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(ModNoiseParameters.PODZOL_PATCH, 0.4, 1.0), PODZOL));
    }

    // Layered like a cut-open amethyst geode; the rest stays vanilla grass.
    private static SurfaceRules.RuleSource exposedGeode() {
        SurfaceRules.ConditionSource inCalcite = SurfaceRules.noiseCondition2d(ModNoiseParameters.SMALL_PATCH, CALCITE_EDGE);
        SurfaceRules.ConditionSource inTuff = SurfaceRules.noiseCondition2d(ModNoiseParameters.SMALL_PATCH, TUFF_EDGE);
        SurfaceRules.ConditionSource onVein = SurfaceRules.noiseCondition2d(ModNoiseParameters.MEDIUM_PATCH, -0.05, 0.05);

        return SurfaceRules.ifTrue(SurfaceRules.abovePreliminarySurface(),
                SurfaceRules.ifTrue(SurfaceRules.stoneDepthCheck(TOP_DEPTH, false, CaveSurface.FLOOR),
                        SurfaceRules.sequence(
                                ditheredPatch(AMETHYST_EDGE, AMETHYST_BLOCK),
                                SurfaceRules.ifTrue(inCalcite, SurfaceRules.sequence(
                                        SurfaceRules.ifTrue(onVein, SMOOTH_BASALT),
                                        CALCITE)),
                                SurfaceRules.ifTrue(inTuff, SurfaceRules.ifTrue(randomBlocks("geode_basalt_fleck", 0.2), SMOOTH_BASALT)),
                                ditheredPatch(TUFF_EDGE, TUFF))));
    }

    private static SurfaceRules.RuleSource crystalShore() {
        return shore(SurfaceRules.sequence(
                SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(ModNoiseParameters.MEDIUM_PATCH, -0.04, 0.04), AMETHYST_BLOCK),
                SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(ModNoiseParameters.MEDIUM_PATCH, 0.2), CALCITE),
                SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(ModNoiseParameters.MEDIUM_PATCH, -Double.MAX_VALUE, -0.3), CLAY),
                SurfaceRules.ifTrue(randomBlocks("shore_gravel", 0.3), GRAVEL),
                TUFF));
    }

    // Dry land keeps its own top block but is lined below the waterline, so the banks' submerged sides don't show dirt.
    private static SurfaceRules.RuleSource shore(SurfaceRules.RuleSource mix) {
        SurfaceRules.ConditionSource belowWaterline = SurfaceRules.not(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(SEA_LEVEL), 0));
        SurfaceRules.ConditionSource underTopBlock = SurfaceRules.not(SurfaceRules.stoneDepthCheck(0, false, CaveSurface.FLOOR));
        SurfaceRules.ConditionSource underwater = SurfaceRules.not(SurfaceRules.waterBlockCheck(0, 0));

        return SurfaceRules.ifTrue(SurfaceRules.abovePreliminarySurface(),
                SurfaceRules.ifTrue(SurfaceRules.stoneDepthCheck(TOP_DEPTH, false, CaveSurface.FLOOR),
                        SurfaceRules.sequence(
                                SurfaceRules.ifTrue(underwater, mix),
                                SurfaceRules.ifTrue(underTopBlock, SurfaceRules.ifTrue(belowWaterline, mix)))));
    }

    private static SurfaceRules.RuleSource patchyMix(SurfaceRules.RuleSource base, SurfaceRules.RuleSource patch, SurfaceRules.RuleSource otherPatch) {
        return SurfaceRules.sequence(
                SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(ModNoiseParameters.MEDIUM_PATCH, 0.2), patch),
                SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(ModNoiseParameters.MEDIUM_PATCH, -Double.MAX_VALUE, -0.3), otherPatch),
                base);
    }

    private static SurfaceRules.RuleSource ditheredPatch(double edge, SurfaceRules.RuleSource material) {
        return SurfaceRules.sequence(
                SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(ModNoiseParameters.SMALL_PATCH, edge + DITHER_WIDTH), material),
                SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(ModNoiseParameters.SMALL_PATCH, edge),
                        SurfaceRules.ifTrue(randomBlocks("geode_dither", 0.67), material)),
                SurfaceRules.ifTrue(SurfaceRules.noiseCondition2d(ModNoiseParameters.SMALL_PATCH, edge - DITHER_WIDTH),
                        SurfaceRules.ifTrue(randomBlocks("geode_dither", 0.33), material)));
    }

    // A vertical gradient is the only per-block random condition; stretched this tall, its odds barely change with height.
    private static SurfaceRules.ConditionSource randomBlocks(String name, double chance) {
        int gradientHeight = 2000;
        int typicalSurfaceY = 90;
        int top = typicalSurfaceY + (int) (gradientHeight * chance);
        return SurfaceRules.verticalGradient("extrabiomes_" + name, VerticalAnchor.absolute(top - gradientHeight), VerticalAnchor.absolute(top));
    }

    private static SurfaceRules.RuleSource makeStateRule(Block block)
    {
        return SurfaceRules.state(block.defaultBlockState());
    }
}
