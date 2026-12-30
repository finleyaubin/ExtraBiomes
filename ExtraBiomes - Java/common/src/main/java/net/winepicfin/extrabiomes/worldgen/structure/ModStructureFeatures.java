package net.winepicfin.extrabiomes.worldgen.structure;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.Registry;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.winepicfin.extrabiomes.ExtraBiomes;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.winepicfin.extrabiomes.worldgen.structure.piratecove.PirateCoveShipPiece;
import net.winepicfin.extrabiomes.worldgen.structure.piratecove.PirateCoveStructure;
import net.winepicfin.extrabiomes.worldgen.structure.piratevillage.PirateVillageStructure;
import net.winepicfin.extrabiomes.worldgen.structure.windmill.WindmillStructure;

public class ModStructureFeatures {
    public static final DeferredRegister<StructureFeature<?>> STRUCTURE_FEATURES =
            DeferredRegister.create(ExtraBiomes.MOD_ID, Registry.STRUCTURE_FEATURE_REGISTRY);

    public static final RegistrySupplier<SurfaceJigsawFeature> SURFACE_JIGSAW =
            STRUCTURE_FEATURES.register("surface_jigsaw", SurfaceJigsawFeature::new);
    public static final RegistrySupplier<WindmillStructure> WINDMILL =
            STRUCTURE_FEATURES.register("windmill", WindmillStructure::new);
    public static final RegistrySupplier<PirateVillageStructure> PIRATE_VILLAGE =
            STRUCTURE_FEATURES.register("pirate_village", PirateVillageStructure::new);
    public static final RegistrySupplier<PirateCoveStructure> PIRATE_COVE =
            STRUCTURE_FEATURES.register("pirate_cove", PirateCoveStructure::new);

    public static final DeferredRegister<StructurePieceType> PIECE_TYPES =
            DeferredRegister.create(ExtraBiomes.MOD_ID, Registry.STRUCTURE_PIECE_REGISTRY);
    public static final RegistrySupplier<StructurePieceType> PIRATE_COVE_SHIP = PIECE_TYPES.register("pirate_cove_ship",
            () -> (StructurePieceType.StructureTemplateType) PirateCoveShipPiece::new);

    public static void register() {
        STRUCTURE_FEATURES.register();
        PIECE_TYPES.register();
    }
}
