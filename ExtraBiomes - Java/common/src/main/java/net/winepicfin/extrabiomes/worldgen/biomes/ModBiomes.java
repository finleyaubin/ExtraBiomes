package net.winepicfin.extrabiomes.worldgen.biomes;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.winepicfin.extrabiomes.ExtraBiomes;

public class ModBiomes
{
    public static final ResourceKey<Biome> CHARRED_FOREST = register("charred_forest");
    public static final ResourceKey<Biome> COLD_MESA = register("cold_mesa");
    public static final ResourceKey<Biome> COLD_MESA_BRYCE = register("cold_mesa_bryce");
    public static final ResourceKey<Biome> COLD_MESA_PLATEAU = register("cold_mesa_plateau");
    public static final ResourceKey<Biome> CRYSTAL_VALLEY = register("crystal_valley");
    public static final ResourceKey<Biome> DEEP_DARK_FOREST = register("deep_dark_forest");
    public static final ResourceKey<Biome> DEEP_DARK_GREEN = register("deep_dark_green");
    public static final ResourceKey<Biome> DESERT_BRYCE = register("desert_bryce");
    public static final ResourceKey<Biome> FLOATING_JUNGLE = register("floating_jungle");
    public static final ResourceKey<Biome> FUNGLE_JUNGLE = register("fungle_jungle");
    public static final ResourceKey<Biome> FUTURE_DESERT = register("future_desert");
    public static final ResourceKey<Biome> GLACIER = register("glacier");
    public static final ResourceKey<Biome> GRAND_OASIS = register("grand_oasis");
    public static final ResourceKey<Biome> JELLYFISH_FIELDS = register("jellyfish_fields");
    public static final ResourceKey<Biome> JUNGLE_MARSH = register("jungle_marsh");
    public static final ResourceKey<Biome> JUNGLE_PILLARS = register("jungle_pillars");
    public static final ResourceKey<Biome> LARCH_FOREST = register("larch_forest");
    public static final ResourceKey<Biome> LUSH_MESA = register("lush_mesa");
    public static final ResourceKey<Biome> LUSH_MESA_BRYCE = register("lush_mesa_bryce");
    public static final ResourceKey<Biome> MOORLANDS = register("moorlands");
    public static final ResourceKey<Biome> MYSTIC_FOREST = register("mystic_forest");
    public static final ResourceKey<Biome> SHATTERED_SWAMP = register("shattered_swamp");
    public static final ResourceKey<Biome> SHATTERED_TAIGA_SPIKES = register("shattered_taiga_spikes");
    public static final ResourceKey<Biome> THE_NETHERLANDS = register("the_netherlands");
    public static final ResourceKey<Biome> THE_NETHERLANDS_MUTATED = register("the_netherlands_mutated");
    public static final ResourceKey<Biome> TAIGA_SPIKES = register("taiga_spikes");
    public static final ResourceKey<Biome> TROPICAL_ISLAND = register("tropical_island");
    public static final ResourceKey<Biome> VOLCANIC_MOSS_TUNDRA = register("volcanic_moss_tundra");

    private static ResourceKey<Biome> register(String name)
    {
        return ResourceKey.create(Registry.BIOME_REGISTRY, new ResourceLocation(ExtraBiomes.MOD_ID, name));
    }
}
