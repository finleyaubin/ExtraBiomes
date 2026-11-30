package net.winepicfin.extrabiomes.worldgen.features.future;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.winepicfin.extrabiomes.ExtraBiomes;

import java.util.List;

public class FutureDesertFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(ExtraBiomes.MOD_ID, Registries.FEATURE);

    public static final RegistrySupplier<CircuitBoardFeature> CIRCUIT_BOARD_FEATURE =
            FEATURES.register("circuit_board", () -> new CircuitBoardFeature(NoneFeatureConfiguration.CODEC));

    public static void register() {
        FEATURES.register();
    }

    private static final int CHUNKS_PER_CIRCUIT = 2;

    public static final ResourceKey<ConfiguredFeature<?, ?>> CIRCUIT_BOARD_KEY =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath(ExtraBiomes.MOD_ID, "future_desert_circuit_board"));
    public static final ResourceKey<PlacedFeature> CIRCUIT_BOARD_PLACED_KEY =
            ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath(ExtraBiomes.MOD_ID, "future_desert_circuit_board"));

    public static void bootstrapConfigured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        context.register(CIRCUIT_BOARD_KEY, new ConfiguredFeature<>(CIRCUIT_BOARD_FEATURE.get(), NoneFeatureConfiguration.INSTANCE));
    }

    public static void bootstrapPlaced(BootstrapContext<PlacedFeature> context) {
        context.register(CIRCUIT_BOARD_PLACED_KEY, new PlacedFeature(
                context.lookup(Registries.CONFIGURED_FEATURE).getOrThrow(CIRCUIT_BOARD_KEY),
                List.of(RarityFilter.onAverageOnceEvery(CHUNKS_PER_CIRCUIT), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_WORLD_SURFACE, BiomeFilter.biome())));
    }
}
