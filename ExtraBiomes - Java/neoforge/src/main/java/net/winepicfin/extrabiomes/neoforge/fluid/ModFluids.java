package net.winepicfin.extrabiomes.neoforge.fluid;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.winepicfin.extrabiomes.ExtraBiomes;
import net.winepicfin.extrabiomes.block.ModBlocks;
import net.winepicfin.extrabiomes.item.ModItems;

public class ModFluids {

    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(ExtraBiomes.MOD_ID, Registries.FLUID);
    // Keeps the pre-26.4 "source" id so saved worlds still resolve it.
    public static final RegistrySupplier<FlowingFluid> GOO = FLUIDS.register("source_goo", () -> new GooFluid(
            Fluid.Properties.of()
                    .bucketItem(ResourceKey.create(Registries.ITEM, ModItems.BUCKET_OF_GOO.getId()))
                    .descriptionId("fluid_type.extrabiomes.goo_fluid")
                    .explosionResistance(1.0F)
                    .fallDistanceMultiplier(0.5F)
                    .pathfindable(),
            ModBlocks.GOO));

    public static void register(){
        FLUIDS.register();
    }
}
