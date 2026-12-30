package net.winepicfin.extrabiomes.fabric.fluid;

import net.minecraft.core.Registry;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.world.level.material.Fluid;
import net.winepicfin.extrabiomes.ExtraBiomes;

public class ModFluids {
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(ExtraBiomes.MOD_ID, Registry.FLUID_REGISTRY);

    public static final RegistrySupplier<Fluid> SOURCE_GOO = FLUIDS.register("source_goo", GooFluid.Source::new);
    public static final RegistrySupplier<Fluid> FLOWING_GOO = FLUIDS.register("flowing_goo", GooFluid.Flowing::new);

    public static void register() {
        FLUIDS.register();
    }
}
