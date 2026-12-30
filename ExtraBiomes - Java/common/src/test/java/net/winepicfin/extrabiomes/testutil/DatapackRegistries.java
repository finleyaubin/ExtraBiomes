package net.winepicfin.extrabiomes.testutil;

import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import net.minecraft.SharedConstants;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.packs.FilePackResources;
import net.minecraft.server.packs.FolderPackResources;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.material.Material;
import net.winepicfin.extrabiomes.ExtraBiomes;
import net.winepicfin.extrabiomes.advancements.ModCriteriaTriggers;
import net.winepicfin.extrabiomes.block.custom.MossyPebbleBlock;
import net.winepicfin.extrabiomes.block.custom.PebbleBlock;
import net.winepicfin.extrabiomes.worldgen.structure.piratecove.PirateCoveStructure;
import net.winepicfin.extrabiomes.worldgen.structure.piratevillage.PirateVillageStructure;
import net.winepicfin.extrabiomes.worldgen.structure.windmill.WindmillStructure;
import net.winepicfin.extrabiomes.worldgen.tree.custom.CaveVineTreeDecorator;
import net.winepicfin.extrabiomes.worldgen.tree.custom.LarchFoliagePlacer;
import net.winepicfin.extrabiomes.worldgen.tree.custom.MysticTrunkPlacer;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

// Loads this mod's datapack registries the way a 1.19.2 server does. The mod's own registry entries
// normally come from Architectury's DeferredRegister, which needs a real loader, so they are
// registered into the live vanilla registries here; blocks, items and entities are placeholders.
public final class DatapackRegistries {
    public record Loaded(RegistryAccess registries, RegistryOps<JsonElement> ops) {
    }

    private static final List<Path> DATA_ROOTS = List.of(
            Paths.get("src/main/resources"),
            Paths.get("src/generated/resources"));

    // Tag references ("#extrabiomes:...") don't match because of the opening quote.
    private static final Pattern MOD_ID_REFERENCE = Pattern.compile("\"extrabiomes:([a-z0-9_./\\-]+)\"");

    private static Loaded instance;

    public static synchronized Loaded get() {
        if (instance == null) {
            SharedConstants.tryDetectVersion();
            Bootstrap.bootStrap();
            registerModEntries();
            instance = load();
        }
        return instance;
    }

    private static Loaded load() {
        List<PackResources> packs = new ArrayList<>();
        packs.add(new FilePackResources(vanillaJar()));
        DATA_ROOTS.stream().filter(Files::isDirectory)
                .forEach(root -> packs.add(new FolderPackResources(root.toFile())));
        try (MultiPackResourceManager resources = new MultiPackResourceManager(PackType.SERVER_DATA, packs)) {
            RegistryAccess.Writable registries = RegistryAccess.builtinCopy();
            return new Loaded(registries, RegistryOps.createAndLoad(JsonOps.INSTANCE, registries, resources));
        }
    }

    private static File vanillaJar() {
        try {
            return new File(Block.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        } catch (URISyntaxException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void registerModEntries() {
        Set<String> modIds = scanModIdReferences();
        reopenIntrusive(Registry.BLOCK);
        modIds.forEach(id -> register(Registry.BLOCK, id, placeholderBlock(id)));
        reopenIntrusive(Registry.ITEM);
        modIds.forEach(id -> register(Registry.ITEM, id, new Item(new Item.Properties())));
        reopenIntrusive(Registry.ENTITY_TYPE);
        modIds.forEach(id -> register(Registry.ENTITY_TYPE, id,
                EntityType.Builder.createNothing(MobCategory.MISC).build(id)));
        Stream.of(Registry.FEATURE, Registry.PLACEMENT_MODIFIERS, Registry.STRUCTURE_TYPES,
                Registry.TREE_DECORATOR_TYPES, Registry.TRUNK_PLACER_TYPES, Registry.FOLIAGE_PLACER_TYPES)
                .forEach(DatapackRegistries::reopen);

        register(Registry.FEATURE, "crystal_cluster",
                new net.winepicfin.extrabiomes.worldgen.features.crystalvalley.CrystalClusterFeature(net.winepicfin.extrabiomes.worldgen.features.crystalvalley.CrystalClusterFeature.Configuration.CODEC));
        register(Registry.FEATURE, "mystic_goo_conversion",
                new net.winepicfin.extrabiomes.worldgen.features.mystic.GooConversionFeature(NoneFeatureConfiguration.CODEC));
        register(Registry.FEATURE, "single_structure",
                new net.winepicfin.extrabiomes.worldgen.features.structurescatter.SingleStructureFeature(net.winepicfin.extrabiomes.worldgen.features.structurescatter.SingleStructureConfiguration.CODEC));
        register(Registry.FEATURE, "circuit_board",
                new net.winepicfin.extrabiomes.worldgen.features.future.CircuitBoardFeature(NoneFeatureConfiguration.CODEC));
        register(Registry.FEATURE, "underground_jungle_cave_vine",
                new net.winepicfin.extrabiomes.worldgen.features.undergroundjungle.CaveVineFeature(NoneFeatureConfiguration.CODEC));
        register(Registry.FEATURE, "underground_jungle_fallen_jungle_tree",
                new net.winepicfin.extrabiomes.worldgen.features.undergroundjungle.FallenJungleTreeFeature(NoneFeatureConfiguration.CODEC));
        register(Registry.FEATURE, "underground_jungle_multi",
                new net.winepicfin.extrabiomes.worldgen.features.undergroundjungle.MultiFeature(net.winepicfin.extrabiomes.worldgen.features.undergroundjungle.MultiFeatureConfiguration.CODEC));
        register(Registry.FEATURE, "snow_patch",
                new net.winepicfin.extrabiomes.worldgen.features.larchforest.SnowPatchFeature(NoneFeatureConfiguration.CODEC));
        register(Registry.FEATURE, "netherlands_wheat_field",
                new net.winepicfin.extrabiomes.worldgen.features.netherlands.NetherlandsWheatFieldFeature(NoneFeatureConfiguration.CODEC));
        register(Registry.FEATURE, "netherlands_tulip_field",
                new net.winepicfin.extrabiomes.worldgen.features.netherlands.NetherlandsTulipFieldFeature(NoneFeatureConfiguration.CODEC));
        register(Registry.FEATURE, "bryce_pillars",
                new net.winepicfin.extrabiomes.worldgen.features.brycepillars.BrycePillarsFeature(net.winepicfin.extrabiomes.worldgen.features.brycepillars.BrycePillarsConfiguration.CODEC));
        register(Registry.FEATURE, "basalt_bank",
                new net.winepicfin.extrabiomes.worldgen.features.volcanicmosstundra.BasaltBankFeature(NoneFeatureConfiguration.CODEC));
        register(Registry.FEATURE, "lava_flow_kickstart",
                new net.winepicfin.extrabiomes.worldgen.features.volcanicmosstundra.LavaFlowKickstartFeature(NoneFeatureConfiguration.CODEC));
        register(Registry.FEATURE, "glacier_ceiling_lavafall",
                new net.winepicfin.extrabiomes.worldgen.features.glacier.CeilingLavafallFeature(NoneFeatureConfiguration.CODEC));
        register(Registry.FEATURE, "glacier_ice_encased_loot",
                new net.winepicfin.extrabiomes.worldgen.features.glacier.IceEncasedLootFeature(NoneFeatureConfiguration.CODEC));
        register(Registry.FEATURE, "glacier_crevasse",
                new net.winepicfin.extrabiomes.worldgen.features.glacier.CrevasseFeature(NoneFeatureConfiguration.CODEC));
        register(Registry.FEATURE, "glacier_finish",
                new net.winepicfin.extrabiomes.worldgen.features.glacier.GlacierFinishFeature(NoneFeatureConfiguration.CODEC));
        register(Registry.FEATURE, "glacier_meltwater_stream",
                new net.winepicfin.extrabiomes.worldgen.features.glacier.MeltwaterStreamFeature(NoneFeatureConfiguration.CODEC));
        register(Registry.FEATURE, "glacier_cave_pillar",
                new net.winepicfin.extrabiomes.worldgen.features.glacier.CavePillarFeature(net.winepicfin.extrabiomes.worldgen.features.glacier.CavePillarFeature.Configuration.CODEC));
        register(Registry.FEATURE, "glacier_erratic",
                new net.winepicfin.extrabiomes.worldgen.features.glacier.ErraticFeature(NoneFeatureConfiguration.CODEC));
        register(Registry.FEATURE, "moorland_double_tall_grass",
                new net.winepicfin.extrabiomes.worldgen.features.moorland.DoubleTallGrassFeature(NoneFeatureConfiguration.CODEC));
        register(Registry.FEATURE, "moorland_waterlily_fixup",
                new net.winepicfin.extrabiomes.worldgen.features.moorland.WaterLilyFixupFeature(NoneFeatureConfiguration.CODEC));
        register(Registry.PLACEMENT_MODIFIERS, "river_noise_filter",
                (PlacementModifierType<net.winepicfin.extrabiomes.worldgen.features.volcanicmosstundra.RiverNoiseFilter>) () -> net.winepicfin.extrabiomes.worldgen.features.volcanicmosstundra.RiverNoiseFilter.CODEC);
        register(Registry.PLACEMENT_MODIFIERS, "min_y_filter",
                (PlacementModifierType<net.winepicfin.extrabiomes.worldgen.features.volcanicmosstundra.MinYFilter>) () -> net.winepicfin.extrabiomes.worldgen.features.volcanicmosstundra.MinYFilter.CODEC);
        register(Registry.PLACEMENT_MODIFIERS, "in_biome_chunk_sample",
                (PlacementModifierType<net.winepicfin.extrabiomes.worldgen.placement.InBiomeChunkSample>) () -> net.winepicfin.extrabiomes.worldgen.placement.InBiomeChunkSample.CODEC);
        register(Registry.PLACEMENT_MODIFIERS, "lake_safe_origin",
                (PlacementModifierType<net.winepicfin.extrabiomes.worldgen.placement.LakeSafeOrigin>) () -> net.winepicfin.extrabiomes.worldgen.placement.LakeSafeOrigin.CODEC);
        register(Registry.PLACEMENT_MODIFIERS, "chunk_origin_snap",
                (PlacementModifierType<net.winepicfin.extrabiomes.worldgen.placement.ChunkOriginSnap>) () -> net.winepicfin.extrabiomes.worldgen.placement.ChunkOriginSnap.CODEC);
        register(Registry.STRUCTURE_TYPES, "windmill",
                (StructureType<WindmillStructure>) () -> WindmillStructure.CODEC);
        register(Registry.STRUCTURE_TYPES, "pirate_village",
                (StructureType<PirateVillageStructure>) () -> PirateVillageStructure.CODEC);
        register(Registry.STRUCTURE_TYPES, "pirate_cove",
                (StructureType<PirateCoveStructure>) () -> PirateCoveStructure.CODEC);
        register(Registry.TREE_DECORATOR_TYPES, "cave_vine_tree_decorator",
                construct(TreeDecoratorType.class, CaveVineTreeDecorator.CODEC));
        register(Registry.TRUNK_PLACER_TYPES, "mystic_trunk_placer",
                construct(TrunkPlacerType.class, MysticTrunkPlacer.CODEC));
        register(Registry.FOLIAGE_PLACER_TYPES, "larch_foliage_placer",
                construct(FoliagePlacerType.class, LarchFoliagePlacer.CODEC));
        register(Registry.FOLIAGE_PLACER_TYPES, "rounded_crown_foliage_placer",
                construct(FoliagePlacerType.class, net.winepicfin.extrabiomes.worldgen.tree.custom.RoundedCrownFoliagePlacer.CODEC));
        // Registers itself on class load.
        ModCriteriaTriggers.LURED_PIRANHA_WITH_BAIT.getId();
    }

    private static <T> void register(Registry<T> registry, String path, T value) {
        Registry.register(registry, new ResourceLocation(ExtraBiomes.MOD_ID, path), value);
    }

    // Vanilla keeps these constructors private.
    @SuppressWarnings("unchecked")
    private static <T> T construct(Class<?> type, Codec<?> codec) {
        try {
            Constructor<?> constructor = type.getDeclaredConstructor(Codec.class);
            constructor.setAccessible(true);
            return (T) constructor.newInstance(codec);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    // Loot conditions check block properties, so slabs, doors and pebbles need their real shape.
    private static Block placeholderBlock(String id) {
        BlockBehaviour.Properties properties = BlockBehaviour.Properties.of(Material.STONE);
        if (id.equals("pebble_block")) {
            return new PebbleBlock(properties);
        }
        if (id.equals("mossy_pebble_block")) {
            return new MossyPebbleBlock(properties);
        }
        if (id.endsWith("_slab")) {
            return new SlabBlock(properties);
        }
        if (id.endsWith("_door")) {
            return new DoorBlock(properties) {
            };
        }
        return new Block(properties);
    }

    private static Set<String> scanModIdReferences() {
        Set<String> ids = new TreeSet<>();
        for (Path root : DATA_ROOTS) {
            if (!Files.isDirectory(root)) {
                continue;
            }
            try (Stream<Path> walk = Files.walk(root)) {
                for (Path file : walk.filter(p -> p.toString().endsWith(".json")).toList()) {
                    Matcher matcher = MOD_ID_REFERENCE.matcher(Files.readString(file, StandardCharsets.UTF_8));
                    while (matcher.find()) {
                        ids.add(matcher.group(1));
                    }
                }
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
        return ids;
    }

    private static void reopenIntrusive(Registry<?> registry) {
        reopen(registry);
        setField(registry, "intrusiveHolderCache", new IdentityHashMap<>());
    }

    private static void reopen(Registry<?> registry) {
        setField(registry, "frozen", false);
    }

    private static void setField(Registry<?> registry, String name, Object value) {
        try {
            Field field = MappedRegistry.class.getDeclaredField(name);
            field.setAccessible(true);
            field.set(registry, value);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private DatapackRegistries() {
    }
}
