package net.winepicfin.extrabiomes.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.winepicfin.extrabiomes.ExtraBiomes;
import net.winepicfin.extrabiomes.worldgen.biomes.ModBiomes;
import net.winepicfin.extrabiomes.worldgen.biomes.surface.ModNoiseParameters;
import net.winepicfin.extrabiomes.neoforge.worldgen.ModBiomeModifiers;
import net.winepicfin.extrabiomes.worldgen.ModPlacedFeatures;
import net.winepicfin.extrabiomes.worldgen.ModConfigureFeatures;
import net.winepicfin.extrabiomes.worldgen.features.structurescatter.OasisPuddleFeature;
import net.winepicfin.extrabiomes.worldgen.features.oasis.OasisFossilFeatures;
import net.winepicfin.extrabiomes.worldgen.features.boulder.BoulderFeatures;
import net.winepicfin.extrabiomes.worldgen.features.mushroom.MushroomFeatures;
import net.winepicfin.extrabiomes.worldgen.features.moss.MossFeatures;
import net.winepicfin.extrabiomes.worldgen.features.crystalvalley.CrystalValleyFeatures;
import net.winepicfin.extrabiomes.worldgen.features.larchforest.LarchForestFeatures;
import net.winepicfin.extrabiomes.worldgen.features.moorland.MoorlandFeatures;
import net.winepicfin.extrabiomes.worldgen.features.mystic.MysticFeatures;
import net.winepicfin.extrabiomes.worldgen.features.glacier.GlacierFeatures;
import net.winepicfin.extrabiomes.worldgen.features.netherlands.NetherlandsOreFeatures;
import net.winepicfin.extrabiomes.worldgen.features.netherlands.NetherlandsTulipFeatures;
import net.winepicfin.extrabiomes.worldgen.features.netherlands.NetherlandsWheatFeatures;
import net.winepicfin.extrabiomes.worldgen.structure.windmill.WindmillStructures;
import net.winepicfin.extrabiomes.worldgen.features.jellycoral.JellyCoralFeatures;
import net.winepicfin.extrabiomes.worldgen.features.stonepillars.StonePillarsFeature;
import net.winepicfin.extrabiomes.worldgen.features.floatingjungle.FloatingJungleFeatures;
import net.winepicfin.extrabiomes.worldgen.features.taigaspike.TaigaSpikeFeatures;
import net.winepicfin.extrabiomes.worldgen.features.undergroundjungle.UndergroundJungleFeatures;
import net.winepicfin.extrabiomes.worldgen.features.charred.CharredForestFeatures;
import net.winepicfin.extrabiomes.worldgen.features.future.FutureDesertFeatures;
import net.winepicfin.extrabiomes.worldgen.features.future.FutureTreeFeatures;
import net.winepicfin.extrabiomes.worldgen.features.shatteredswamp.ShatteredSwampFeatures;
import net.winepicfin.extrabiomes.worldgen.features.tropical.TropicalIslandFeatures;
import net.winepicfin.extrabiomes.worldgen.features.brycepillars.BryceMesaPillarFeatures;
import net.winepicfin.extrabiomes.worldgen.features.palm.PalmTreeFeatures;
import net.winepicfin.extrabiomes.worldgen.features.volcanicmosstundra.VolcanicMossTundraFeatures;

import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class ModWorldGenProvider extends DatapackBuiltinEntriesProvider {
    public ModWorldGenProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries,BUILDER, Set.of(ExtraBiomes.MOD_ID));
    }
    // NOTE: RegistrySetBuilder.add() must only be called ONCE per registry - calling it repeatedly for
    // the same registry (as this used to, ~17 times each for CONFIGURED_FEATURE/PLACED_FEATURE) makes
    // RegistrySetBuilder.createState() insert that registry key more than once into its internal
    // per-registry lookup map, which throws "Multiple entries with same key: minecraft:worldgen/..."
    // the moment any datagen provider touches these registries (e.g. runData's biome tag provider).
    // Each registry therefore gets exactly one .add() call below, with all of this mod's bootstrap
    // methods for that registry chained together inside a single lambda.
    public static final RegistrySetBuilder BUILDER = new RegistrySetBuilder()
            .add(Registries.CONFIGURED_FEATURE, context -> {
                ModConfigureFeatures.bootstrap(context);
                OasisPuddleFeature.bootstrapConfigured(context);
                OasisFossilFeatures.bootstrapConfigured(context);
                BoulderFeatures.bootstrapConfigured(context);
                MushroomFeatures.bootstrapConfigured(context);
                MossFeatures.bootstrapConfigured(context);
                MoorlandFeatures.bootstrapConfigured(context);
                MysticFeatures.bootstrapConfigured(context);
                GlacierFeatures.bootstrapConfigured(context);
                NetherlandsOreFeatures.bootstrapConfigured(context);
                NetherlandsTulipFeatures.bootstrapConfigured(context);
                NetherlandsWheatFeatures.bootstrapConfigured(context);
                JellyCoralFeatures.bootstrapConfigured(context);
                StonePillarsFeature.bootstrapConfigured(context);
                TaigaSpikeFeatures.bootstrapConfigured(context);
                FloatingJungleFeatures.bootstrapConfigured(context);
                UndergroundJungleFeatures.bootstrapConfigured(context);
                CharredForestFeatures.bootstrapConfigured(context);
                FutureTreeFeatures.bootstrapConfigured(context);
                FutureDesertFeatures.bootstrapConfigured(context);
                ShatteredSwampFeatures.bootstrapConfigured(context);
                TropicalIslandFeatures.bootstrapConfigured(context);
                BryceMesaPillarFeatures.bootstrapConfigured(context);
                PalmTreeFeatures.bootstrapConfigured(context);
                VolcanicMossTundraFeatures.bootstrapConfigured(context);
                LarchForestFeatures.bootstrapConfigured(context);
                CrystalValleyFeatures.bootstrapConfigured(context);
            })
            .add(Registries.PLACED_FEATURE, context -> {
                ModPlacedFeatures.bootstrap(context);
                OasisPuddleFeature.bootstrapPlaced(context);
                OasisFossilFeatures.bootstrapPlaced(context);
                BoulderFeatures.bootstrapPlaced(context);
                MushroomFeatures.bootstrapPlaced(context);
                MossFeatures.bootstrapPlaced(context);
                MoorlandFeatures.bootstrapPlaced(context);
                MysticFeatures.bootstrapPlaced(context);
                GlacierFeatures.bootstrapPlaced(context);
                NetherlandsOreFeatures.bootstrapPlaced(context);
                NetherlandsTulipFeatures.bootstrapPlaced(context);
                NetherlandsWheatFeatures.bootstrapPlaced(context);
                JellyCoralFeatures.bootstrapPlaced(context);
                StonePillarsFeature.bootstrapPlaced(context);
                TaigaSpikeFeatures.bootstrapPlaced(context);
                FloatingJungleFeatures.bootstrapPlaced(context);
                UndergroundJungleFeatures.bootstrapPlaced(context);
                CharredForestFeatures.bootstrapPlaced(context);
                FutureTreeFeatures.bootstrapPlaced(context);
                FutureDesertFeatures.bootstrapPlaced(context);
                ShatteredSwampFeatures.bootstrapPlaced(context);
                TropicalIslandFeatures.bootstrapPlaced(context);
                BryceMesaPillarFeatures.bootstrapPlaced(context);
                VolcanicMossTundraFeatures.bootstrapPlaced(context);
                LarchForestFeatures.bootstrapPlaced(context);
                CrystalValleyFeatures.bootstrapPlaced(context);
            })
            .add(Registries.TEMPLATE_POOL, WindmillStructures::bootstrapTemplatePool)
            .add(Registries.STRUCTURE, WindmillStructures::bootstrapStructure)
            .add(Registries.STRUCTURE_SET, WindmillStructures::bootstrapStructureSet)
            .add(Registries.NOISE, ModNoiseParameters::bootstrap)
            .add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, ModBiomeModifiers::bootstrap)
            .add(Registries.BIOME, ModBiomes::boostrap);
}
