package net.winepicfin.extrabiomes.worldgen.tree.custom;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.Registry;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.winepicfin.extrabiomes.ExtraBiomes;
import net.winepicfin.extrabiomes.platform.ExtraBiomesExpectPlatform;

public class ModFoliagePlacerTypes {
    public static final DeferredRegister<FoliagePlacerType<?>> FOLIAGE_PLACER = DeferredRegister.create(ExtraBiomes.MOD_ID, Registry.FOLIAGE_PLACER_TYPE_REGISTRY);
    public static final RegistrySupplier<FoliagePlacerType<LarchFoliagePlacer>> LARCH_FOLIAGE_PLACER = FOLIAGE_PLACER.register("larch_foliage_placer", () -> ExtraBiomesExpectPlatform.createFoliagePlacerType(LarchFoliagePlacer.CODEC));
    public static final RegistrySupplier<FoliagePlacerType<RoundedCrownFoliagePlacer>> ROUNDED_CROWN_FOLIAGE_PLACER = FOLIAGE_PLACER.register("rounded_crown_foliage_placer", () -> ExtraBiomesExpectPlatform.createFoliagePlacerType(RoundedCrownFoliagePlacer.CODEC));

    public static void register() {
        FOLIAGE_PLACER.register();
    }
}
