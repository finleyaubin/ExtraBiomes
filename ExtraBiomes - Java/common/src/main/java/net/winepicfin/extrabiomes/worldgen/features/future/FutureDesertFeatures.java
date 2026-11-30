package net.winepicfin.extrabiomes.worldgen.features.future;

import com.mojang.serialization.MapCodec;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.winepicfin.extrabiomes.ExtraBiomes;

import java.util.List;

public class FutureDesertFeatures {
    public static final DeferredRegister<MapCodec<? extends Feature>> FEATURES = DeferredRegister.create(ExtraBiomes.MOD_ID, Registries.FEATURE_TYPE);

    public static final RegistrySupplier<MapCodec<CircuitBoardFeature>> CIRCUIT_BOARD_FEATURE =
            FEATURES.register("circuit_board", () -> CircuitBoardFeature.CODEC);

    public static void register() {
        FEATURES.register();
    }

    private static final int CHUNKS_PER_CIRCUIT = 2;

    public static final ResourceKey<Feature> CIRCUIT_BOARD_KEY =
            ResourceKey.create(Registries.FEATURE, Identifier.fromNamespaceAndPath(ExtraBiomes.MOD_ID, "future_desert_circuit_board"));
    public static final ResourceKey<PlacedFeature> CIRCUIT_BOARD_PLACED_KEY =
            ResourceKey.create(Registries.PLACED_FEATURE, Identifier.fromNamespaceAndPath(ExtraBiomes.MOD_ID, "future_desert_circuit_board"));

    public static void bootstrapConfigured(BootstrapContext<Feature> context) {
        context.register(CIRCUIT_BOARD_KEY, new CircuitBoardFeature());
    }

    public static void bootstrapPlaced(BootstrapContext<PlacedFeature> context) {
        context.register(CIRCUIT_BOARD_PLACED_KEY, new PlacedFeature(
                context.lookup(Registries.FEATURE).getOrThrow(CIRCUIT_BOARD_KEY),
                List.of(RarityFilter.onAverageOnceEvery(CHUNKS_PER_CIRCUIT), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_WORLD_SURFACE, BiomeFilter.biome())));
    }
}
