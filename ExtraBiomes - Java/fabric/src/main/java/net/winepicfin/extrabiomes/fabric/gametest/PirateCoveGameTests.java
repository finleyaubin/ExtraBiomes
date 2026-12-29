package net.winepicfin.extrabiomes.fabric.gametest;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.structures.ShipwreckPieces;
import net.winepicfin.extrabiomes.ExtraBiomes;

import java.util.HashSet;
import java.util.Set;

public class PirateCoveGameTests {
    // A row of its own, clear of the pirate village test.
    private static final int FIRST_CHUNK_Z = 260;
    private static final int OVERWORLD_SEA_LEVEL = 63;
    private static final int BESIDE_SHIP = 7;

    @GameTest(structure = ExtraBiomes.MOD_ID + ":empty", maxTicks = 200)
    public void pirateCovePlacesWithShipwreckAndSeawater(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        StructureStart cove = PirateVillageGameTests.generateInOverworld(level, "pirate_cove", FIRST_CHUNK_Z);
        helper.assertTrue(cove != null, Component.literal("No shore fits a pirate cove"));
        PirateVillageGameTests.build(level, cove);

        helper.runAfterDelay(20, () -> {
            StructurePiece ship = cove.getPieces().stream().filter(ShipwreckPieces.ShipwreckPiece.class::isInstance).findFirst()
                    .orElseThrow(() -> helper.assertionException(Component.literal("No shipwreck in the cove")));
            assertAfloat(helper, ship.getBoundingBox());
            assertLootTables(helper, cove.getBoundingBox());
            helper.succeed();
        });
    }

    private static void assertAfloat(GameTestHelper helper, BoundingBox ship) {
        Direction side = ship.getXSpan() < ship.getZSpan() ? Direction.EAST : Direction.SOUTH;
        BlockPos middle = ship.getCenter().atY(OVERWORLD_SEA_LEVEL - 1);
        for (BlockPos beside : new BlockPos[]{middle.relative(side, BESIDE_SHIP), middle.relative(side, -BESIDE_SHIP)}) {
            helper.assertTrue(helper.getLevel().getBlockState(beside).is(Blocks.WATER), Component.literal("No seawater beside the ship at " + beside));
            helper.assertTrue(helper.getLevel().getBlockState(beside.above()).isAir(), Component.literal("The cave is flooded at " + beside.above()));
        }
    }

    private static void assertLootTables(GameTestHelper helper, BoundingBox box) {
        ServerLevel level = helper.getLevel();
        Set<String> found = new HashSet<>();
        BlockPos.betweenClosedStream(box).forEach(pos -> {
            if (level.getBlockEntity(pos) instanceof RandomizableContainerBlockEntity container && container.getLootTable() != null) {
                found.add(container.getLootTable().identifier().getPath());
            }
        });
        helper.assertTrue(found.containsAll(Set.of("chests/shipwreck_map", "chests/shipwreck_treasure", "chests/shipwreck_supply",
                "chests/pirate_village", "chests/pirate_village_captain")), Component.literal("Missing loot, only found " + found));
    }
}
