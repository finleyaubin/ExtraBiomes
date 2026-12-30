package net.winepicfin.extrabiomes.worldgen.features.netherlands;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.winepicfin.extrabiomes.ExtraBiomes;

// Ports Bedrock's the_netherlands/*_ore_feature veins: Bedrock "count" is vein size, its feature_rules "iterations" is veins per chunk.
public class NetherlandsOreFeatures {
    public static final ResourceKey<ConfiguredFeature<?, ?>> COAL_ORE_KEY = key("netherlands_coal_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> COPPER_ORE_KEY = key("netherlands_copper_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DIAMOND_ORE_KEY = key("netherlands_diamond_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> EMERALD_ORE_KEY = key("netherlands_emerald_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GOLD_ORE_KEY = key("netherlands_gold_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> IRON_ORE_KEY = key("netherlands_iron_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LAPIS_ORE_KEY = key("netherlands_lapis_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> QUARTZ_ORE_KEY = key("netherlands_quartz_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> REDSTONE_ORE_KEY = key("netherlands_redstone_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BASALT_BLOBS_KEY = key("netherlands_basalt_blobs");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BLACKSTONE_BLOBS_KEY = key("netherlands_blackstone_blobs");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BASALT_PILLAR_KEY = key("netherlands_basalt_pillar");

    public static final ResourceKey<PlacedFeature> COAL_ORE_PLACED_KEY = placedKey("netherlands_coal_ore");
    public static final ResourceKey<PlacedFeature> COPPER_ORE_PLACED_KEY = placedKey("netherlands_copper_ore");
    public static final ResourceKey<PlacedFeature> DIAMOND_ORE_PLACED_KEY = placedKey("netherlands_diamond_ore");
    public static final ResourceKey<PlacedFeature> EMERALD_ORE_PLACED_KEY = placedKey("netherlands_emerald_ore");
    public static final ResourceKey<PlacedFeature> GOLD_ORE_PLACED_KEY = placedKey("netherlands_gold_ore");
    public static final ResourceKey<PlacedFeature> IRON_ORE_PLACED_KEY = placedKey("netherlands_iron_ore");
    public static final ResourceKey<PlacedFeature> LAPIS_ORE_PLACED_KEY = placedKey("netherlands_lapis_ore");
    public static final ResourceKey<PlacedFeature> QUARTZ_ORE_PLACED_KEY = placedKey("netherlands_quartz_ore");
    public static final ResourceKey<PlacedFeature> REDSTONE_ORE_PLACED_KEY = placedKey("netherlands_redstone_ore");
    public static final ResourceKey<PlacedFeature> BASALT_BLOBS_PLACED_KEY = placedKey("netherlands_basalt_blobs");
    public static final ResourceKey<PlacedFeature> BLACKSTONE_BLOBS_PLACED_KEY = placedKey("netherlands_blackstone_blobs");
    public static final ResourceKey<PlacedFeature> BASALT_PILLAR_PLACED_KEY = placedKey("netherlands_basalt_pillar");

    private static ResourceKey<ConfiguredFeature<?, ?>> key(String name) {
        return ResourceKey.create(Registry.CONFIGURED_FEATURE_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, name));
    }

    private static ResourceKey<PlacedFeature> placedKey(String name) {
        return ResourceKey.create(Registry.PLACED_FEATURE_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, name));
    }
}
