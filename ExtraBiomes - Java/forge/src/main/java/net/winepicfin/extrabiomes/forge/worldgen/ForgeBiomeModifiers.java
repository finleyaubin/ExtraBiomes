package net.winepicfin.extrabiomes.forge.worldgen;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.GenerationStep.Decoration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.world.BiomeGenerationSettingsBuilder;
import net.minecraftforge.common.world.MobSpawnSettingsBuilder;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.winepicfin.extrabiomes.ExtraBiomes;
import net.winepicfin.extrabiomes.entity.ModEntities;
import net.winepicfin.extrabiomes.util.ModTags;
import net.winepicfin.extrabiomes.worldgen.MobSpawnWeightTuning;
import net.winepicfin.extrabiomes.worldgen.ModPlacedFeatures;
import net.winepicfin.extrabiomes.worldgen.biomes.ModBiomes;
import net.winepicfin.extrabiomes.worldgen.features.boulder.BoulderFeatures;
import net.winepicfin.extrabiomes.worldgen.features.mushroom.MushroomFeatures;
import net.winepicfin.extrabiomes.worldgen.features.undergroundjungle.UndergroundJungleFeatures;

/**
 * Forge twin of FabricBiomeModifiers. It runs at server start, not on BiomeLoadingEvent, because
 * only then are the biome tags bound and the datapack's placed features reachable.
 */
@Mod.EventBusSubscriber(modid = ExtraBiomes.MOD_ID)
public final class ForgeBiomeModifiers {
    private ForgeBiomeModifiers() {
    }

    @SubscribeEvent
    public static void onServerAboutToStart(ServerAboutToStartEvent event) {
        RegistryAccess registries = event.getServer().registryAccess();
        Registry<PlacedFeature> features = registries.registryOrThrow(Registry.PLACED_FEATURE_REGISTRY);
        registries.registryOrThrow(Registry.BIOME_REGISTRY).holders().forEach(biome -> modify(biome, features));
    }

    // Every biome gets features added in this order, which keeps vanilla's global feature order free of cycles.
    private static void modify(Holder<Biome> biome, Registry<PlacedFeature> features) {
        BiomeGenerationSettingsBuilder generation = new BiomeGenerationSettingsBuilder(biome.value().getGenerationSettings());
        MobSpawnSettingsBuilder spawns = new MobSpawnSettingsBuilder(biome.value().getMobSettings());
        addFeatures(biome, generation, features);
        addSpawns(biome, spawns);
        biome.value().generationSettings = generation.build();
        biome.value().mobSettings = spawns.build();
    }

    private static void addFeatures(Holder<Biome> biome, BiomeGenerationSettingsBuilder generation, Registry<PlacedFeature> features) {
        if (biome.is(ModTags.Biomes.GETS_BOULDERS)) {
            add(generation, features, Decoration.LOCAL_MODIFICATIONS, BoulderFeatures.SELECT_BOULDER_PLACED_KEY);
        }
        if (biome.is(ModTags.Biomes.GETS_SWAMP_HUGE_MUSHROOMS)) {
            add(generation, features, Decoration.VEGETAL_DECORATION, MushroomFeatures.SWAMP_HUGE_MUSHROOM_PLACED_KEY);
        }
        if (biome.is(ModBiomes.FUNGLE_JUNGLE)) {
            add(generation, features, Decoration.LOCAL_MODIFICATIONS, MushroomFeatures.FUNGLE_JUNGLE_MYCELIUM_PATCH_PLACED_KEY);
        }
        if (biome.is(ModTags.Biomes.LUSH_MESA)) {
            add(generation, features, Decoration.TOP_LAYER_MODIFICATION, ModPlacedFeatures.LUSH_GRASS_PLACED_KEY);
        }
        if (biome.is(ModTags.Biomes.GETS_MUSHROOM_ISLAND_FEATURES)) {
            add(generation, features, Decoration.VEGETAL_DECORATION, MushroomFeatures.MUSHROOM_ISLAND_HUGE_MUSHROOM_PLACED_KEY);
            add(generation, features, Decoration.LOCAL_MODIFICATIONS, MushroomFeatures.MUSHROOM_SURFACE_MYCELIUM_FLOOR_PLACED_KEY);
        }
        // Dark Forest stick piles close a feature order cycle with jungle_marsh.
        if (biome.is(ModTags.Biomes.GETS_STICK_PILES) && !biome.is(Biomes.DARK_FOREST)) {
            add(generation, features, Decoration.VEGETAL_DECORATION, BoulderFeatures.SELECT_STICK_PILE_PLACED_KEY);
        }
        if (biome.is(BiomeTags.IS_JUNGLE)) {
            add(generation, features, Decoration.UNDERGROUND_DECORATION, UndergroundJungleFeatures.CAVE_VINE_PLACED_KEY);
            add(generation, features, Decoration.VEGETAL_DECORATION, UndergroundJungleFeatures.GRASS_FLOOR_PLACED_KEY);
            add(generation, features, Decoration.VEGETAL_DECORATION, UndergroundJungleFeatures.GRASS_FLOOR_UPPER_PLACED_KEY);
        }
    }

    private static void addSpawns(Holder<Biome> biome, MobSpawnSettingsBuilder spawns) {
        boolean fungleJungle = biome.is(ModBiomes.FUNGLE_JUNGLE);
        if (biome.is(BiomeTags.IS_JUNGLE)) {
            add(spawns, MobCategory.MONSTER, ModEntities.GIANT_TORTOISE.get(), MobSpawnWeightTuning.GIANT_TORTOISE, 1, 2);
        }
        if (biome.is(Tags.Biomes.IS_OVERWORLD) && !fungleJungle) {
            add(spawns, MobCategory.MONSTER, ModEntities.HARPY.get(), MobSpawnWeightTuning.HARPY, 1, 1);
        }
        if (biome.is(ModTags.Biomes.SPAWNS_HOPPLESHROOM)) {
            add(spawns, MobCategory.CREATURE, ModEntities.HOPPLESHROOM.get(), MobSpawnWeightTuning.HOPPLESHROOM, 1, 5);
        }
        if (biome.is(ModTags.Biomes.SPAWNS_JELLYFISH)) {
            add(spawns, MobCategory.WATER_AMBIENT, ModEntities.JELLYFISH.get(), MobSpawnWeightTuning.JELLYFISH, 3, 8);
        }
        if (biome.is(BiomeTags.IS_BEACH)) {
            add(spawns, MobCategory.WATER_AMBIENT, ModEntities.JELLYFISH.get(), MobSpawnWeightTuning.JELLYFISH_BEACH, 1, 1);
        }
        if (biome.is(BiomeTags.IS_JUNGLE) && !fungleJungle) {
            add(spawns, MobCategory.WATER_AMBIENT, ModEntities.PIRANHA.get(), MobSpawnWeightTuning.PIRANHA_JUNGLE,
                    MobSpawnWeightTuning.PIRANHA_JUNGLE_MIN_GROUP, MobSpawnWeightTuning.PIRANHA_JUNGLE_MAX_GROUP);
        }
        if (biome.is(Tags.Biomes.IS_SWAMP)) {
            add(spawns, MobCategory.WATER_AMBIENT, ModEntities.PIRANHA.get(), MobSpawnWeightTuning.PIRANHA_SWAMP, 2, 5);
        }
        if (biome.is(BiomeTags.IS_BEACH)) {
            add(spawns, MobCategory.CREATURE, ModEntities.PUCKOO.get(), MobSpawnWeightTuning.PUCKOO_BEACH,
                    MobSpawnWeightTuning.PUCKOO_BEACH_MIN_GROUP, MobSpawnWeightTuning.PUCKOO_BEACH_MAX_GROUP);
        }
        if (biome.is(BiomeTags.IS_JUNGLE)) {
            add(spawns, MobCategory.CREATURE, ModEntities.TREEFROG.get(), MobSpawnWeightTuning.TREEFROG_JUNGLE, 2, 3);
        }
        if (biome.is(ModTags.Biomes.IS_WETLAND)) {
            add(spawns, MobCategory.CREATURE, ModEntities.TREEFROG.get(), MobSpawnWeightTuning.TREEFROG_SWAMP, 2, 3);
        }
        if (biome.is(Tags.Biomes.IS_OVERWORLD)) {
            add(spawns, MobCategory.CREATURE, ModEntities.WORM.get(), MobSpawnWeightTuning.WORM, 1, 3);
        }
    }

    private static void add(BiomeGenerationSettingsBuilder generation, Registry<PlacedFeature> features, Decoration step,
                            ResourceKey<PlacedFeature> feature) {
        generation.addFeature(step, features.getHolderOrThrow(feature));
    }

    private static void add(MobSpawnSettingsBuilder spawns, MobCategory category, EntityType<?> type, int weight, int min, int max) {
        spawns.addSpawn(category, new MobSpawnSettings.SpawnerData(type, weight, min, max));
    }
}
