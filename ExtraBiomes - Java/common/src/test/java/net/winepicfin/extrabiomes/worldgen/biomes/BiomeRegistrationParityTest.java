package net.winepicfin.extrabiomes.worldgen.biomes;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.winepicfin.extrabiomes.testutil.JavaDatapackJson;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

// Checks the hand-maintained biome JSON against the tuning tables; it does not generate a world.
class BiomeRegistrationParityTest {

    static Stream<Map.Entry<String, BiomeClimateTuning.Climate>> biomes() {
        return BiomeClimateTuning.BY_BEDROCK_KEY.entrySet().stream();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("biomes")
    void biomeWasGeneratedWithMatchingClimate(Map.Entry<String, BiomeClimateTuning.Climate> entry) {
        JsonObject generated = JavaDatapackJson.load(
                "src/main/resources/data/extrabiomes/worldgen/biome/" + entry.getKey() + ".json");
        assertEquals(entry.getValue().temperature(), generated.get("temperature").getAsFloat());
        assertEquals(entry.getValue().downfall(), generated.get("downfall").getAsFloat());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("biomes")
    void biomeColoursMatchTuning(Map.Entry<String, BiomeClimateTuning.Climate> entry) {
        JsonObject effects = JavaDatapackJson.load(
                "src/main/resources/data/extrabiomes/worldgen/biome/" + entry.getKey() + ".json")
                .getAsJsonObject("effects");
        BiomeAppearanceTuning.Appearance appearance = BiomeAppearanceTuning.BY_BEDROCK_KEY.get(entry.getKey());
        assertEquals(appearance.waterColor(), effects.get("water_color").getAsInt());
        assertEquals(appearance.foliageColor(), effects.get("foliage_color").getAsInt());
        assertEquals(appearance.grassColor(), effects.get("grass_color").getAsInt());
        assertEquals(appearance.skyColor(), effects.get("sky_color").getAsInt());
    }

    // Regression for the cross-mod "Feature order cycle found" crash: vanilla always lists a
    // biome's tree feature before minecraft:flower_default within the same decoration step, so an
    // ExtraBiomes biome that reverses that order creates an edge that contradicts every other mod
    // sharing flower_default, which can cycle with edges from unrelated biomes.
    @ParameterizedTest(name = "{0}")
    @MethodSource("biomes")
    void treesComeBeforeDefaultFlowerInEveryStep(Map.Entry<String, BiomeClimateTuning.Climate> entry) {
        JsonObject generated = JavaDatapackJson.load(
                "src/main/resources/data/extrabiomes/worldgen/biome/" + entry.getKey() + ".json");
        JsonArray steps = generated.getAsJsonArray("features");
        for (JsonElement stepElement : steps) {
            JsonArray step = stepElement.getAsJsonArray();
            int lastTreeIndex = -1;
            int firstFlowerIndex = -1;
            for (int i = 0; i < step.size(); i++) {
                String key = step.get(i).getAsString();
                if (key.contains("trees_") || key.contains("/trees")) {
                    lastTreeIndex = i;
                }
                if (key.equals("minecraft:flower_default") && firstFlowerIndex == -1) {
                    firstFlowerIndex = i;
                }
            }
            assertFalse(firstFlowerIndex != -1 && firstFlowerIndex < lastTreeIndex,
                    entry.getKey() + " lists minecraft:flower_default before a tree feature: " + step);
        }
    }

    // Regression for the LushMesa/LushMesaBryce "Feature order cycle found" crash: Terralith and Oh
    // The Biomes We've Gone each order minecraft:flower_default relative to minecraft:patch_grass_jungle
    // in opposite directions through their own biomes, so no ExtraBiomes biome can safely combine
    // both features in the same decoration step - not even by reordering them.
    @ParameterizedTest(name = "{0}")
    @MethodSource("biomes")
    void neverCombinesDefaultFlowerWithJungleGrass(Map.Entry<String, BiomeClimateTuning.Climate> entry) {
        assertNeverCombines(entry.getKey(), "minecraft:flower_default", "minecraft:patch_grass_jungle");
    }

    // Same regression as above for Moorlands, which redundantly called addDefaultFlowers() right
    // after addPlainVegetation() (which already adds flower_plains), forcing flower_default next to
    // minecraft:patch_grass_plain - a pair vanilla's own windswept_savanna and Oh The Biomes We've
    // Gone's biomes order in the opposite direction through their own chains.
    @ParameterizedTest(name = "{0}")
    @MethodSource("biomes")
    void neverCombinesDefaultFlowerWithPlainsGrass(Map.Entry<String, BiomeClimateTuning.Climate> entry) {
        assertNeverCombines(entry.getKey(), "minecraft:flower_default", "minecraft:patch_grass_plain");
    }

    // Regression for the Dynamic Trees / Wilder Wild "Feature order cycle found" crashes: these features are added to
    // vanilla biomes (Dark Forest, Mushroom Fields) by a biome modifier, so a copy baked into one of this mod's own
    // biomes sits before every feature a third-party mod appends while the modifier-delivered copy sits after them -
    // opposite orders for the same pair. See ModTags.Biomes.GETS_SWAMP_HUGE_MUSHROOMS.
    @ParameterizedTest(name = "{0}")
    @MethodSource("biomes")
    void neverBakesModifierDeliveredFeatures(Map.Entry<String, BiomeClimateTuning.Climate> entry) {
        JsonObject generated = JavaDatapackJson.load(
                "src/main/resources/data/extrabiomes/worldgen/biome/" + entry.getKey() + ".json");
        for (JsonElement stepElement : generated.getAsJsonArray("features")) {
            for (JsonElement featureElement : stepElement.getAsJsonArray()) {
                String key = featureElement.getAsString();
                assertFalse(key.equals("extrabiomes:swamp_huge_mushroom")
                                || key.equals("extrabiomes:mushroom_island_huge_mushroom")
                                || key.equals("extrabiomes:mushroom_surface_mycelium_floor"),
                        entry.getKey() + " bakes in " + key + ", which a biome modifier already delivers via a tag");
            }
        }
    }

    private static void assertNeverCombines(String biomeKey, String featureA, String featureB) {
        JsonObject generated = JavaDatapackJson.load(
                "src/main/resources/data/extrabiomes/worldgen/biome/" + biomeKey + ".json");
        JsonArray steps = generated.getAsJsonArray("features");
        for (JsonElement stepElement : steps) {
            JsonArray step = stepElement.getAsJsonArray();
            boolean hasA = false;
            boolean hasB = false;
            for (JsonElement featureElement : step) {
                String key = featureElement.getAsString();
                hasA |= key.equals(featureA);
                hasB |= key.equals(featureB);
            }
            assertFalse(hasA && hasB, biomeKey + " combines " + featureA + " with " + featureB + ": " + step);
        }
    }
}
