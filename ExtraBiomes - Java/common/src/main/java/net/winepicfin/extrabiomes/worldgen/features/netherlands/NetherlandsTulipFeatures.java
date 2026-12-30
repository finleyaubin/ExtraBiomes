package net.winepicfin.extrabiomes.worldgen.features.netherlands;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.winepicfin.extrabiomes.ExtraBiomes;

public class NetherlandsTulipFeatures {
    public static final TagKey<Block> TULIP_REPLACEABLE = TagKey.create(Registry.BLOCK_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, "netherlands_tulip_replaceable"));

    public static final ResourceKey<ConfiguredFeature<?, ?>> TULIP_FIELD_KEY = ResourceKey.create(Registry.CONFIGURED_FEATURE_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, "netherlands_tulip_field"));
    public static final ResourceKey<PlacedFeature> TULIP_FIELD_PLACED_KEY = ResourceKey.create(Registry.PLACED_FEATURE_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, "netherlands_tulip_field"));

}
