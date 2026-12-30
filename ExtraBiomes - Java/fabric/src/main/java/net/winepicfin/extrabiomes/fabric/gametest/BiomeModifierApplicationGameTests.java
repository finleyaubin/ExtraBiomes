package net.winepicfin.extrabiomes.fabric.gametest;

import net.minecraft.core.Registry;
import com.mojang.logging.LogUtils;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.winepicfin.extrabiomes.gametest.shared.GameTestAssertions;
import net.winepicfin.extrabiomes.ExtraBiomes;
import net.winepicfin.extrabiomes.entity.ModEntities;
import net.winepicfin.extrabiomes.worldgen.MobSpawnCapTuning;
import net.winepicfin.extrabiomes.worldgen.biomes.ModBiomes;
import net.winepicfin.extrabiomes.worldgen.features.mushroom.MushroomFeatures;
import net.winepicfin.extrabiomes.worldgen.features.undergroundjungle.UndergroundJungleFeatures;
import org.slf4j.Logger;

// Fabric equivalent of forge/gametest/BiomeModifierApplicationGameTests.java - see that class for
// the rationale (confirming FabricBiomeModifiers.register()'s BiomeModifications calls actually
// land on the live biome, not just that the code that would apply them compiles and runs).
//
// Unlike this package's BiomeGenerationGameTests (which needs to build a real NoiseBasedChunkGenerator
// + initialize TerraBlender because it cares about *where in the world* a biome generates), this
// only cares about a biome's own registered content, which Fabric API's BiomeModifications already
// bakes into the registry itself during the datapack reload that happens before any level exists -
// so the plain GameTestServer level's own registry access (helper.getLevel().registryAccess()) is
// sufficient here, same as Forge's version, with no TerraBlender/chunk-generator setup needed.
public class BiomeModifierApplicationGameTests {
    private static final Logger LOGGER = LogUtils.getLogger();

    @GameTest(template = ExtraBiomes.MOD_ID + ":empty")
    public static void jungleGetsUndergroundJungleFeaturesAndSpawns(GameTestHelper helper) {
        LOGGER.info("[BiomeModifierApplicationGameTests] jungleGetsUndergroundJungleFeaturesAndSpawns: starting");
        Biome jungle = biome(helper, Biomes.JUNGLE);

        assertHasFeature(helper, jungle, GenerationStep.Decoration.VEGETAL_DECORATION, UndergroundJungleFeatures.GRASS_FLOOR_PLACED_KEY);
        assertHasFeature(helper, jungle, GenerationStep.Decoration.VEGETAL_DECORATION, UndergroundJungleFeatures.GRASS_FLOOR_UPPER_PLACED_KEY);
        assertHasFeature(helper, jungle, GenerationStep.Decoration.UNDERGROUND_DECORATION, UndergroundJungleFeatures.CAVE_VINE_PLACED_KEY);

        assertHasSpawn(helper, jungle, MobCategory.MONSTER, ModEntities.GIANT_TORTOISE.get());
        assertHasSpawn(helper, jungle, MobCategory.WATER_AMBIENT, ModEntities.PIRANHA.get());
        assertHasSpawn(helper, jungle, MobCategory.CREATURE, ModEntities.TREEFROG.get());

        // The piranha spawn above is capped by its category, not its weight - assert the
        // MobCategoryAccessor mixin applied and FabricSpawnCaps' write landed.
        int waterAmbientCap = MobCategory.WATER_AMBIENT.getMaxInstancesPerChunk();
        GameTestAssertions.assertTrue(helper, waterAmbientCap == MobSpawnCapTuning.WATER_AMBIENT_MAX_INSTANCES_PER_CHUNK,
                "Expected WATER_AMBIENT spawn cap " + MobSpawnCapTuning.WATER_AMBIENT_MAX_INSTANCES_PER_CHUNK
                        + " but it was " + waterAmbientCap);

        LOGGER.info("[BiomeModifierApplicationGameTests] jungleGetsUndergroundJungleFeaturesAndSpawns: passed");
        helper.succeed();
    }

    @GameTest(template = ExtraBiomes.MOD_ID + ":empty")
    public static void mushroomFieldsGetsHugeMushroomsAndSpawns(GameTestHelper helper) {
        LOGGER.info("[BiomeModifierApplicationGameTests] mushroomFieldsGetsHugeMushroomsAndSpawns: starting");
        Biome mushroomFields = biome(helper, Biomes.MUSHROOM_FIELDS);

        assertHasFeature(helper, mushroomFields, GenerationStep.Decoration.VEGETAL_DECORATION, MushroomFeatures.MUSHROOM_ISLAND_HUGE_MUSHROOM_PLACED_KEY);
        assertHasFeature(helper, mushroomFields, GenerationStep.Decoration.LOCAL_MODIFICATIONS, MushroomFeatures.MUSHROOM_SURFACE_MYCELIUM_FLOOR_PLACED_KEY);
        assertHasFeature(helper, biome(helper, ModBiomes.FUNGLE_JUNGLE), GenerationStep.Decoration.LOCAL_MODIFICATIONS, MushroomFeatures.FUNGLE_JUNGLE_MYCELIUM_PATCH_PLACED_KEY);
        assertHasSpawn(helper, biome(helper, ModBiomes.FUNGLE_JUNGLE), MobCategory.CREATURE, ModEntities.HOPPLESHROOM.get());
        assertOnlyTortoiseIsHostile(helper, biome(helper, ModBiomes.FUNGLE_JUNGLE));
        assertHasSpawn(helper, mushroomFields, MobCategory.CREATURE, ModEntities.HOPPLESHROOM.get());

        LOGGER.info("[BiomeModifierApplicationGameTests] mushroomFieldsGetsHugeMushroomsAndSpawns: passed");
        helper.succeed();
    }

    @GameTest(template = ExtraBiomes.MOD_ID + ":empty")
    public static void darkForestGetsHugeMushrooms(GameTestHelper helper) {
        LOGGER.info("[BiomeModifierApplicationGameTests] darkForestGetsHugeMushrooms: starting");
        Biome darkForest = biome(helper, Biomes.DARK_FOREST);

        assertHasFeature(helper, darkForest, GenerationStep.Decoration.VEGETAL_DECORATION, MushroomFeatures.SWAMP_HUGE_MUSHROOM_PLACED_KEY);

        LOGGER.info("[BiomeModifierApplicationGameTests] darkForestGetsHugeMushrooms: passed");
        helper.succeed();
    }

    @GameTest(template = ExtraBiomes.MOD_ID + ":empty")
    public static void jellyfishFieldsGetsJellyfishSpawn(GameTestHelper helper) {
        LOGGER.info("[BiomeModifierApplicationGameTests] jellyfishFieldsGetsJellyfishSpawn: starting");
        Biome jellyfishFields = biome(helper, ModBiomes.JELLYFISH_FIELDS);

        assertHasSpawn(helper, jellyfishFields, MobCategory.WATER_AMBIENT, ModEntities.JELLYFISH.get());

        LOGGER.info("[BiomeModifierApplicationGameTests] jellyfishFieldsGetsJellyfishSpawn: passed");
        helper.succeed();
    }

    @GameTest(template = ExtraBiomes.MOD_ID + ":empty")
    public static void plainsGetsHarpySpawn(GameTestHelper helper) {
        LOGGER.info("[BiomeModifierApplicationGameTests] plainsGetsHarpySpawn: starting");
        Biome plains = biome(helper, Biomes.PLAINS);

        assertHasSpawn(helper, plains, MobCategory.MONSTER, ModEntities.HARPY.get());

        LOGGER.info("[BiomeModifierApplicationGameTests] plainsGetsHarpySpawn: passed");
        helper.succeed();
    }

    private static Biome biome(GameTestHelper helper, ResourceKey<Biome> key) {
        ServerLevel level = helper.getLevel();
        return level.registryAccess().registryOrThrow(Registry.BIOME_REGISTRY).getHolderOrThrow(key).value();
    }

    private static void assertHasFeature(GameTestHelper helper, Biome biome, GenerationStep.Decoration step, ResourceKey<PlacedFeature> expected) {
        var stepLists = biome.getGenerationSettings().features();
        boolean present = false;
        if (step.ordinal() < stepLists.size()) {
            for (Holder<PlacedFeature> holder : stepLists.get(step.ordinal())) {
                if (holder.unwrapKey().map(k -> k.equals(expected)).orElse(false)) {
                    present = true;
                    break;
                }
            }
        }
        GameTestAssertions.assertTrue(helper, present, "Expected " + expected.location() + " in " + step + " but it was missing");
    }

    private static void assertHasSpawn(GameTestHelper helper, Biome biome, MobCategory category, EntityType<?> expected) {
        boolean present = biome.getMobSettings().getMobs(category).unwrap().stream()
                .anyMatch(spawnerData -> spawnerData.type == expected);
        GameTestAssertions.assertTrue(helper, present, "Expected " + category + " spawn of " + expected + " but it was missing");
    }

    private static void assertOnlyTortoiseIsHostile(GameTestHelper helper, Biome biome) {
        var monsters = biome.getMobSettings().getMobs(MobCategory.MONSTER).unwrap().stream().map(spawnerData -> spawnerData.type).toList();
        GameTestAssertions.assertTrue(helper, monsters.equals(java.util.List.of(ModEntities.GIANT_TORTOISE.get())), "Unexpected monsters " + monsters);
        boolean piranhas = biome.getMobSettings().getMobs(MobCategory.WATER_AMBIENT).unwrap().stream()
                .anyMatch(spawnerData -> spawnerData.type == ModEntities.PIRANHA.get());
        GameTestAssertions.assertTrue(helper, !piranhas, "Unexpected piranha spawn");
    }
}
