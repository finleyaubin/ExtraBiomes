package net.winepicfin.extrabiomes.entity;

import net.minecraft.world.level.block.entity.BlockEntityType;
import dev.architectury.registry.registries.DeferredRegister;
import net.minecraft.core.Registry;
import dev.architectury.registry.registries.RegistrySupplier;
import net.winepicfin.extrabiomes.ExtraBiomes;
import net.winepicfin.extrabiomes.block.ModBlocks;

public class ModBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>>BLOCK_ENTITIES = DeferredRegister.create(ExtraBiomes.MOD_ID, Registry.BLOCK_ENTITY_TYPE_REGISTRY);

    public static final RegistrySupplier<BlockEntityType<ModSignBlockEntity>>MOD_SIGN=BLOCK_ENTITIES.register("mod_sign",()->BlockEntityType.Builder.of(ModSignBlockEntity::new,
            ModBlocks.MYSTIC_SIGN.get(),ModBlocks.MYSTIC_WALL_SIGN.get(),
            ModBlocks.PALM_SIGN.get(),ModBlocks.PALM_WALL_SIGN.get(),
            ModBlocks.SKY_SIGN.get(),ModBlocks.SKY_WALL_SIGN.get(),
            ModBlocks.GILDED_SKY_SIGN.get(),ModBlocks.GILDED_SKY_WALL_SIGN.get(),
            ModBlocks.LARCH_SIGN.get(),ModBlocks.LARCH_WALL_SIGN.get()).build(null));
    public static void register() {
        BLOCK_ENTITIES.register();
    }
}
