package net.winepicfin.extrabiomes.neoforge.worldgen;

import net.winepicfin.extrabiomes.worldgen.biomes.ModBiomes;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.winepicfin.extrabiomes.ExtraBiomes;
import net.winepicfin.extrabiomes.entity.ModEntities;
import net.winepicfin.extrabiomes.util.ModTags;
import net.winepicfin.extrabiomes.worldgen.MobSpawnWeightTuning;
import net.winepicfin.extrabiomes.worldgen.ModPlacedFeatures;
import net.winepicfin.extrabiomes.worldgen.features.boulder.BoulderFeatures;
import net.winepicfin.extrabiomes.worldgen.features.mushroom.MushroomFeatures;
import net.winepicfin.extrabiomes.worldgen.features.undergroundjungle.UndergroundJungleFeatures;

import java.util.List;

public class ModBiomeModifiers {

    public static final ResourceKey<BiomeModifier> ADD_LUSH_GRASS = registerKey("add_lush_grass");
    public static final ResourceKey<BiomeModifier> ADD_UNDERGROUND_JUNGLE_VEGETATION = registerKey("add_underground_jungle_vegetation");
    public static final ResourceKey<BiomeModifier> ADD_UNDERGROUND_JUNGLE_CAVE_VINES = registerKey("add_underground_jungle_cave_vines");
    public static final ResourceKey<BiomeModifier> ADD_BOULDER = registerKey("add_boulder");
    public static final ResourceKey<BiomeModifier> ADD_STICK_PILE = registerKey("add_stick_pile");
    public static final ResourceKey<BiomeModifier> REMOVE_STICK_PILE_DARK_FOREST = registerKey("remove_stick_pile_dark_forest");
    public static final ResourceKey<BiomeModifier> ADD_MUSHROOM_FIELDS_HUGE_MUSHROOMS = registerKey("add_mushroom_fields_huge_mushrooms");
    public static final ResourceKey<BiomeModifier> ADD_MUSHROOM_FIELDS_SMALL_MUSHROOMS = registerKey("add_mushroom_fields_small_mushrooms");
    public static final ResourceKey<BiomeModifier> ADD_DARK_FOREST_HUGE_MUSHROOMS = registerKey("add_dark_forest_huge_mushrooms");
    public static final ResourceKey<BiomeModifier> ADD_FUNGLE_JUNGLE_MYCELIUM_PATCHES = registerKey("add_fungle_jungle_mycelium_patches");

    // Mob spawns ported from the Bedrock spawn_rules biome tags, applied to the matching vanilla
    // (and mod) biomes. Uses the vanilla biome tags, which this mod's datagen already folds its own
    // jungle/beach/etc. biomes into, so these cover both vanilla and ExtraBiomes biomes at once.
    public static final ResourceKey<BiomeModifier> ADD_SPAWN_GIANT_TORTOISE = registerKey("add_spawn_giant_tortoise");
    public static final ResourceKey<BiomeModifier> ADD_SPAWN_PIRANHA_JUNGLE = registerKey("add_spawn_piranha_jungle");
    public static final ResourceKey<BiomeModifier> ADD_SPAWN_PIRANHA_SWAMP = registerKey("add_spawn_piranha_swamp");
    public static final ResourceKey<BiomeModifier> ADD_SPAWN_TREEFROG_JUNGLE = registerKey("add_spawn_treefrog_jungle");
    public static final ResourceKey<BiomeModifier> ADD_SPAWN_TREEFROG_SWAMP = registerKey("add_spawn_treefrog_swamp");
    public static final ResourceKey<BiomeModifier> ADD_SPAWN_HOPPLESHROOM = registerKey("add_spawn_hoppleshroom");
    public static final ResourceKey<BiomeModifier> ADD_SPAWN_JELLYFISH = registerKey("add_spawn_jellyfish");
    public static final ResourceKey<BiomeModifier> ADD_SPAWN_JELLYFISH_BEACH = registerKey("add_spawn_jellyfish_beach");
    public static final ResourceKey<BiomeModifier> ADD_SPAWN_HARPY = registerKey("add_spawn_harpy");
    public static final ResourceKey<BiomeModifier> ADD_SPAWN_WORM = registerKey("add_spawn_worm");
    public static final ResourceKey<BiomeModifier> REMOVE_FUNGLE_JUNGLE_HOSTILE_SPAWNS = registerKey("remove_fungle_jungle_hostile_spawns");
    public static final ResourceKey<BiomeModifier> ADD_SPAWN_PUCKOO_BEACH = registerKey("add_spawn_puckoo_beach");

    private static final TagKey<Biome> IS_OVERWORLD = TagKey.create(Registries.BIOME, Identifier.parse("minecraft:is_overworld"));

    public static void bootstrap(BootstrapContext<BiomeModifier> context) {
        var placedFeatures = context.lookup(Registries.PLACED_FEATURE);
        var biomes = context.lookup(Registries.BIOME);

        context.register(ADD_LUSH_GRASS, new BiomeModifiers.AddFeaturesBiomeModifier(biomes.getOrThrow(ModTags.Biomes.LUSH_MESA),
                HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.LUSH_GRASS_PLACED_KEY)),
                GenerationStep.Decoration.TOP_LAYER_MODIFICATION));

        // Same underground_jungle recipe used for FloatingJungle/FungleJungle/etc (see
        // UndergroundJungleFeatures' class javadoc "Biome wiring" section), applied to every vanilla
        // jungle biome (jungle, sparse_jungle, bamboo_jungle) instead of one of this mod's own biomes.
        context.register(ADD_UNDERGROUND_JUNGLE_VEGETATION, new BiomeModifiers.AddFeaturesBiomeModifier(
                biomes.getOrThrow(BiomeTags.IS_JUNGLE),
                HolderSet.direct(
                        placedFeatures.getOrThrow(UndergroundJungleFeatures.GRASS_FLOOR_PLACED_KEY),
                        placedFeatures.getOrThrow(UndergroundJungleFeatures.GRASS_FLOOR_UPPER_PLACED_KEY)),
                GenerationStep.Decoration.VEGETAL_DECORATION));
        context.register(ADD_UNDERGROUND_JUNGLE_CAVE_VINES, new BiomeModifiers.AddFeaturesBiomeModifier(
                biomes.getOrThrow(BiomeTags.IS_JUNGLE),
                HolderSet.direct(placedFeatures.getOrThrow(UndergroundJungleFeatures.CAVE_VINE_PLACED_KEY)),
                GenerationStep.Decoration.UNDERGROUND_DECORATION));

        // Every biome that gets swamp_huge_mushroom or the mushroom-island features gets it HERE, through
        // ModTags.Biomes.GETS_SWAMP_HUGE_MUSHROOMS / GETS_MUSHROOM_ISLAND_FEATURES - none of this mod's own biomes
        // bake these into their definitions. A baked-in copy sits before every feature a third-party mod appends
        // (Dynamic Trees, Wilder Wild) while a modifier-delivered copy sits after them, so the same pair of features
        // ends up in opposite orders in two biomes and vanilla's FeatureSorter crashes with "Feature order cycle
        // found". Delivered by one modifier everywhere, every biome gets the same relative order. Registered before
        // the boulder/stick_pile block below so swamp_huge_mushroom still precedes select_stick_pile in every biome.
        context.register(ADD_MUSHROOM_FIELDS_HUGE_MUSHROOMS, new BiomeModifiers.AddFeaturesBiomeModifier(
                biomes.getOrThrow(ModTags.Biomes.GETS_MUSHROOM_ISLAND_FEATURES),
                HolderSet.direct(placedFeatures.getOrThrow(MushroomFeatures.MUSHROOM_ISLAND_HUGE_MUSHROOM_PLACED_KEY)),
                GenerationStep.Decoration.VEGETAL_DECORATION));
        // Small mod-added mushroom variants (via the mycelium-floor-patch mechanism -
        // MUSHROOM_SURFACE_MYCELIUM_FLOOR_PLACED_KEY's vegetationFeature is SELECT_MUSHROOM_KEY) were
        // already wired into FungleJungle directly, but mushroom-tagged vanilla/modded biomes only
        // ever got the huge mushroom modifier above - they had no path to this mod's own small
        // mushroom colours at all. Same generation step FungleJungle uses this feature at (LOCAL_MODIFICATIONS).
        context.register(ADD_MUSHROOM_FIELDS_SMALL_MUSHROOMS, new BiomeModifiers.AddFeaturesBiomeModifier(
                biomes.getOrThrow(ModTags.Biomes.GETS_MUSHROOM_ISLAND_FEATURES),
                HolderSet.direct(placedFeatures.getOrThrow(MushroomFeatures.MUSHROOM_SURFACE_MYCELIUM_FLOOR_PLACED_KEY)),
                GenerationStep.Decoration.LOCAL_MODIFICATIONS));
        context.register(ADD_FUNGLE_JUNGLE_MYCELIUM_PATCHES, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(ModBiomes.FUNGLE_JUNGLE)),
                HolderSet.direct(placedFeatures.getOrThrow(MushroomFeatures.FUNGLE_JUNGLE_MYCELIUM_PATCH_PLACED_KEY)),
                GenerationStep.Decoration.LOCAL_MODIFICATIONS));
        context.register(ADD_DARK_FOREST_HUGE_MUSHROOMS, new BiomeModifiers.AddFeaturesBiomeModifier(
                biomes.getOrThrow(ModTags.Biomes.GETS_SWAMP_HUGE_MUSHROOMS),
                HolderSet.direct(placedFeatures.getOrThrow(MushroomFeatures.SWAMP_HUGE_MUSHROOM_PLACED_KEY)),
                GenerationStep.Decoration.VEGETAL_DECORATION));

        // Underground badlands terracotta banding (including the near-lava glazed band) is handled
        // by ModSurfaceRules' bandlands()/glazedTerracottaBand() surface rules, not a biome modifier
        // - a Feature-based approach here was both redundant with vanilla's own real terracotta
        // banding mechanism and, being a per-chunk full-volume block scan, too slow ("Can't keep up"
        // warnings during world generation). See ModSurfaceRules.makeRules() javadoc.

        // Bedrock's boulder_placer/stick_pile_placer feature_rules (packs/BP/feature_rules/boulder/)
        // gate on has_biome_tag alone (boulder: plains/forest/jungle, stick_pile: forest/jungle).
        // GETS_BOULDERS/GETS_STICK_PILES are this mod's own curated tags (see ModTags.Biomes'
        // javadoc for why - broad vanilla-tag membership repeatedly produced cross-mod "Feature
        // order cycle found" crashes once a third-party mod's biome shared one of these features),
        // so only vanilla + this mod's own biomes are covered, not every third-party mod's tagged
        // biome.
        context.register(ADD_BOULDER, new BiomeModifiers.AddFeaturesBiomeModifier(
                biomes.getOrThrow(ModTags.Biomes.GETS_BOULDERS),
                HolderSet.direct(placedFeatures.getOrThrow(BoulderFeatures.SELECT_BOULDER_PLACED_KEY)),
                GenerationStep.Decoration.LOCAL_MODIFICATIONS));
        context.register(ADD_STICK_PILE, new BiomeModifiers.AddFeaturesBiomeModifier(
                biomes.getOrThrow(ModTags.Biomes.GETS_STICK_PILES),
                HolderSet.direct(placedFeatures.getOrThrow(BoulderFeatures.SELECT_STICK_PILE_PLACED_KEY)),
                GenerationStep.Decoration.VEGETAL_DECORATION));
        // Dark Forest specifically triggers vanilla's FeatureSorter "Feature order cycle found"
        // crash once it shares select_stick_pile with extrabiomes:jungle_marsh - bisected
        // empirically (see FabricBiomeModifiers' matching comment for the full story; reordering
        // this mod's own modifier registrations did not resolve it, so rather than continue
        // hunting a multi-hop contradiction through vanilla's own biome/feature graph, Dark Forest
        // is excluded here). Forge applies BiomeModifiers by Phase (ADD, then REMOVE), not
        // registration order, so this REMOVE always runs after every ADD above regardless of where
        // it's registered - every other GETS_STICK_PILES biome still gets stick piles from
        // ADD_STICK_PILE.
        context.register(REMOVE_STICK_PILE_DARK_FOREST, BiomeModifiers.RemoveFeaturesBiomeModifier.allSteps(
                HolderSet.direct(biomes.getOrThrow(Biomes.DARK_FOREST)),
                HolderSet.direct(placedFeatures.getOrThrow(BoulderFeatures.SELECT_STICK_PILE_PLACED_KEY))));

        // Mob spawns (Bedrock spawn_rules -> vanilla + mod biomes)
        // jungle tag: giant_tortoise, piranha, treefrog
        context.register(ADD_SPAWN_GIANT_TORTOISE, BiomeModifiers.AddSpawnsBiomeModifier.singleSpawn(
                biomes.getOrThrow(BiomeTags.IS_JUNGLE),
                new Weighted<>(new MobSpawnSettings.SpawnerData(ModEntities.GIANT_TORTOISE.get(), UniformInt.of(1, 2)), MobSpawnWeightTuning.GIANT_TORTOISE)));
        context.register(ADD_SPAWN_PIRANHA_JUNGLE, BiomeModifiers.AddSpawnsBiomeModifier.singleSpawn(
                biomes.getOrThrow(BiomeTags.IS_JUNGLE),
                new Weighted<>(new MobSpawnSettings.SpawnerData(ModEntities.PIRANHA.get(), UniformInt.of(MobSpawnWeightTuning.PIRANHA_JUNGLE_MIN_GROUP, MobSpawnWeightTuning.PIRANHA_JUNGLE_MAX_GROUP)), MobSpawnWeightTuning.PIRANHA_JUNGLE)));
        context.register(ADD_SPAWN_PIRANHA_SWAMP, BiomeModifiers.AddSpawnsBiomeModifier.singleSpawn(
                biomes.getOrThrow(Tags.Biomes.IS_SWAMP),
                new Weighted<>(new MobSpawnSettings.SpawnerData(ModEntities.PIRANHA.get(), UniformInt.of(2, 5)), MobSpawnWeightTuning.PIRANHA_SWAMP)));
        context.register(ADD_SPAWN_TREEFROG_JUNGLE, BiomeModifiers.AddSpawnsBiomeModifier.singleSpawn(
                biomes.getOrThrow(BiomeTags.IS_JUNGLE),
                new Weighted<>(new MobSpawnSettings.SpawnerData(ModEntities.TREEFROG.get(), UniformInt.of(2, 3)), MobSpawnWeightTuning.TREEFROG_JUNGLE)));
        context.register(ADD_SPAWN_TREEFROG_SWAMP, BiomeModifiers.AddSpawnsBiomeModifier.singleSpawn(
                biomes.getOrThrow(ModTags.Biomes.IS_WETLAND),
                new Weighted<>(new MobSpawnSettings.SpawnerData(ModEntities.TREEFROG.get(), UniformInt.of(2, 3)), MobSpawnWeightTuning.TREEFROG_SWAMP)));
        // crimson / warped / mushroom + this mod's nether biomes
        context.register(ADD_SPAWN_HOPPLESHROOM, BiomeModifiers.AddSpawnsBiomeModifier.singleSpawn(
                biomes.getOrThrow(ModTags.Biomes.SPAWNS_HOPPLESHROOM),
                new Weighted<>(new MobSpawnSettings.SpawnerData(ModEntities.HOPPLESHROOM.get(), UniformInt.of(1, 5)), MobSpawnWeightTuning.HOPPLESHROOM)));
        // jellyfish: dense in JellyfishFields, rare on beaches
        context.register(ADD_SPAWN_JELLYFISH, BiomeModifiers.AddSpawnsBiomeModifier.singleSpawn(
                biomes.getOrThrow(ModTags.Biomes.SPAWNS_JELLYFISH),
                new Weighted<>(new MobSpawnSettings.SpawnerData(ModEntities.JELLYFISH.get(), UniformInt.of(3, 8)), MobSpawnWeightTuning.JELLYFISH)));
        context.register(ADD_SPAWN_JELLYFISH_BEACH, BiomeModifiers.AddSpawnsBiomeModifier.singleSpawn(
                biomes.getOrThrow(BiomeTags.IS_BEACH),
                new Weighted<>(new MobSpawnSettings.SpawnerData(ModEntities.JELLYFISH.get(), UniformInt.of(1, 1)), MobSpawnWeightTuning.JELLYFISH_BEACH)));
        // harpy (no Bedrock biome filter) and worm ("animal" tag): overworld-wide
        context.register(ADD_SPAWN_HARPY, BiomeModifiers.AddSpawnsBiomeModifier.singleSpawn(
                biomes.getOrThrow(IS_OVERWORLD),
                new Weighted<>(new MobSpawnSettings.SpawnerData(ModEntities.HARPY.get(), UniformInt.of(1, 1)), MobSpawnWeightTuning.HARPY)));
        context.register(REMOVE_FUNGLE_JUNGLE_HOSTILE_SPAWNS, new BiomeModifiers.RemoveSpawnsBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(ModBiomes.FUNGLE_JUNGLE)),
                HolderSet.direct(ModEntities.HARPY.get().builtInRegistryHolder(), ModEntities.PIRANHA.get().builtInRegistryHolder())));
        context.register(ADD_SPAWN_WORM, BiomeModifiers.AddSpawnsBiomeModifier.singleSpawn(
                biomes.getOrThrow(IS_OVERWORLD),
                new Weighted<>(new MobSpawnSettings.SpawnerData(ModEntities.WORM.get(), UniformInt.of(1, 3)), MobSpawnWeightTuning.WORM)));
        // puckoo: any beach-tagged biome, vanilla or modded
        context.register(ADD_SPAWN_PUCKOO_BEACH, BiomeModifiers.AddSpawnsBiomeModifier.singleSpawn(
                biomes.getOrThrow(BiomeTags.IS_BEACH),
                new Weighted<>(new MobSpawnSettings.SpawnerData(ModEntities.PUCKOO.get(), UniformInt.of(MobSpawnWeightTuning.PUCKOO_BEACH_MIN_GROUP, MobSpawnWeightTuning.PUCKOO_BEACH_MAX_GROUP)), MobSpawnWeightTuning.PUCKOO_BEACH)));
    }

    private static ResourceKey<BiomeModifier> registerKey(String name) {
        return ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, Identifier.fromNamespaceAndPath(ExtraBiomes.MOD_ID, name));
    }
}
