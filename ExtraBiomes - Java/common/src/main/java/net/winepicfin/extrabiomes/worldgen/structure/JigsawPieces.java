package net.winepicfin.extrabiomes.worldgen.structure;

import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.PieceGeneratorSupplier;
import net.minecraft.world.level.levelgen.structure.pools.EmptyPoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureManager;

import java.util.Optional;
import java.util.Random;

public final class JigsawPieces {
    private JigsawPieces() {
    }

    // 1.18.2's own jigsaw start only projects onto WORLD_SURFACE_WG, so the start piece is placed here instead.
    public static Optional<PoolElementStructurePiece> createStartPiece(PieceGeneratorSupplier.Context<?> context, StructureTemplatePool pool,
                                                                       Random random, Rotation rotation, int startHeight,
                                                                       Optional<Heightmap.Types> heightmap) {
        StructurePoolElement element = pool.getRandomTemplate(random);
        if (element == EmptyPoolElement.INSTANCE) return Optional.empty();

        BlockPos origin = new BlockPos(context.chunkPos().getMinBlockX(), startHeight, context.chunkPos().getMinBlockZ());
        StructureManager templates = context.structureManager();
        PoolElementStructurePiece piece = new PoolElementStructurePiece(templates, element, origin, element.getGroundLevelDelta(),
                rotation, element.getBoundingBox(templates, origin, rotation));

        BoundingBox box = piece.getBoundingBox();
        int centerX = (box.maxX() + box.minX()) / 2;
        int centerZ = (box.maxZ() + box.minZ()) / 2;
        int y = startHeight + heightmap.map(type -> context.chunkGenerator()
                .getFirstFreeHeight(centerX, centerZ, type, context.heightAccessor())).orElse(0);
        if (!context.validBiome().test(context.chunkGenerator().getNoiseBiome(
                QuartPos.fromBlock(centerX), QuartPos.fromBlock(y), QuartPos.fromBlock(centerZ)))) {
            return Optional.empty();
        }
        piece.move(0, y - (box.minY() + piece.getGroundLevelDelta()), 0);
        return Optional.of(piece);
    }
}
