package net.winepicfin.extrabiomes.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.foliageplacers.BlobFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.SpruceFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.trunkplacers.FancyTrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.StraightTrunkPlacer;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;
import net.winepicfin.extrabiomes.ExtraBiomes;
import net.winepicfin.extrabiomes.block.ModBlocks;
import net.winepicfin.extrabiomes.worldgen.features.structurescatter.ModStructureScatterFeatures;
import net.winepicfin.extrabiomes.worldgen.features.structurescatter.SingleStructureConfiguration;
import net.winepicfin.extrabiomes.worldgen.tree.custom.LarchFoliagePlacer;

import java.util.List;
import java.util.Optional;

public class ModConfigureFeatures {
    public static final ResourceKey<ConfiguredFeature<?, ?>> MYSTIC_KEY = registerKey("mystic");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MYSTIC_SAPLING_KEY = registerKey("mystic_sapling");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SKY_KEY = registerKey("sky");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CHARRED_KEY = registerKey("charred");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LARCH_KEY = registerKey("larch");

    public static final ResourceKey<ConfiguredFeature<?, ?>> LUSH_GRASS_KEY = registerKey("lush_grass");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GRAND_OASIS_DEAD_BUSH_KEY = registerKey("grand_oasis_dead_bush");

    // Keeps trees from growing through each other, as Bedrock's block allowlist does.
    private static final float MYSTIC_MIN_CLEAR_FRACTION = 0.9F;

    private static final int MYSTIC_ROOT_DEPTH = 8;

    public static void bootstrap(BootstrapContext<ConfiguredFeature<?, ?>> context){
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);
        BlockStateProvider belowTrunk = TreeConfiguration.defaultPlaceBelowTreeTrunkProvider(biomes);
        // Bedrock's single hand-built tree; the anchor is the middle of its trunk.
        Identifier mysticTree = Identifier.fromNamespaceAndPath(ExtraBiomes.MOD_ID, "tree/mystic_tree");
        BlockPos mysticTrunk = new BlockPos(7, 0, 8);
        register(context, MYSTIC_KEY, ModStructureScatterFeatures.SINGLE_STRUCTURE.get(), new SingleStructureConfiguration(mysticTree, Optional.empty(), 0, false, Optional.of(mysticTrunk),
                MYSTIC_MIN_CLEAR_FRACTION, false, List.of(), 0.0F, false, false, false, false, MYSTIC_ROOT_DEPTH));
        register(context, MYSTIC_SAPLING_KEY, ModStructureScatterFeatures.SINGLE_STRUCTURE.get(),
                SingleStructureConfiguration.onlyReplacingAir(mysticTree, mysticTrunk, MYSTIC_ROOT_DEPTH));
        // sky_tree.mcstructure has a conical/tapered silhouette that SpruceFoliagePlacer matches far better than the round BlobFoliagePlacer this used before.
        register(context, SKY_KEY,Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(ModBlocks.SKY_LOG.get()),
                new StraightTrunkPlacer(6, 3, 0),
                BlockStateProvider.simple(ModBlocks.SKY_LEAVES.get()),
                new SpruceFoliagePlacer(ConstantInt.of(2), ConstantInt.of(1), UniformInt.of(3, 5)),
                new TwoLayersFeatureSize(2, 0, 2), belowTrunk).build()
        );
        // Palm trees are no longer a procedural Feature.TREE - see PalmTreeFeatures.SELECT_PALM_KEY, which PalmTreeGrower/ModPlacedFeatures reference instead, since real palm trunks lean/kink and can't be reproduced by a TrunkPlacer/FoliagePlacer pair.
        register(context, CHARRED_KEY,Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.BASALT),
                new FancyTrunkPlacer(5, 2, 0),
                BlockStateProvider.simple(Blocks.AIR),
                new BlobFoliagePlacer(ConstantInt.of(0),ConstantInt.of(0),0),
                new TwoLayersFeatureSize(0, 0, 0), belowTrunk).build()
        );
        register(context, LARCH_KEY, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(ModBlocks.LARCH_LOG.get()),
                new StraightTrunkPlacer(10, 4, 0),
                BlockStateProvider.simple(ModBlocks.LARCH_LEAVES.get()),
                new LarchFoliagePlacer(ConstantInt.of(2), ConstantInt.of(1), UniformInt.of(2, 3)),
                new TwoLayersFeatureSize(2, 0, 2), belowTrunk).build()
        );
        List<OreConfiguration.TargetBlockState> grassBlob = List.of(OreConfiguration.target(new TagMatchTest(BlockTags.TERRACOTTA), Blocks.GRASS_BLOCK.defaultBlockState()));
        register(context, LUSH_GRASS_KEY, Feature.ORE, new OreConfiguration(grassBlob, 30, 0));
        // Requested addition: a small scattering of dead bush on Grand Oasis's sand - deliberately its own
        // low-count PlacedFeature (see ModPlacedFeatures.GRAND_OASIS_DEAD_BUSH_PLACED_KEY) rather than
        // relying on BiomeDefaultFeatures.addDesertVegetation's own dead bush patch, so this biome's count
        // can be tuned independently of vanilla desert's.
        register(context, GRAND_OASIS_DEAD_BUSH_KEY, Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.DEAD_BUSH)));
    }
    private static ResourceKey<ConfiguredFeature<?, ?>> registerKey(String name){
        return ResourceKey.create(Registries.CONFIGURED_FEATURE,Identifier.fromNamespaceAndPath(ExtraBiomes.MOD_ID, name));
    }
    private static <FC extends FeatureConfiguration, F extends Feature<FC>> void register(BootstrapContext<ConfiguredFeature<?, ?>> context, ResourceKey<ConfiguredFeature<?, ?>>key,F feature, FC configuration){
        context.register(key,new ConfiguredFeature<>(feature,configuration));
    }
}
