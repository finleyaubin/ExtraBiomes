package net.winepicfin.extrabiomes.worldgen.features.brycepillars;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.winepicfin.extrabiomes.ExtraBiomes;

/**
 * ConfiguredFeature/PlacedFeature bootstrap for {@link BrycePillarsFeature}, one entry per
 * distinct clay/hard-clay material combination found across the Bedrock biomes with
 * "bryce_pillars": true on their "minecraft:mesa" surface builder:
 * <pre>
 * cold_mesa_bryce.biome.json / lush_mesa_bryce.biome.json:
 *   hard_clay_material: hardened_clay, clay_material: stained_hardened_clay -> TERRACOTTA_KEY
 * desert_bryce.biome.json:
 *   hard_clay_material: sand,          clay_material: sand                 -> SAND_KEY (sandstone-bodied on Java)
 * shattered_swamp.biome.json / shattered_taiga_spikes.biome.json:
 *   hard_clay_material: stone,         clay_material: tuff                 -> TUFF_KEY
 * jungle_pillars.biome.json:
 *   hard_clay_material: stone,         clay_material: stone                -> STONE_KEY
 * </pre>
 * Bedrock's "stained_hardened_clay" has no single Java block equivalent (it's Bedrock's whole
 * colour-banded terracotta family) - TERRACOTTA_KEY approximates it with the same terracotta
 * colours vanilla's own {@code SurfaceRules.bandlands()} cycles through. Each entry below is a
 * background + streak-palette RECIPE - {@link BrycePillarsFeature} builds the actual 192-layer,
 * world-seed-derived array from that recipe (per the wiki's own description of vanilla's
 * badlands banding), rather than these being a fixed colour list or a per-block random pick.
 * That's what keeps a pillar's colouring consistent with the real terracotta banding at whatever
 * height it's standing at, instead of jumping between unrelated colours as height changes. The
 * same mechanism now also backs TUFF_KEY and STONE_KEY (previously flat single materials) for the
 * same reason.
 */
public class BryceMesaPillarFeatures {
    public static final ResourceKey<ConfiguredFeature<?, ?>> TERRACOTTA_KEY = registerKey("bryce_pillars_terracotta");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SAND_KEY = registerKey("bryce_pillars_sand");
    public static final ResourceKey<ConfiguredFeature<?, ?>> TUFF_KEY = registerKey("bryce_pillars_tuff");
    public static final ResourceKey<ConfiguredFeature<?, ?>> STONE_KEY = registerKey("bryce_pillars_stone");

    public static final ResourceKey<ConfiguredFeature<?, ?>> SHORT_MUD_STALAGMITE_KEY = registerKey("desert_bryce_short_mud_stalagmite");
    public static final ResourceKey<ConfiguredFeature<?, ?>> TALL_MUD_STALAGMITE_KEY = registerKey("desert_bryce_tall_mud_stalagmite");
    public static final ResourceKey<PlacedFeature> SHORT_MUD_STALAGMITE_PLACED_KEY = placedKey("desert_bryce_short_mud_stalagmite");
    public static final ResourceKey<PlacedFeature> TALL_MUD_STALAGMITE_PLACED_KEY = placedKey("desert_bryce_tall_mud_stalagmite");

    public static final ResourceKey<PlacedFeature> TERRACOTTA_PLACED_KEY = placedKey("bryce_pillars_terracotta");
    public static final ResourceKey<PlacedFeature> SAND_PLACED_KEY = placedKey("bryce_pillars_sand");
    public static final ResourceKey<PlacedFeature> TUFF_PLACED_KEY = placedKey("bryce_pillars_tuff");
    public static final ResourceKey<PlacedFeature> STONE_PLACED_KEY = placedKey("bryce_pillars_stone");

    private static ResourceKey<ConfiguredFeature<?, ?>> registerKey(String name) {
        return ResourceKey.create(Registry.CONFIGURED_FEATURE_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, name));
    }

    private static ResourceKey<PlacedFeature> placedKey(String name) {
        return ResourceKey.create(Registry.PLACED_FEATURE_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, name));
    }
}
