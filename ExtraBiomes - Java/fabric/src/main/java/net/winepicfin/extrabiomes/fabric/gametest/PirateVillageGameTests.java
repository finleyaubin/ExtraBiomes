package net.winepicfin.extrabiomes.fabric.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.Registry;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.AABB;
import net.winepicfin.extrabiomes.ExtraBiomes;
import net.winepicfin.extrabiomes.gametest.shared.GameTestAssertions;

import java.util.HashSet;
import java.util.Set;

public class PirateVillageGameTests {
    // Far enough out that the pieces can't land on another test's area.
    private static final int FIRST_CHUNK = 200;
    private static final int CHUNKS_TO_TRY = 400;

    @GameTest(template = ExtraBiomes.MOD_ID + ":empty", timeoutTicks = 200)
    public static void pirateVillagePlacesWithPillagersAndLoot(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        StructureStart village = generateInOverworld(level, "pirate_village", FIRST_CHUNK);
        GameTestAssertions.assertTrue(helper, village != null, "No pirate village fits any of " + CHUNKS_TO_TRY + " chunks");

        Set<String> templates = new HashSet<>();
        // A pool element only exposes its template through its description.
        village.getPieces().forEach(piece -> templates.add(((PoolElementStructurePiece) piece).getElement().toString()
                .replaceAll(".*pirate_village/(\\w+).*", "$1")));
        for (String landmark : new String[]{"plaza", "captain_house", "tavern", "ship"}) {
            GameTestAssertions.assertTrue(helper, templates.contains(landmark), "No " + landmark + " in " + templates);
        }

        BoundingBox box = village.getBoundingBox();
        build(level, village);

        helper.runAfterDelay(20, () -> {
            var pillagers = level.getEntitiesOfClass(Pillager.class, AABB.of(box).inflate(2));
            GameTestAssertions.assertTrue(helper, pillagers.size() >= 5, "Only " + pillagers.size() + " pillagers");
            GameTestAssertions.assertTrue(helper, pillagers.stream().allMatch(Pillager::isPersistenceRequired), "A pillager can despawn");
            GameTestAssertions.assertTrue(helper, pillagers.stream().filter(PirateVillageGameTests::isCaptain).count() == 1, "Expected one captain");
            assertLootTables(helper, box);
            helper.succeed();
        });
    }

    private static boolean isCaptain(Pillager pillager) {
        return pillager.isPatrolLeader() && pillager.getItemBySlot(EquipmentSlot.HEAD).is(Items.WHITE_BANNER);
    }

    static void build(ServerLevel level, StructureStart structure) {
        BoundingBox box = structure.getBoundingBox();
        ChunkPos.rangeClosed(new ChunkPos(box.minX() >> 4, box.minZ() >> 4), new ChunkPos(box.maxX() >> 4, box.maxZ() >> 4)).forEach(chunk -> {
            level.setChunkForced(chunk.x, chunk.z, true);
            level.getChunk(chunk.x, chunk.z);
            structure.placeInChunk(level, level.structureManager(), level.getChunkSource().getGenerator(), level.getRandom(),
                    new BoundingBox(chunk.getMinBlockX(), level.getMinBuildHeight(), chunk.getMinBlockZ(), chunk.getMaxBlockX(), level.getMaxBuildHeight(), chunk.getMaxBlockZ()),
                    chunk);
        });
    }

    /** The test level is superflat, so structures are laid out against real overworld terrain and then built here. */
    static StructureStart generateInOverworld(ServerLevel level, String name, int firstChunkZ) {
        RegistryAccess registries = level.registryAccess();
        NoiseBasedChunkGenerator generator = (NoiseBasedChunkGenerator) WorldPresets.getNormalOverworld(registries).generator();
        RandomState randomState = RandomState.create(generator.generatorSettings().value(), registries.registryOrThrow(Registry.NOISE_REGISTRY), level.getSeed());
        Holder<Structure> structure = registries.registryOrThrow(Registry.STRUCTURE_REGISTRY)
                .getHolderOrThrow(ResourceKey.create(Registry.STRUCTURE_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, name)));
        for (int i = 0; i < CHUNKS_TO_TRY; i++) {
            StructureStart start = structure.value().generate(registries, generator, generator.getBiomeSource(), randomState,
                    level.getStructureManager(), level.getSeed(), new ChunkPos(FIRST_CHUNK + i * 7, firstChunkZ), 0, level, biome -> true);
            if (start.isValid()) return start;
        }
        return null;
    }

    private static void assertLootTables(GameTestHelper helper, BoundingBox box) {
        ServerLevel level = helper.getLevel();
        Set<String> found = new HashSet<>();
        BlockPos.betweenClosedStream(box).forEach(pos -> {
            if (level.getBlockEntity(pos) instanceof RandomizableContainerBlockEntity container) {
                String id = container.saveWithoutMetadata().getString(RandomizableContainerBlockEntity.LOOT_TABLE_TAG);
                if (id.isEmpty()) return;
                ResourceLocation table = new ResourceLocation(id);
                GameTestAssertions.assertTrue(helper, level.getServer().getLootTables().get(table) != LootTable.EMPTY, "Missing loot table " + table);
                found.add(table.getPath());
            }
        });
        GameTestAssertions.assertTrue(helper, found.equals(Set.of("chests/pirate_village", "chests/pirate_village_captain", "chests/pirate_village_barrel")),
                "Unexpected loot tables: " + found);
    }
}
