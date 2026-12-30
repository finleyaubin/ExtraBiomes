package net.winepicfin.extrabiomes.worldgen.features.structurescatter;

import net.minecraft.core.Registry;
import net.minecraft.world.level.levelgen.feature.Feature;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.winepicfin.extrabiomes.ExtraBiomes;

// Gives SingleStructureFeature a stable id that the configured feature JSON refers to.
public class ModStructureScatterFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(ExtraBiomes.MOD_ID, Registry.FEATURE_REGISTRY);

    public static final RegistrySupplier<SingleStructureFeature> SINGLE_STRUCTURE = FEATURES.register("single_structure", () -> new SingleStructureFeature(SingleStructureConfiguration.CODEC));

    public static void register() {
        FEATURES.register();
    }
}
