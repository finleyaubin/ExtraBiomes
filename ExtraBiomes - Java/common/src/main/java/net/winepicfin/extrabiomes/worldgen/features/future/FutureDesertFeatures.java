package net.winepicfin.extrabiomes.worldgen.features.future;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.winepicfin.extrabiomes.ExtraBiomes;

public class FutureDesertFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(ExtraBiomes.MOD_ID, Registry.FEATURE_REGISTRY);

    public static final RegistrySupplier<CircuitBoardFeature> CIRCUIT_BOARD_FEATURE =
            FEATURES.register("circuit_board", () -> new CircuitBoardFeature(NoneFeatureConfiguration.CODEC));

    public static void register() {
        FEATURES.register();
    }

    public static final ResourceKey<ConfiguredFeature<?, ?>> CIRCUIT_BOARD_KEY =
            ResourceKey.create(Registry.CONFIGURED_FEATURE_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, "future_desert_circuit_board"));
    public static final ResourceKey<PlacedFeature> CIRCUIT_BOARD_PLACED_KEY =
            ResourceKey.create(Registry.PLACED_FEATURE_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, "future_desert_circuit_board"));

}
