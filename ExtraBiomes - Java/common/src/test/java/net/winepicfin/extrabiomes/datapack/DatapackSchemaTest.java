package net.winepicfin.extrabiomes.datapack;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.Tag;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.feature.ConfiguredStructureFeature;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.minecraft.world.level.storage.loot.Deserializers;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.PredicateManager;
import net.winepicfin.extrabiomes.testutil.DatapackRegistries;
import net.winepicfin.extrabiomes.worldgen.features.structurescatter.SingleStructureConfiguration;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.winepicfin.extrabiomes.ExtraBiomes;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Parses every datapack JSON file with the same parser a 1.18.2 server uses for its folder.
class DatapackSchemaTest {
    private static final List<Path> DATA_ROOTS = List.of(
            Paths.get("src/main/resources/data"),
            Paths.get("src/generated/resources/data"));

    @Test
    void everyDatapackJsonFileParses() {
        DatapackRegistries.get();
        List<String> failures = new ArrayList<>();
        for (Path root : DATA_ROOTS) {
            if (!Files.isDirectory(root)) {
                continue;
            }
            for (Path file : listJsonFiles(root)) {
                try {
                    parse(root.relativize(file), read(file));
                } catch (RuntimeException e) {
                    failures.add(file + ": " + e.getMessage());
                }
            }
        }

        assertEquals("", String.join("\n", failures));
    }

    // A missing template is skipped silently in game, so nothing else catches a wrong id.
    @Test
    void everyScatteredStructureTemplateExists() {
        List<String> missing = DatapackRegistries.get().registries()
                .registryOrThrow(Registry.CONFIGURED_FEATURE_REGISTRY).holders()
                .map(Holder::value)
                .map(ConfiguredFeature::config)
                .filter(SingleStructureConfiguration.class::isInstance)
                .map(config -> ((SingleStructureConfiguration) config).structure())
                .filter(id -> getClass().getResource("/data/" + id.getNamespace() + "/structures/" + id.getPath() + ".nbt") == null)
                .map(Object::toString)
                .sorted()
                .toList();

        assertEquals(List.of(), missing);
    }

    // World creation crashes if two biomes list the same placed features in conflicting orders.
    @Test
    void biomeFeatureOrderHasNoCycle() {
        Registry<Biome> biomes = DatapackRegistries.get().registries().registryOrThrow(Registry.BIOME_REGISTRY);
        Set<Holder<Biome>> overworld = new LinkedHashSet<>(
                MultiNoiseBiomeSource.Preset.OVERWORLD.biomeSource(biomes).possibleBiomes());
        biomes.holders()
                .filter(biome -> biome.key().location().getNamespace().equals(ExtraBiomes.MOD_ID))
                .forEach(overworld::add);

        featureSorterOf(List.copyOf(overworld)).featuresPerStep();
    }

    // 1.18.2 only sorts features from inside a biome source, so this wraps the biomes in a bare one.
    private static BiomeSource featureSorterOf(List<Holder<Biome>> biomes) {
        return new BiomeSource(biomes) {
            @Override
            protected Codec<? extends BiomeSource> codec() {
                throw new UnsupportedOperationException();
            }

            @Override
            public BiomeSource withSeed(long seed) {
                return this;
            }

            @Override
            public Holder<Biome> getNoiseBiome(int x, int y, int z, Climate.Sampler sampler) {
                return biomes.get(0);
            }
        };
    }

    // Unknown spawner types decode as pig, unknown sounds are silent and one unknown tag value drops
    // the whole tag, so none of those show up as parse failures.
    @Test
    void everyBiomeSpawnerMusicAndTagIdExists() {
        Registry<Biome> biomes = DatapackRegistries.get().registries().registryOrThrow(Registry.BIOME_REGISTRY);
        List<String> missing = new ArrayList<>();
        for (Path root : DATA_ROOTS) {
            if (!Files.isDirectory(root)) {
                continue;
            }
            for (Path file : listJsonFiles(root)) {
                String path = root.relativize(file).toString().replace('\\', '/');
                if (path.contains("/worldgen/biome/") && !path.contains("/tags/")) {
                    JsonObject biome = read(file);
                    biome.getAsJsonObject("spawners").entrySet().forEach(category -> category.getValue().getAsJsonArray()
                            .forEach(spawner -> requireId(Registry.ENTITY_TYPE, spawner.getAsJsonObject().get("type"), file, missing)));
                    JsonObject effects = biome.getAsJsonObject("effects");
                    if (effects.has("music")) {
                        JsonElement sound = effects.getAsJsonObject("music").get("sound");
                        if (sound.getAsString().startsWith("minecraft:")) {
                            requireId(Registry.SOUND_EVENT, sound, file, missing);
                        }
                    }
                } else if (path.contains("/tags/worldgen/biome/")) {
                    read(file).getAsJsonArray("values").forEach(value -> {
                        if (value.isJsonPrimitive() && !value.getAsString().startsWith("#")) {
                            requireId(biomes, value, file, missing);
                        }
                    });
                }
            }
        }

        assertEquals(List.of(), missing);
    }

    private static void requireId(Registry<?> registry, JsonElement id, Path file, List<String> missing) {
        if (!registry.containsKey(new ResourceLocation(id.getAsString()))) {
            missing.add(file + ": " + id.getAsString());
        }
    }

    // relativePath is <namespace>/<type folder>/.../<name>.json
    private static void parse(Path relativePath, JsonObject json) {
        String path = relativePath.toString().replace('\\', '/');
        String[] parts = path.substring(0, path.length() - ".json".length()).split("/", 3);
        ResourceLocation id = new ResourceLocation(parts[0], parts[2]);
        switch (parts[1]) {
            case "loot_tables" -> Deserializers.createLootTableSerializer().create().fromJson(json, LootTable.class);
            case "recipes" -> RecipeManager.fromJson(id, json);
            case "advancements" -> Advancement.Builder.fromJson(json, new DeserializationContext(id, new PredicateManager()));
            case "tags" -> Tag.Builder.tag().addFromJson(json, id.toString());
            case "worldgen" -> decode(worldgenCodec(parts[2].split("/")[0]), json);
            default -> throw new IllegalStateException("No parser for data folder " + parts[1]);
        }
    }

    private static Codec<?> worldgenCodec(String folder) {
        return switch (folder) {
            case "biome" -> Biome.DIRECT_CODEC;
            case "configured_feature" -> ConfiguredFeature.DIRECT_CODEC;
            case "placed_feature" -> PlacedFeature.DIRECT_CODEC;
            case "noise" -> NormalNoise.NoiseParameters.DIRECT_CODEC;
            case "configured_structure_feature" -> ConfiguredStructureFeature.DIRECT_CODEC;
            case "structure_set" -> StructureSet.DIRECT_CODEC;
            case "template_pool" -> StructureTemplatePool.DIRECT_CODEC;
            default -> throw new IllegalStateException("No codec for worldgen folder " + folder);
        };
    }

    private static void decode(Codec<?> codec, JsonElement json) {
        DataResult<?> result = codec.parse(DatapackRegistries.get().ops(), json);
        result.error().ifPresent(error -> {
            throw new IllegalStateException(error.message());
        });
    }

    private static JsonObject read(Path file) {
        try {
            return JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static List<Path> listJsonFiles(Path root) {
        try (Stream<Path> walk = Files.walk(root)) {
            return walk.filter(p -> p.toString().endsWith(".json")).sorted().toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
