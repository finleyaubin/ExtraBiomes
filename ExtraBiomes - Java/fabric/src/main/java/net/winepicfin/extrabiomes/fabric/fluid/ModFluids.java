package net.winepicfin.extrabiomes.fabric.fluid;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.material.Fluid;
import net.winepicfin.extrabiomes.ExtraBiomes;

public class ModFluids {
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(ExtraBiomes.MOD_ID, Registries.FLUID);

    // Id kept from before 26.4 merged source and flowing fluids, so existing worlds still resolve it.
    public static final RegistrySupplier<Fluid> GOO = FLUIDS.register("source_goo", GooFluid::new);

    public static void register() {
        FLUIDS.register();
    }
}
