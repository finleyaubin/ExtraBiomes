package net.winepicfin.extrabiomes.fabric.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.winepicfin.extrabiomes.ExtraBiomes;
import net.winepicfin.extrabiomes.gametest.shared.GameTestAssertions;
import net.winepicfin.extrabiomes.worldgen.structure.piratecove.PirateCoveShipPiece;

import java.util.HashSet;
import java.util.Set;

public class PirateCoveGameTests {
    // A row of its own, clear of the pirate village test.
    private static final int FIRST_CHUNK_Z = 260;
    private static final int OVERWORLD_SEA_LEVEL = 63;
    private static final int BESIDE_SHIP = 7;

    @GameTest(template = ExtraBiomes.MOD_ID + ":empty", timeoutTicks = 200)
    public static void pirateCovePlacesWithShipwreckAndSeawater(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        StructureStart cove = PirateVillageGameTests.generateInOverworld(level, "pirate_cove", FIRST_CHUNK_Z);
        GameTestAssertions.assertTrue(helper, cove != null, "No shore fits a pirate cove");
        PirateVillageGameTests.build(level, cove);

        helper.runAfterDelay(20, () -> {
            StructurePiece ship = cove.getPieces().stream().filter(PirateCoveShipPiece.class::isInstance).findFirst()
                    .orElseThrow(() -> new GameTestAssertException("No shipwreck in the cove"));
            assertAfloat(helper, ship.getBoundingBox());
            assertLootTables(helper, cove.getBoundingBox());
            helper.succeed();
        });
    }

    private static void assertAfloat(GameTestHelper helper, BoundingBox ship) {
        Direction side = ship.getXSpan() < ship.getZSpan() ? Direction.EAST : Direction.SOUTH;
        BlockPos middle = ship.getCenter().atY(OVERWORLD_SEA_LEVEL - 1);
        for (BlockPos beside : new BlockPos[]{middle.relative(side, BESIDE_SHIP), middle.relative(side, -BESIDE_SHIP)}) {
            GameTestAssertions.assertTrue(helper, helper.getLevel().getBlockState(beside).is(Blocks.WATER), "No seawater beside the ship at " + beside);
            GameTestAssertions.assertTrue(helper, helper.getLevel().getBlockState(beside.above()).isAir(), "The cave is flooded at " + beside.above());
        }
    }

    private static void assertLootTables(GameTestHelper helper, BoundingBox box) {
        ServerLevel level = helper.getLevel();
        Set<String> found = new HashSet<>();
        BlockPos.betweenClosedStream(box).forEach(pos -> {
            if (level.getBlockEntity(pos) instanceof RandomizableContainerBlockEntity container) {
                String table = container.saveWithoutMetadata().getString(RandomizableContainerBlockEntity.LOOT_TABLE_TAG);
                if (!table.isEmpty()) found.add(new ResourceLocation(table).getPath());
            }
        });
        GameTestAssertions.assertTrue(helper, found.containsAll(Set.of("chests/shipwreck_map", "chests/shipwreck_treasure", "chests/shipwreck_supply",
                "chests/pirate_village", "chests/pirate_village_captain")), "Missing loot, only found " + found);
    }
}
