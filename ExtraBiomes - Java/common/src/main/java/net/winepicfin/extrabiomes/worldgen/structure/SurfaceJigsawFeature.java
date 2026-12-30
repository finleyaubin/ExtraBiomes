package net.winepicfin.extrabiomes.worldgen.structure;

import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.PieceGenerator;
import net.minecraft.world.level.levelgen.structure.pieces.PieceGeneratorSupplier;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** A jigsaw structure with a chosen start height and heightmap, which 1.18.2's vanilla jigsaw types do not offer. */
public class SurfaceJigsawFeature extends StructureFeature<SurfaceJigsawConfiguration> {
    public SurfaceJigsawFeature() {
        super(SurfaceJigsawConfiguration.CODEC, SurfaceJigsawFeature::createGenerator);
    }

    @Override
    public GenerationStep.Decoration step() {
        return GenerationStep.Decoration.SURFACE_STRUCTURES;
    }

    private static Optional<PieceGenerator<SurfaceJigsawConfiguration>> createGenerator(
            PieceGeneratorSupplier.Context<SurfaceJigsawConfiguration> context) {
        SurfaceJigsawConfiguration config = context.config();
        WorldgenRandom random = new WorldgenRandom(new LegacyRandomSource(0L));
        random.setLargeFeatureSeed(context.seed(), context.chunkPos().x, context.chunkPos().z);
        Rotation rotation = Rotation.getRandom(random);

        return JigsawPieces.createStartPiece(context, config.startPool().value(), random, rotation,
                        config.startHeight(), config.projectStartToHeightmap())
                .map(start -> (pieces, pieceContext) -> {
                    List<PoolElementStructurePiece> placed = new ArrayList<>();
                    placed.add(start);
                    // This overload has no distance limit; the other stops at 80 blocks, which crops Sky City.
                    JigsawPlacement.addPieces(context.registryAccess(), start, config.size(), PoolElementStructurePiece::new,
                            context.chunkGenerator(), context.structureManager(), placed, random, context.heightAccessor());
                    placed.forEach(pieces::addPiece);
                });
    }
}
