package net.winepicfin.extrabiomes.worldgen.structure.windmill;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureFeatureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.PieceGenerator;
import net.minecraft.world.level.levelgen.structure.pieces.PieceGeneratorSupplier;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.winepicfin.extrabiomes.platform.ExtraBiomesExpectPlatform;
import net.winepicfin.extrabiomes.worldgen.structure.JigsawPieces;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.Random;

/**
 * A single-piece structure with a fixed rotation (windmill.nbt's doors and trapdoor only line up as captured), a Create
 * variant of the start pool, and a post-placement step. windmill.nbt has no jigsaw blocks, so nothing is expanded.
 */
public class WindmillStructure extends StructureFeature<WindmillConfiguration> {
    public WindmillStructure() {
        super(WindmillConfiguration.CODEC, WindmillStructure::createGenerator, WindmillStructure::afterPlace);
    }

    @Override
    public GenerationStep.Decoration step() {
        return GenerationStep.Decoration.SURFACE_STRUCTURES;
    }

    private static Optional<PieceGenerator<WindmillConfiguration>> createGenerator(PieceGeneratorSupplier.Context<WindmillConfiguration> context) {
        WindmillConfiguration config = context.config();
        // 1.18.2 placements have no exclusion_zone, so the 1.19 rule is applied here.
        if (context.chunkGenerator().hasFeatureChunkInRange(config.excludedSet(), context.seed(),
                context.chunkPos().x, context.chunkPos().z, config.exclusionChunks())) {
            return Optional.empty();
        }

        WorldgenRandom random = new WorldgenRandom(new LegacyRandomSource(0L));
        random.setLargeFeatureSeed(context.seed(), context.chunkPos().x, context.chunkPos().z);
        StructureTemplatePool pool = (ExtraBiomesExpectPlatform.isCreateLoaded() ? config.createStartPool() : config.startPool()).value();
        return JigsawPieces.createStartPiece(context, pool, random, Rotation.NONE, 0, Optional.of(config.projectStartToHeightmap()))
                .map(piece -> (pieces, pieceContext) -> pieces.addPiece(piece));
    }

    /**
     * {@code afterPlace} fires once per chunk that intersects the structure (see
     * {@link net.minecraft.world.level.levelgen.structure.StructureStart#placeInChunk}), each time with
     * {@code box} restricted to that one chunk's column - not once for the whole structure. Both steps
     * below are scoped to just the overlap between the piece and this call's box, so together, repeated
     * calls across every intersecting chunk cover the whole structure exactly once.
     */
    private static void afterPlace(WorldGenLevel level, StructureFeatureManager structureManager, ChunkGenerator chunkGenerator, Random random, BoundingBox box, ChunkPos chunkPos, PiecesContainer pieces) {
        if (pieces.pieces().isEmpty()) {
            return;
        }
        StructurePiece piece = pieces.pieces().get(0);
        if (!(piece instanceof PoolElementStructurePiece)) {
            return;
        }

        BoundingBox overlap = intersect(piece.getBoundingBox(), box);
        if (overlap == null) {
            return;
        }

        recomputeConnectableShapes(level, overlap);
        ExtraBiomesExpectPlatform.applyWindmillCreateCompat(level, overlap);
    }

    @Nullable
    private static BoundingBox intersect(BoundingBox a, BoundingBox b) {
        int minX = Math.max(a.minX(), b.minX());
        int minY = Math.max(a.minY(), b.minY());
        int minZ = Math.max(a.minZ(), b.minZ());
        int maxX = Math.min(a.maxX(), b.maxX());
        int maxY = Math.min(a.maxY(), b.maxY());
        int maxZ = Math.min(a.maxZ(), b.maxZ());
        if (minX > maxX || minY > maxY || minZ > maxZ) {
            return null;
        }
        return new BoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
    }

    /**
     * SinglePoolElement (vanilla, used by our single-piece template pools) always places with
     * {@code StructurePlaceSettings.setKnownShape(true)}, which skips the neighbour-shape recompute pass
     * {@link net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate#placeInWorld}
     * would otherwise run - fine for a template captured (via structure block) from a rendered world, whose
     * fence/wall/pane connection booleans are already baked in correctly by the game itself, but not
     * guaranteed for every template. Re-running vanilla's own {@link Block#updateFromNeighbourShapes} here
     * - the exact call that pass would have made - is a cheap, harmless safety net either way.
     */
    private static void recomputeConnectableShapes(WorldGenLevel level, BoundingBox box) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = box.minX(); x <= box.maxX(); x++) {
            for (int y = box.minY(); y <= box.maxY(); y++) {
                for (int z = box.minZ(); z <= box.maxZ(); z++) {
                    pos.set(x, y, z);
                    BlockState state = level.getBlockState(pos);
                    BlockState updated = Block.updateFromNeighbourShapes(state, level, pos);
                    if (state != updated) {
                        level.setBlock(pos, updated, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                    }
                }
            }
        }
    }

}
