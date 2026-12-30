package net.winepicfin.extrabiomes.worldgen.features.brycepillars;

import net.minecraft.core.Registry;
import net.minecraft.world.level.levelgen.feature.Feature;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.winepicfin.extrabiomes.ExtraBiomes;

// Gives BrycePillarsFeature a stable id that the configured feature JSON refers to.
public class ModBrycePillarsFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(ExtraBiomes.MOD_ID, Registry.FEATURE_REGISTRY);

    public static final RegistrySupplier<BrycePillarsFeature> BRYCE_PILLARS =
            FEATURES.register("bryce_pillars", () -> new BrycePillarsFeature(BrycePillarsConfiguration.CODEC));

    public static void register() {
        FEATURES.register();
    }
}
