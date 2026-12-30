package net.winepicfin.extrabiomes.worldgen.structure.piratevillage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasLookup;
import net.winepicfin.extrabiomes.worldgen.structure.windmill.ModStructureTypes;

import java.util.Optional;

/**
 * A jigsaw village that only starts on a flat stretch of shore and only keeps jetties that reach water.
 * Minecraft gained these limits as pool element settings (corner_constraint) in 26.4.
 */
public class PirateVillageStructure extends Structure {
    public static final MapCodec<PirateVillageStructure> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            settingsCodec(instance),
            StructureTemplatePool.CODEC.fieldOf("start_pool").forGetter(structure -> structure.startPool),
            Codec.intRange(0, 7).fieldOf("size").forGetter(structure -> structure.size),
            Codec.intRange(1, 128).fieldOf("max_distance_from_center").forGetter(structure -> structure.maxDistanceFromCenter)
    ).apply(instance, PirateVillageStructure::new));

    private static final int LOWEST_PLAZA_FLOOR = 63;
    private static final int HIGHEST_PLAZA_FLOOR = 72;
    private static final int LOWEST_SHORE = 60;
    private static final int HIGHEST_SHORE = 74;
    private static final int SHORE_CHECK_PADDING = 4;
    private static final int HIGHEST_GROUND_UNDER_WATER = 62;
    private static final String JETTY_TEMPLATE = "extrabiomes:pirate_village/jetty";

    private final Holder<StructureTemplatePool> startPool;
    private final int size;
    private final int maxDistanceFromCenter;

    public PirateVillageStructure(StructureSettings settings, Holder<StructureTemplatePool> startPool, int size, int maxDistanceFromCenter) {
        super(settings);
        this.startPool = startPool;
        this.size = size;
        this.maxDistanceFromCenter = maxDistanceFromCenter;
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        BlockPos start = new BlockPos(context.chunkPos().getMinBlockX(), 0, context.chunkPos().getMinBlockZ());
        return JigsawPlacement.addPieces(context, startPool, Optional.empty(), size, start, false,
                        Optional.of(Heightmap.Types.WORLD_SURFACE_WG), new JigsawStructure.MaxDistance(maxDistanceFromCenter),
                        PoolAliasLookup.EMPTY, JigsawStructure.DEFAULT_DIMENSION_PADDING, JigsawStructure.DEFAULT_LIQUID_SETTINGS)
                // Vanilla tests the biome only after onShore, which is the costlier check.
                .filter(village -> isAllowedBiome(context, village.position()))
                .flatMap(village -> onShore(context, village));
    }

    private static boolean isAllowedBiome(GenerationContext context, BlockPos pos) {
        return context.validBiome().test(context.biomeSource().getNoiseBiome(
                QuartPos.fromBlock(pos.getX()), QuartPos.fromBlock(pos.getY()), QuartPos.fromBlock(pos.getZ()), context.randomState().sampler()));
    }

    private static Optional<GenerationStub> onShore(GenerationContext context, GenerationStub village) {
        StructurePiecesBuilder assembled = village.getPiecesBuilder();
        var pieces = assembled.build().pieces();
        if (!plazaStandsOnShore(context, pieces.get(0).getBoundingBox())) {
            return Optional.empty();
        }
        return Optional.of(new GenerationStub(village.position(), builder -> pieces.stream()
                .filter(piece -> !isDryJetty(context, piece))
                .forEach(builder::addPiece)));
    }

    private static boolean plazaStandsOnShore(GenerationContext context, BoundingBox plaza) {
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

    private static boolean isDryJetty(GenerationContext context, StructurePiece piece) {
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
    private static int groundLevel(GenerationContext context, int x, int z) {
        return context.chunkGenerator().getFirstFreeHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState()) - 1;
    }

    @Override
    public StructureType<?> type() {
        return ModStructureTypes.PIRATE_VILLAGE.get();
    }
}
