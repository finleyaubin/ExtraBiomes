package net.winepicfin.extrabiomes.commondatagen;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

import java.util.List;
import java.util.Map;

import static net.winepicfin.extrabiomes.worldgen.biomes.ModBiomes.*;

/**
 * Our biomes in the loaders' shared convention tags that other mods (spawn, structure, season and map mods)
 * read to understand a biome without knowing ExtraBiomes. Both loaders' tag providers read this map, so
 * the two can't drift. Vanilla-forwarded tags (is_forest, is_jungle, ...) are filled in the loader providers.
 */
public final class ConventionalBiomeTagContents {
    private ConventionalBiomeTagContents() {
    }

    public static final Map<String, List<ResourceKey<Biome>>> TAGS = Map.ofEntries(
            Map.entry("is_hot/overworld", List.of(CHARRED_FOREST, DESERT_BRYCE, FUTURE_DESERT, GRAND_OASIS, LUSH_MESA,
                    LUSH_MESA_BRYCE, TROPICAL_ISLAND, FLOATING_JUNGLE, FUNGLE_JUNGLE, JUNGLE_MARSH, JUNGLE_PILLARS, MYSTIC_FOREST)),
            Map.entry("is_temperate/overworld", List.of(DEEP_DARK_GREEN, JELLYFISH_FIELDS, MOORLANDS, SHATTERED_SWAMP,
                    THE_NETHERLANDS, THE_NETHERLANDS_MUTATED, CRYSTAL_VALLEY)),
            Map.entry("is_cold/overworld", List.of(COLD_MESA, COLD_MESA_BRYCE, COLD_MESA_PLATEAU, DEEP_DARK_FOREST, GLACIER,
                    LARCH_FOREST, SHATTERED_TAIGA_SPIKES, TAIGA_SPIKES, VOLCANIC_MOSS_TUNDRA)),
            Map.entry("is_wet/overworld", List.of(FLOATING_JUNGLE, FUNGLE_JUNGLE, JUNGLE_MARSH, JUNGLE_PILLARS, MOORLANDS,
                    MYSTIC_FOREST, SHATTERED_SWAMP, TROPICAL_ISLAND)),
            Map.entry("is_dry/overworld", List.of(CHARRED_FOREST, COLD_MESA, COLD_MESA_BRYCE, COLD_MESA_PLATEAU, DESERT_BRYCE,
                    FUTURE_DESERT, GRAND_OASIS, LUSH_MESA, LUSH_MESA_BRYCE)),
            Map.entry("is_sparse_vegetation/overworld", List.of(CHARRED_FOREST, COLD_MESA, COLD_MESA_BRYCE, COLD_MESA_PLATEAU,
                    DESERT_BRYCE, FUTURE_DESERT, GLACIER, MOORLANDS, THE_NETHERLANDS, THE_NETHERLANDS_MUTATED, VOLCANIC_MOSS_TUNDRA)),
            Map.entry("is_dense_vegetation/overworld", List.of(DEEP_DARK_FOREST, DEEP_DARK_GREEN, FLOATING_JUNGLE, FUNGLE_JUNGLE,
                    JUNGLE_MARSH, JUNGLE_PILLARS, LARCH_FOREST, LUSH_MESA, LUSH_MESA_BRYCE, MYSTIC_FOREST)),
            Map.entry("is_desert", List.of(DESERT_BRYCE, FUTURE_DESERT, GRAND_OASIS)),
            Map.entry("is_sandy", List.of(DESERT_BRYCE, FUTURE_DESERT, GRAND_OASIS)),
            Map.entry("is_plains", List.of(MOORLANDS, THE_NETHERLANDS, THE_NETHERLANDS_MUTATED)),
            Map.entry("is_snowy", List.of(COLD_MESA, COLD_MESA_BRYCE, COLD_MESA_PLATEAU, GLACIER, SHATTERED_TAIGA_SPIKES, TAIGA_SPIKES)),
            Map.entry("is_icy", List.of(GLACIER)),
            Map.entry("is_plateau", List.of(COLD_MESA_PLATEAU)),
            Map.entry("is_lush", List.of(DEEP_DARK_GREEN, LUSH_MESA, LUSH_MESA_BRYCE, MYSTIC_FOREST)),
            Map.entry("is_magical", List.of(FLOATING_JUNGLE, FUNGLE_JUNGLE, MYSTIC_FOREST, CRYSTAL_VALLEY)),
            Map.entry("is_rare", List.of(COLD_MESA_BRYCE, DESERT_BRYCE, FLOATING_JUNGLE, FUNGLE_JUNGLE, LUSH_MESA_BRYCE,
                    SHATTERED_SWAMP, SHATTERED_TAIGA_SPIKES, THE_NETHERLANDS_MUTATED)),
            Map.entry("is_spooky", List.of(CHARRED_FOREST, DEEP_DARK_FOREST, DEEP_DARK_GREEN)),
            Map.entry("is_dead", List.of(CHARRED_FOREST)),
            Map.entry("is_aquatic", List.of(JELLYFISH_FIELDS, TROPICAL_ISLAND)),
            Map.entry("is_floral", List.of(THE_NETHERLANDS, THE_NETHERLANDS_MUTATED, CRYSTAL_VALLEY)),
            Map.entry("is_dark_forest", List.of(DEEP_DARK_FOREST)),
            Map.entry("is_tree/coniferous", List.of(DEEP_DARK_FOREST, LARCH_FOREST, SHATTERED_TAIGA_SPIKES, TAIGA_SPIKES)),
            Map.entry("is_tree/jungle", List.of(DEEP_DARK_GREEN, FLOATING_JUNGLE, FUNGLE_JUNGLE, JUNGLE_MARSH, JUNGLE_PILLARS,
                    LUSH_MESA, LUSH_MESA_BRYCE)));

    /** Where Forge and NeoForge keep each tag, under "forge:"; tags they have no name for are left out. */
    public static final Map<String, String> FORGE_PATHS = Map.ofEntries(
            Map.entry("is_hot/overworld", "is_hot/overworld"),
            Map.entry("is_cold/overworld", "is_cold/overworld"),
            Map.entry("is_wet/overworld", "is_wet/overworld"),
            Map.entry("is_dry/overworld", "is_dry/overworld"),
            Map.entry("is_sparse_vegetation/overworld", "is_sparse/overworld"),
            Map.entry("is_dense_vegetation/overworld", "is_dense/overworld"),
            Map.entry("is_desert", "is_desert"),
            Map.entry("is_sandy", "is_sandy"),
            Map.entry("is_plains", "is_plains"),
            Map.entry("is_snowy", "is_snowy"),
            Map.entry("is_plateau", "is_plateau"),
            Map.entry("is_lush", "is_lush"),
            Map.entry("is_rare", "is_rare"),
            Map.entry("is_spooky", "is_spooky"),
            Map.entry("is_aquatic", "is_water"),
            Map.entry("is_tree/coniferous", "is_coniferous"));

    /** Where Fabric keeps each tag, under "c:"; tags it has no name for are left out. */
    public static final Map<String, String> FABRIC_PATHS = Map.ofEntries(
            Map.entry("is_hot/overworld", "climate_hot"),
            Map.entry("is_temperate/overworld", "climate_temperate"),
            Map.entry("is_cold/overworld", "climate_cold"),
            Map.entry("is_wet/overworld", "climate_wet"),
            Map.entry("is_dry/overworld", "climate_dry"),
            Map.entry("is_sparse_vegetation/overworld", "vegetation_sparse"),
            Map.entry("is_dense_vegetation/overworld", "vegetation_dense"),
            Map.entry("is_desert", "desert"),
            Map.entry("is_plains", "plains"),
            Map.entry("is_snowy", "snowy"),
            Map.entry("is_icy", "icy"),
            Map.entry("is_aquatic", "aquatic"),
            Map.entry("is_floral", "floral"),
            Map.entry("is_dead", "dead"),
            Map.entry("is_tree/coniferous", "tree_coniferous"),
            Map.entry("is_tree/jungle", "tree_jungle"));

    /** Biomes where vanilla's cold-coated frogs spawn. */
    public static final List<ResourceKey<Biome>> COLD_VARIANT_BIOMES = List.of(DEEP_DARK_GREEN, COLD_MESA, COLD_MESA_BRYCE,
            COLD_MESA_PLATEAU, GLACIER, SHATTERED_TAIGA_SPIKES, TAIGA_SPIKES, VOLCANIC_MOSS_TUNDRA, LARCH_FOREST);

    /** Biomes where vanilla's warm-coated frogs spawn, beyond the jungle and badlands biomes already in vanilla's tag. */
    public static final List<ResourceKey<Biome>> WARM_VARIANT_BIOMES = List.of(CHARRED_FOREST, DESERT_BRYCE, FUTURE_DESERT,
            GRAND_OASIS, JELLYFISH_FIELDS, TROPICAL_ISLAND);

    public static final List<ResourceKey<Biome>> DESERT_BIOMES = List.of(DESERT_BRYCE, FUTURE_DESERT, GRAND_OASIS);

    public static TagKey<Biome> tagKey(String namespace, String path) {
        return TagKey.create(Registries.BIOME, new ResourceLocation(namespace, path));
    }
}
