package net.winepicfin.extrabiomes.worldgen.structure.piratecove;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.structures.ShipwreckPieces;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.winepicfin.extrabiomes.worldgen.structure.windmill.ModStructureTypes;

import java.util.Optional;

/** A sea cave on the shore, its mouth turned to open water, with one of vanilla's own shipwrecks afloat inside. */
public class PirateCoveStructure extends Structure {
    public static final MapCodec<PirateCoveStructure> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            settingsCodec(instance),
            StructureTemplatePool.CODEC.fieldOf("cave_pool").forGetter(structure -> structure.cavePool)
    ).apply(instance, PirateCoveStructure::new));

    // Fixed by tools/build_pirate_cove.py: the middle of the pool, one block above the water.
    private static final BlockPos CAVE_ANCHOR = new BlockPos(34, 15, 34);
    private static final Direction CAVE_MOUTH = Direction.SOUTH;
    private static final int HEADLAND_REACH = 28;
    private static final int KEEL_BELOW_SURFACE = 4;
    private static final int SHIP_TOWARDS_MOUTH = 2;

    private static final int[] APPROACH_FROM_SEA = {36, 44, 52};
    private static final int[] SHORE_BEHIND = {30, 38};
    private static final int SHALLOWEST_APPROACH = 4;
    private static final int[] SITES_AROUND_CHUNK = {0, -16, 16};

    private static final Identifier[] SHIPS = {
            Identifier.withDefaultNamespace("shipwreck/with_mast"),
            Identifier.withDefaultNamespace("shipwreck/with_mast_degraded")
    };
    // The point vanilla turns a shipwreck around.
    private static final BlockPos SHIP_PIVOT = new BlockPos(4, 0, 15);

    private final Holder<StructureTemplatePool> cavePool;

    public PirateCoveStructure(StructureSettings settings, Holder<StructureTemplatePool> cavePool) {
        super(settings);
        this.cavePool = cavePool;
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int seaLevel = context.chunkGenerator().getSeaLevel();
        for (int offsetX : SITES_AROUND_CHUNK) {
            for (int offsetZ : SITES_AROUND_CHUNK) {
                BlockPos centre = new BlockPos(context.chunkPos().getMiddleBlockX() + offsetX, seaLevel, context.chunkPos().getMiddleBlockZ() + offsetZ);
                if (!isAllowedBiome(context, centre)) {
                    continue;
                }
                for (Rotation rotation : Rotation.getShuffled(context.random())) {
                    if (opensOntoSeaFromShore(context, centre, rotation.rotate(CAVE_MOUTH))) {
                        return Optional.of(new GenerationStub(centre, pieces -> addPieces(context, pieces, centre, rotation)));
                    }
                }
            }
        }
        return Optional.empty();
    }

    private static boolean isAllowedBiome(GenerationContext context, BlockPos pos) {
        return context.validBiome().test(context.biomeSource().getNoiseBiome(
                QuartPos.fromBlock(pos.getX()), QuartPos.fromBlock(pos.getY()), QuartPos.fromBlock(pos.getZ()), context.randomState().sampler()));
    }

    private static boolean opensOntoSeaFromShore(GenerationContext context, BlockPos centre, Direction mouth) {
        int seaLevel = centre.getY();
        for (int distance : APPROACH_FROM_SEA) {
            if (groundHeight(context, centre.relative(mouth, distance)) > seaLevel - SHALLOWEST_APPROACH) {
                return false;
            }
        }
        for (int distance : SHORE_BEHIND) {
            if (groundHeight(context, centre.relative(mouth.getOpposite(), distance)) < seaLevel) {
                return false;
            }
        }
        return standsOnSeabed(context, centre);
    }

    private static boolean standsOnSeabed(GenerationContext context, BlockPos centre) {
        int caveBottom = centre.getY() - CAVE_ANCHOR.getY();
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos edge = centre.relative(side, HEADLAND_REACH);
            BlockPos corner = centre.relative(side, HEADLAND_REACH * 2 / 3).relative(side.getClockWise(), HEADLAND_REACH * 2 / 3);
            if (groundHeight(context, edge) < caveBottom || groundHeight(context, corner) < caveBottom) {
                return false;
            }
        }
        return true;
    }

    private static int groundHeight(GenerationContext context, BlockPos pos) {
        return context.chunkGenerator().getFirstFreeHeight(pos.getX(), pos.getZ(), Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState());
    }

    private void addPieces(GenerationContext context, StructurePiecesBuilder pieces, BlockPos centre, Rotation rotation) {
        StructureTemplateManager templates = context.structureTemplateManager();
        pieces.addPiece(cave(templates, cavePool.value().getRandomTemplate(context.random()), centre, rotation));
        // After the cave, whose water and air would otherwise replace the ship.
        pieces.addPiece(ship(templates, Util.getRandom(SHIPS, context.random()), centre, rotation));
    }

    private static StructurePiece cave(StructureTemplateManager templates, StructurePoolElement cave, BlockPos centre, Rotation rotation) {
        BlockPos corner = centre.subtract(StructureTemplate.transform(CAVE_ANCHOR, Mirror.NONE, rotation, BlockPos.ZERO));
        return new PoolElementStructurePiece(templates, cave, corner, cave.getGroundLevelDelta(), rotation,
                cave.getBoundingBox(templates, corner, rotation), LiquidSettings.APPLY_WATERLOGGING);
    }

    private static StructurePiece ship(StructureTemplateManager templates, Identifier ship, BlockPos centre, Rotation rotation) {
        BlockPos corner = centre.relative(rotation.rotate(CAVE_MOUTH), SHIP_TOWARDS_MOUTH).subtract(SHIP_PIVOT).below(KEEL_BELOW_SURFACE);
        ShipwreckPieces.ShipwreckPiece piece = new ShipwreckPieces.ShipwreckPiece(templates, ship, corner, rotation, false);
        // Otherwise vanilla would move the ship to the height the ground had before the cave was there.
        piece.adjustPositionHeight(corner.getY());
        return piece;
    }

    @Override
    public StructureType<?> type() {
        return ModStructureTypes.PIRATE_COVE.get();
    }
}
