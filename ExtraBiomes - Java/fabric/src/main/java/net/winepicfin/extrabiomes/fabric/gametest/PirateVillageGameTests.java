package net.winepicfin.extrabiomes.fabric.gametest;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.AABB;
import net.winepicfin.extrabiomes.ExtraBiomes;

import java.util.HashSet;
import java.util.Set;

public class PirateVillageGameTests {
    // Far enough out that the pieces can't land on another test's area.
    private static final int FIRST_CHUNK = 200;
    private static final int CHUNKS_TO_TRY = 400;

    @GameTest(structure = ExtraBiomes.MOD_ID + ":empty", maxTicks = 200)
    public void pirateVillagePlacesWithPillagersAndLoot(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        StructureStart village = generateInOverworld(level, "pirate_village", FIRST_CHUNK);
        helper.assertTrue(village != null, Component.literal("No pirate village fits any of " + CHUNKS_TO_TRY + " chunks"));

        Set<String> templates = new HashSet<>();
        village.getPieces().forEach(piece -> templates.add(((SinglePoolElement) ((PoolElementStructurePiece) piece).getElement())
                .getTemplateLocation().getPath().replace("pirate_village/", "")));
        for (String landmark : new String[]{"plaza", "captain_house", "tavern", "ship"}) {
            helper.assertTrue(templates.contains(landmark), Component.literal("No " + landmark + " in " + templates));
        }

        BoundingBox box = village.getBoundingBox();
        build(level, village);

        helper.runAfterDelay(20, () -> {
            var pillagers = level.getEntitiesOfClass(Pillager.class, AABB.of(box).inflate(2));
            helper.assertTrue(pillagers.size() >= 5, Component.literal("Only " + pillagers.size() + " pillagers"));
            helper.assertTrue(pillagers.stream().allMatch(Pillager::isPersistenceRequired), Component.literal("A pillager can despawn"));
            helper.assertTrue(pillagers.stream().filter(Pillager::isCaptain).count() == 1, Component.literal("Expected one captain"));
            assertLootTables(helper, box);
            helper.succeed();
        });
    }

    static void build(ServerLevel level, StructureStart structure) {
        BoundingBox box = structure.getBoundingBox();
        ChunkPos.rangeClosed(new ChunkPos(box.minX() >> 4, box.minZ() >> 4), new ChunkPos(box.maxX() >> 4, box.maxZ() >> 4)).forEach(chunk -> {
            level.setChunkForced(chunk.x(), chunk.z(), true);
            level.getChunk(chunk.x(), chunk.z());
            structure.placeInChunk(level, level.structureManager(), level.getChunkSource().getGenerator(), level.getRandom(),
                    new BoundingBox(chunk.getMinBlockX(), level.getMinY(), chunk.getMinBlockZ(), chunk.getMaxBlockX(), level.getMaxY() + 1, chunk.getMaxBlockZ()),
                    chunk);
        });
    }

    /** The test level is superflat, so structures are laid out against real overworld terrain and then built here. */
    static StructureStart generateInOverworld(ServerLevel level, String name, int firstChunkZ) {
        RegistryAccess registries = level.registryAccess();
        NoiseBasedChunkGenerator generator = (NoiseBasedChunkGenerator) WorldPresets.getNormalOverworld(registries).generator();
        RandomState randomState = RandomState.create(registries.lookupOrThrow(Registries.NOISE), level.getSeed(), generator.generatorSettings().value());
        Holder<Structure> structure = registries.lookupOrThrow(Registries.STRUCTURE)
                .getOrThrow(ResourceKey.create(Registries.STRUCTURE, Identifier.fromNamespaceAndPath(ExtraBiomes.MOD_ID, name)));
        StructureStart start = null;
        for (int i = 0; i < CHUNKS_TO_TRY && start == null; i++) {
            StructureStart generated = structure.value().generate(structure, level.dimension(), registries, generator, generator.getBiomeSource(),
                    randomState.createClimateSampler(SamplerContext.EMPTY_UNCACHED), randomState, level.getStructureTemplateManager(),
                    level.getSeed(), new ChunkPos(FIRST_CHUNK + i * 7, firstChunkZ), 0, level, biome -> true);
            start = generated.isValid() ? generated : null;
        }
        return start;
    }

    private static void assertLootTables(GameTestHelper helper, BoundingBox box) {
        ServerLevel level = helper.getLevel();
        Set<String> found = new HashSet<>();
        BlockPos.betweenClosedStream(box).forEach(pos -> {
            if (level.getBlockEntity(pos) instanceof RandomizableContainerBlockEntity container && container.getLootTable() != null) {
                ResourceKey<LootTable> table = container.getLootTable();
                helper.assertTrue(level.getServer().reloadableRegistries().getLootTable(table) != LootTable.EMPTY,
                        Component.literal("Missing loot table " + table.identifier()));
                found.add(table.identifier().getPath());
            }
        });
        helper.assertTrue(found.equals(Set.of("chests/pirate_village", "chests/pirate_village_captain", "chests/pirate_village_barrel")),
                Component.literal("Unexpected loot tables: " + found));
    }
}
