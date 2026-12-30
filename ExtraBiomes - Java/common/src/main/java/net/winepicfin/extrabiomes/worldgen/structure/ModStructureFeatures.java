package net.winepicfin.extrabiomes.worldgen.structure;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.Registry;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.winepicfin.extrabiomes.ExtraBiomes;
import net.winepicfin.extrabiomes.worldgen.structure.windmill.WindmillStructure;

public class ModStructureFeatures {
    public static final DeferredRegister<StructureFeature<?>> STRUCTURE_FEATURES =
            DeferredRegister.create(ExtraBiomes.MOD_ID, Registry.STRUCTURE_FEATURE_REGISTRY);

    public static final RegistrySupplier<SurfaceJigsawFeature> SURFACE_JIGSAW =
            STRUCTURE_FEATURES.register("surface_jigsaw", SurfaceJigsawFeature::new);
    public static final RegistrySupplier<WindmillStructure> WINDMILL =
            STRUCTURE_FEATURES.register("windmill", WindmillStructure::new);

    public static void register() {
        STRUCTURE_FEATURES.register();
    }
}
