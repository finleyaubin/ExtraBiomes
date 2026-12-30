package net.winepicfin.extrabiomes.worldgen.structure.windmill;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.Registry;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.winepicfin.extrabiomes.ExtraBiomes;
import net.winepicfin.extrabiomes.worldgen.structure.piratevillage.PirateVillageStructure;
import net.winepicfin.extrabiomes.worldgen.structure.piratecove.PirateCoveShipPiece;
import net.winepicfin.extrabiomes.worldgen.structure.piratecove.PirateCoveStructure;

/**
 * Registers {@link WindmillStructure}'s {@link StructureType} itself (Registry.STRUCTURE_TYPE_REGISTRY, a plain
 * synchronous registry, unlike Structure/StructureSet/StructureTemplatePool which are dynamic/datapack
 * registries populated via the datagen RegistrySetBuilder - see {@link WindmillStructures}) - same split
 * as {@link net.winepicfin.extrabiomes.worldgen.features.structurescatter.ModStructureScatterFeatures}
 * does for its own Feature type. Call {@link #register()} once from the mod's main class.
 */
public class ModStructureTypes {
    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES = DeferredRegister.create(ExtraBiomes.MOD_ID, Registry.STRUCTURE_TYPE_REGISTRY);

    public static final RegistrySupplier<StructureType<WindmillStructure>> WINDMILL = STRUCTURE_TYPES.register("windmill", () -> () -> WindmillStructure.CODEC);
    public static final RegistrySupplier<StructureType<PirateVillageStructure>> PIRATE_VILLAGE = STRUCTURE_TYPES.register("pirate_village", () -> () -> PirateVillageStructure.CODEC);
    public static final RegistrySupplier<StructureType<PirateCoveStructure>> PIRATE_COVE = STRUCTURE_TYPES.register("pirate_cove", () -> () -> PirateCoveStructure.CODEC);

    public static final DeferredRegister<StructurePieceType> PIECE_TYPES = DeferredRegister.create(ExtraBiomes.MOD_ID, Registry.STRUCTURE_PIECE_REGISTRY);

    public static final RegistrySupplier<StructurePieceType> PIRATE_COVE_SHIP = PIECE_TYPES.register("pirate_cove_ship",
            () -> (StructurePieceType.StructureTemplateType) PirateCoveShipPiece::new);

    public static void register() {
        STRUCTURE_TYPES.register();
        PIECE_TYPES.register();
    }
}
