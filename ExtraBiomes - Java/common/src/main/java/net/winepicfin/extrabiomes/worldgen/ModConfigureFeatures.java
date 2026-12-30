package net.winepicfin.extrabiomes.worldgen;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.winepicfin.extrabiomes.ExtraBiomes;

public class ModConfigureFeatures {
    public static final ResourceKey<ConfiguredFeature<?, ?>> MYSTIC_KEY = registerKey("mystic");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MYSTIC_LARGE_KEY = registerKey("mystic_large");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MYSTIC_SELECT_KEY = registerKey("mystic_select");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SKY_KEY = registerKey("sky");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CHARRED_KEY = registerKey("charred");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LARCH_KEY = registerKey("larch");

    public static final ResourceKey<ConfiguredFeature<?, ?>> LUSH_GRASS_KEY = registerKey("lush_grass");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GRAND_OASIS_DEAD_BUSH_KEY = registerKey("grand_oasis_dead_bush");

    private static ResourceKey<ConfiguredFeature<?, ?>> registerKey(String name){
        return ResourceKey.create(Registry.CONFIGURED_FEATURE_REGISTRY,new ResourceLocation(ExtraBiomes.MOD_ID, name));
    }

}
