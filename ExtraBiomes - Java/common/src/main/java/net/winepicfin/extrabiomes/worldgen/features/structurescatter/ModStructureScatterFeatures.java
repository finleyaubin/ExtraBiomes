package net.winepicfin.extrabiomes.worldgen.features.structurescatter;

import net.minecraft.core.Registry;
import net.minecraft.world.level.levelgen.feature.Feature;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.winepicfin.extrabiomes.ExtraBiomes;

/**
 * Registers the {@link SingleStructureFeature} Feature type itself (Registry.FEATURE_REGISTRY) so it has
 * a stable id ("extrabiomes:single_structure") and can be referenced from any subsystem's
 * ConfiguredFeature. This must be called once from the mod's main class - it is NOT part of the
 * per-world-generation ConfiguredFeature/PlacedFeature bootstrap (that happens in
 * Registry.CONFIGURED_FEATURE_REGISTRY / Registry.PLACED_FEATURE_REGISTRY via the datagen RegistrySetBuilder).
 */
public class ModStructureScatterFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(ExtraBiomes.MOD_ID, Registry.FEATURE_REGISTRY);

    public static final RegistrySupplier<SingleStructureFeature> SINGLE_STRUCTURE = FEATURES.register("single_structure", () -> new SingleStructureFeature(SingleStructureConfiguration.CODEC));

    public static void register() {
        FEATURES.register();
    }
}
