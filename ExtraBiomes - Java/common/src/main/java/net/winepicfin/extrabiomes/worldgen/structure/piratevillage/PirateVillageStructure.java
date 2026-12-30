package net.winepicfin.extrabiomes.worldgen.structure.piratevillage;

import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.PieceGenerator;
import net.minecraft.world.level.levelgen.structure.pieces.PieceGeneratorSupplier;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.winepicfin.extrabiomes.worldgen.structure.JigsawPieces;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * A jigsaw village that only starts on a flat stretch of shore and only keeps jetties that reach water.
 * Minecraft gained these limits as pool element settings (corner_constraint) after this version.
 */
public class PirateVillageStructure extends StructureFeature<PirateVillageConfiguration> {
    private static final int LOWEST_PLAZA_FLOOR = 63;
    private static final int HIGHEST_PLAZA_FLOOR = 72;
    private static final int LOWEST_SHORE = 60;
    private static final int HIGHEST_SHORE = 74;
    private static final int SHORE_CHECK_PADDING = 4;
    private static final int HIGHEST_GROUND_UNDER_WATER = 62;
    private static final String JETTY_TEMPLATE = "extrabiomes:pirate_village/jetty";

    public PirateVillageStructure() {
        super(PirateVillageConfiguration.CODEC, PirateVillageStructure::createGenerator);
    }

    @Override
    public GenerationStep.Decoration step() {
        return GenerationStep.Decoration.SURFACE_STRUCTURES;
    }

    private static Optional<PieceGenerator<PirateVillageConfiguration>> createGenerator(
            PieceGeneratorSupplier.Context<PirateVillageConfiguration> context) {
        PirateVillageConfiguration config = context.config();
        WorldgenRandom random = new WorldgenRandom(new LegacyRandomSource(0L));
        random.setLargeFeatureSeed(context.seed(), context.chunkPos().x, context.chunkPos().z);
        return JigsawPieces.createStartPiece(context, config.startPool().value(), random, Rotation.getRandom(random),
                        0, Optional.of(Heightmap.Types.WORLD_SURFACE_WG))
                .filter(plaza -> plazaStandsOnShore(context, plaza.getBoundingBox()))
                .map(plaza -> {
                    List<PoolElementStructurePiece> placed = new ArrayList<>();
                    placed.add(plaza);
                    JigsawPlacement.addPieces(context.registryAccess(), plaza, config.size(), PoolElementStructurePiece::new,
                            context.chunkGenerator(), context.structureManager(), placed, random, context.heightAccessor());
                    placed.removeIf(piece -> isDryJetty(context, piece));
                    return (pieces, pieceContext) -> placed.forEach(pieces::addPiece);
                });
    }

    private static boolean plazaStandsOnShore(PieceGeneratorSupplier.Context<?> context, BoundingBox plaza) {
        if (plaza.minY() < LOWEST_PLAZA_FLOOR || plaza.minY() > HIGHEST_PLAZA_FLOOR) {
            return false;
        }
        for (int x : new int[]{plaza.minX() - SHORE_CHECK_PADDING, plaza.maxX() + SHORE_CHECK_PADDING}) {
            for (int z : new int[]{plaza.minZ() - SHORE_CHECK_PADDING, plaza.maxZ() + SHORE_CHECK_PADDING}) {
                int ground = groundLevel(context, x, z);
                if (ground < LOWEST_SHORE || ground > HIGHEST_SHORE) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean isDryJetty(PieceGeneratorSupplier.Context<?> context, StructurePiece piece) {
        if (!(piece instanceof PoolElementStructurePiece element) || !element.getElement().toString().contains(JETTY_TEMPLATE)) {
            return false;
        }
        BoundingBox box = element.getBoundingBox();
        for (int x : new int[]{box.minX(), box.maxX()}) {
            for (int z : new int[]{box.minZ(), box.maxZ()}) {
                if (groundLevel(context, x, z) <= HIGHEST_GROUND_UNDER_WATER) {
                    return false;
                }
            }
        }
        return true;
    }

    // The height of the highest solid block, ignoring water.
    private static int groundLevel(PieceGeneratorSupplier.Context<?> context, int x, int z) {
        return context.chunkGenerator().getFirstFreeHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor()) - 1;
    }
}
