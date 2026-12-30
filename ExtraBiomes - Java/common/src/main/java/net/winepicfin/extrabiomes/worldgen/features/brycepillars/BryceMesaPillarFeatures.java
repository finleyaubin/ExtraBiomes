package net.winepicfin.extrabiomes.worldgen.features.brycepillars;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.winepicfin.extrabiomes.ExtraBiomes;

// One key per clay/hard-clay combination in the Bedrock "bryce_pillars" mesa surface builders.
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
