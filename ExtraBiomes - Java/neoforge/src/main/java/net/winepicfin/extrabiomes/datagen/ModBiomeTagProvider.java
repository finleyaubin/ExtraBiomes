package net.winepicfin.extrabiomes.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.BiomeTagsProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.neoforged.neoforge.common.Tags;
import net.winepicfin.extrabiomes.ExtraBiomes;
import net.winepicfin.extrabiomes.commondatagen.ConventionalBiomeTagContents;
import net.winepicfin.extrabiomes.util.ModTags;
import net.winepicfin.extrabiomes.worldgen.biomes.ModBiomes;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ModBiomeTagProvider extends BiomeTagsProvider {
    public ModBiomeTagProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(packOutput, lookupProvider);
    }

    // Ports each ExtraBiomes biome's Bedrock "minecraft:tags" component onto its real vanilla
    // BiomeTags equivalent, where one exists (see the source Bedrock jsons under
    // ExtraBiomes - Bedrock/packs/BP/biomes/*.biome.json for the original tag lists). Bedrock tags with
    // no vanilla concept (cave/rare/mutated/etc.) have no Java target
    // and are intentionally left unmapped. TheNetherlands(_Mutated) carries bedrock's "nether"/
    // "nether_wastes" tags but is deliberately generated in the Overworld (see its own class), so
    // IS_NETHER is intentionally NOT applied here.
    @Override
    protected void addTags(HolderLookup.Provider provider) {
        super.addTags(provider);

        this.tag(BiomeTags.IS_OVERWORLD)
                .add(ModBiomes.CHARRED_FOREST, ModBiomes.COLD_MESA, ModBiomes.COLD_MESA_BRYCE, ModBiomes.COLD_MESA_PLATEAU,
                        ModBiomes.CRYSTAL_VALLEY,
                        ModBiomes.DEEP_DARK_FOREST, ModBiomes.DEEP_DARK_GREEN, ModBiomes.DESERT_BRYCE, ModBiomes.FLOATING_JUNGLE,
                        ModBiomes.FUNGLE_JUNGLE, ModBiomes.FUTURE_DESERT, ModBiomes.GLACIER, ModBiomes.GRAND_OASIS,
                        ModBiomes.JELLYFISH_FIELDS, ModBiomes.JUNGLE_MARSH, ModBiomes.JUNGLE_PILLARS, ModBiomes.LARCH_FOREST,
                        ModBiomes.LUSH_MESA, ModBiomes.LUSH_MESA_BRYCE, ModBiomes.MOORLANDS, ModBiomes.MYSTIC_FOREST, ModBiomes.SHATTERED_SWAMP,
                        ModBiomes.SHATTERED_TAIGA_SPIKES, ModBiomes.THE_NETHERLANDS, ModBiomes.THE_NETHERLANDS_MUTATED,
                        ModBiomes.TAIGA_SPIKES, ModBiomes.TROPICAL_ISLAND, ModBiomes.VOLCANIC_MOSS_TUNDRA);

        this.tag(BiomeTags.IS_FOREST).add(ModBiomes.CHARRED_FOREST, ModBiomes.DEEP_DARK_FOREST, ModBiomes.LARCH_FOREST);
        this.tag(BiomeTags.IS_JUNGLE).add(ModBiomes.DEEP_DARK_GREEN, ModBiomes.FLOATING_JUNGLE, ModBiomes.FUNGLE_JUNGLE,
                ModBiomes.JUNGLE_MARSH, ModBiomes.JUNGLE_PILLARS, ModBiomes.LUSH_MESA, ModBiomes.LUSH_MESA_BRYCE);
        this.tag(BiomeTags.IS_TAIGA).add(ModBiomes.DEEP_DARK_FOREST, ModBiomes.SHATTERED_TAIGA_SPIKES, ModBiomes.TAIGA_SPIKES);
        this.tag(BiomeTags.IS_BADLANDS).add(ModBiomes.COLD_MESA, ModBiomes.COLD_MESA_BRYCE, ModBiomes.COLD_MESA_PLATEAU,
                ModBiomes.LUSH_MESA, ModBiomes.LUSH_MESA_BRYCE);
        this.tag(BiomeTags.IS_OCEAN).add(ModBiomes.JELLYFISH_FIELDS, ModBiomes.TROPICAL_ISLAND);
        this.tag(BiomeTags.IS_BEACH).add(ModBiomes.GRAND_OASIS, ModBiomes.TROPICAL_ISLAND);
        this.tag(BiomeTags.IS_RIVER).add(ModBiomes.MOORLANDS);
        this.tag(BiomeTags.IS_HILL).add(ModBiomes.GRAND_OASIS);
        this.tag(BiomeTags.IS_MOUNTAIN).add(ModBiomes.GRAND_OASIS);

        // Lets vanilla village structure sets spawn in ExtraBiomes biomes whose climate/terrain reads as
        // that village type - only biomes with genuinely flat, open ground like their vanilla counterpart.
        this.tag(BiomeTags.HAS_VILLAGE_PLAINS).add(ModBiomes.MOORLANDS, ModBiomes.THE_NETHERLANDS, ModBiomes.THE_NETHERLANDS_MUTATED);
        this.tag(BiomeTags.HAS_VILLAGE_TAIGA).add(ModBiomes.DEEP_DARK_FOREST, ModBiomes.TAIGA_SPIKES, ModBiomes.SHATTERED_TAIGA_SPIKES);
        this.tag(BiomeTags.HAS_VILLAGE_SAVANNA).add(ModBiomes.GRAND_OASIS);

        this.tag(BiomeTags.HAS_TRAIL_RUINS).add(ModBiomes.DEEP_DARK_FOREST, ModBiomes.LARCH_FOREST);
        this.tag(BiomeTags.HAS_TRIAL_CHAMBERS).add(ModBiomes.CHARRED_FOREST, ModBiomes.COLD_MESA, ModBiomes.COLD_MESA_BRYCE,
                ModBiomes.COLD_MESA_PLATEAU, ModBiomes.CRYSTAL_VALLEY, ModBiomes.DESERT_BRYCE, ModBiomes.FLOATING_JUNGLE, ModBiomes.FUNGLE_JUNGLE,
                ModBiomes.FUTURE_DESERT, ModBiomes.GLACIER, ModBiomes.GRAND_OASIS, ModBiomes.JELLYFISH_FIELDS,
                ModBiomes.JUNGLE_MARSH, ModBiomes.JUNGLE_PILLARS, ModBiomes.LARCH_FOREST, ModBiomes.LUSH_MESA,
                ModBiomes.LUSH_MESA_BRYCE, ModBiomes.MOORLANDS, ModBiomes.MYSTIC_FOREST, ModBiomes.SHATTERED_SWAMP,
                ModBiomes.SHATTERED_TAIGA_SPIKES, ModBiomes.THE_NETHERLANDS, ModBiomes.THE_NETHERLANDS_MUTATED,
                ModBiomes.TAIGA_SPIKES, ModBiomes.TROPICAL_ISLAND, ModBiomes.VOLCANIC_MOSS_TUNDRA);
        this.tag(BiomeTags.HAS_ANCIENT_CITY).add(ModBiomes.DEEP_DARK_GREEN);
        this.tag(BiomeTags.HAS_SWAMP_HUT).add(ModBiomes.SHATTERED_SWAMP, ModBiomes.MYSTIC_FOREST);
        this.tag(BiomeTags.HAS_JUNGLE_TEMPLE).add(ModBiomes.JUNGLE_MARSH, ModBiomes.JUNGLE_PILLARS, ModBiomes.FUNGLE_JUNGLE);
        this.tag(BiomeTags.HAS_IGLOO).add(ModBiomes.TAIGA_SPIKES, ModBiomes.SHATTERED_TAIGA_SPIKES, ModBiomes.GLACIER);
        this.tag(BiomeTags.HAS_OCEAN_RUIN_WARM).add(ModBiomes.JELLYFISH_FIELDS, ModBiomes.TROPICAL_ISLAND);
        this.tag(BiomeTags.HAS_PILLAGER_OUTPOST).add(ModBiomes.MOORLANDS, ModBiomes.LARCH_FOREST);
        this.tag(BiomeTags.HAS_ABANDONED_CAMP_TAIGA).add(ModBiomes.LARCH_FOREST);
        this.tag(BiomeTags.HAS_ABANDONED_CAMP_SWAMP).add(ModBiomes.SHATTERED_SWAMP);
        this.tag(BiomeTags.MINESHAFT_BLOCKING).add(ModBiomes.DEEP_DARK_GREEN);

        this.tag(BiomeTags.SPAWNS_COLD_VARIANTS_UNDERGROUND).add(ModBiomes.GLACIER);
        addAll(BiomeTags.SPAWNS_COLD_VARIANT_FROGS, ConventionalBiomeTagContents.COLD_VARIANT_BIOMES);
        addAll(BiomeTags.SPAWNS_WARM_VARIANT_FROGS, ConventionalBiomeTagContents.WARM_VARIANT_BIOMES);
        addAll(BiomeTags.SPAWNS_COLD_VARIANT_FARM_ANIMALS, ConventionalBiomeTagContents.COLD_VARIANT_BIOMES);
        addAll(BiomeTags.SPAWNS_WARM_VARIANT_FARM_ANIMALS, ConventionalBiomeTagContents.WARM_VARIANT_BIOMES);
        addAll(BiomeTags.SPAWNS_CORAL_VARIANT_ZOMBIE_NAUTILUS, ConventionalBiomeTagContents.WARM_OCEAN_BIOMES);
        addAll(BiomeTags.SPAWNS_GOLD_RABBITS, ConventionalBiomeTagContents.DESERT_BIOMES);
        this.tag(BiomeTags.SPAWNS_SNOW_FOXES).add(ModBiomes.COLD_MESA, ModBiomes.COLD_MESA_BRYCE, ModBiomes.COLD_MESA_PLATEAU,
                ModBiomes.GLACIER, ModBiomes.SHATTERED_TAIGA_SPIKES);
        this.tag(BiomeTags.SPAWNS_WHITE_RABBITS).add(ModBiomes.COLD_MESA, ModBiomes.COLD_MESA_BRYCE, ModBiomes.COLD_MESA_PLATEAU,
                ModBiomes.GLACIER, ModBiomes.SHATTERED_TAIGA_SPIKES, ModBiomes.TAIGA_SPIKES);

        // Mob-spawn biome groupings (see ModBiomeModifiers). Piranha/Treefrog/Hoppleshroom read the
        // shared cross-loader convention tags (forge:is_swamp, forge:is_mushroom - Fabric's own
        // ModBiomeTagProvider mirrors these onto c:swamp/c:mushroom) directly rather than a
        // mod-local tag, so a third-party mod's swamp/mushroom biome is picked up automatically
        // without needing to know ExtraBiomes exists. We also contribute our own biomes into those
        // same convention tags, the same courtesy other mods extend to us.
        this.tag(Tags.Biomes.IS_SWAMP).add(Biomes.SWAMP, Biomes.MANGROVE_SWAMP, ModBiomes.SHATTERED_SWAMP);
        this.tag(Tags.Biomes.IS_MUSHROOM).add(Biomes.MUSHROOM_FIELDS);
        this.tag(ModTags.Biomes.GETS_MUSHROOM_ISLAND_FEATURES).addTag(Tags.Biomes.IS_MUSHROOM).add(ModBiomes.FUNGLE_JUNGLE);
        this.tag(ModTags.Biomes.GETS_SWAMP_HUGE_MUSHROOMS).add(Biomes.DARK_FOREST, ModBiomes.JUNGLE_MARSH,
                ModBiomes.DEEP_DARK_FOREST, ModBiomes.MYSTIC_FOREST, ModBiomes.SHATTERED_SWAMP);

        this.tag(ModTags.Biomes.IS_WETLAND).addTag(Tags.Biomes.IS_SWAMP).add(ModBiomes.MOORLANDS);
        this.tag(ModTags.Biomes.SPAWNS_HOPPLESHROOM).addTag(Tags.Biomes.IS_MUSHROOM).add(Biomes.CRIMSON_FOREST, Biomes.WARPED_FOREST).add(ModBiomes.FUNGLE_JUNGLE);
        this.tag(ModTags.Biomes.SPAWNS_JELLYFISH).add(ModBiomes.JELLYFISH_FIELDS);

        ConventionalBiomeTagContents.TAGS.forEach((path, biomes) -> {
            var tag = this.tag(ConventionalBiomeTagContents.tagKey(path));
            biomes.forEach(tag::add);
        });
    }

    private void addAll(TagKey<Biome> key, List<ResourceKey<Biome>> biomes) {
        var tag = this.tag(key);
        biomes.forEach(tag::add);
    }
}
