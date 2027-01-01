"""Names and minecraft.wiki pages for the vanilla features and structures that generate in our biomes."""
import json
import sys
from functools import cache

import blockmodels

# First matching prefix wins. None means it isn't worth listing.
FEATURES = [
    ("amethyst_geode", "Amethyst geodes", "Amethyst_Geode"),
    ("blue_ice", "Blue ice", "Blue_Ice"),
    ("brown_mushroom", "Brown mushrooms", "Mushroom"),
    ("red_mushroom", "Red mushrooms", "Mushroom"),
    ("dark_forest_vegetation", "Dark forest trees and huge mushrooms", "Dark_Forest"),
    ("disk_clay", "Clay patches", "Clay"),
    ("disk_gravel", "Gravel patches", "Gravel"),
    ("disk_sand", "Sand patches", "Sand"),
    ("flower_", "Flowers", "Flower"),
    ("forest_flowers", "Flowers", "Flower"),
    ("forest_rock", "Mossy boulders", "Mossy_Cobblestone"),
    ("freeze_top_layer", "Snow and ice cover", "Snow"),
    ("glow_lichen", "Glow lichen", "Glow_Lichen"),
    ("lake_lava", "Lava lakes", "Lava_Lake"),
    ("monster_room", "Monster rooms", "Monster_Room"),
    ("ore_andesite", "Andesite", "Andesite"),
    ("ore_coal", "Coal ore", "Coal_Ore"),
    ("ore_copper", "Copper ore", "Copper_Ore"),
    ("ore_diamond", "Diamond ore", "Diamond_Ore"),
    ("ore_diorite", "Diorite", "Diorite"),
    ("ore_dirt", "Dirt", "Dirt"),
    ("ore_gold", "Gold ore", "Gold_Ore"),
    ("ore_granite", "Granite", "Granite"),
    ("ore_gravel", "Gravel", "Gravel"),
    ("ore_iron", "Iron ore", "Iron_Ore"),
    ("ore_lapis", "Lapis lazuli ore", "Lapis_Lazuli_Ore"),
    ("ore_redstone", "Redstone ore", "Redstone_Ore"),
    ("ore_tuff", "Tuff", "Tuff"),
    ("patch_berry", "Sweet berry bushes", "Sweet_Berry_Bush"),
    ("patch_cactus", "Cacti", "Cactus"),
    ("patch_dead_bush", "Dead bushes", "Dead_Bush"),
    ("patch_dry_grass", "Dry grass", "Dry_Grass"),
    ("patch_firefly_bush", "Firefly bushes", "Firefly_Bush"),
    ("patch_grass", "Grass", "Short_Grass"),
    ("patch_large_fern", "Large ferns", "Large_Fern"),
    ("patch_melon", "Melons", "Melon"),
    ("patch_pumpkin", "Pumpkins", "Pumpkin"),
    ("patch_sugar_cane", "Sugar cane", "Sugar_Cane"),
    ("patch_waterlily", "Lily pads", "Lily_Pad"),
    ("sculk_patch", "Sculk", "Sculk"),
    ("sculk_vein", "Sculk veins", "Sculk_Vein"),
    ("sea_pickle", "Sea pickles", "Sea_Pickle"),
    ("seagrass", "Seagrass", "Seagrass"),
    ("spring_lava", "Lava springs", "Spring"),
    ("spring_water", "Water springs", "Spring"),
    ("trees_birch_and_oak", "Birch and oak trees", "Tree"),
    ("trees_jungle", "Jungle trees", "Jungle_Tree"),
    ("trees_old_growth_spruce", "Giant spruce trees", "Spruce"),
    ("trees_plains", "Oak trees", "Oak"),
    ("trees_swamp", "Swamp oak trees", "Oak"),
    ("trees_taiga", "Spruce trees", "Spruce"),
    ("underwater_magma", "Underwater magma", "Magma_Block"),
    ("vines", "Vines", "Vines"),
    ("warm_ocean_vegetation", "Coral reefs", "Coral_Reef"),
]

STRUCTURES = [
    ("abandoned_camp", "Abandoned camp", "Abandoned_Camp"),
    ("ancient_city", "Ancient city", "Ancient_City"),
    ("buried_treasure", "Buried treasure", "Buried_Treasure"),
    ("desert_pyramid", "Desert pyramid", "Desert_Pyramid"),
    ("igloo", "Igloo", "Igloo"),
    ("jungle_temple", "Jungle temple", "Jungle_Pyramid"),
    ("mineshaft", "Mineshaft", "Mineshaft"),
    ("ocean_monument", "Ocean monument", "Ocean_Monument"),
    ("ocean_ruin", "Ocean ruins", "Ocean_Ruins"),
    ("pillager_outpost", "Pillager outpost", "Pillager_Outpost"),
    ("ruined_portal", "Ruined portal", "Ruined_Portal"),
    ("shipwreck", "Shipwreck", "Shipwreck"),
    ("stronghold", "Stronghold", "Stronghold"),
    ("swamp_hut", "Swamp hut", "Swamp_Hut"),
    ("trail_ruins", "Trail ruins", "Trail_Ruins"),
    ("trial_chambers", "Trial chambers", "Trial_Chambers"),
    ("village", "Village", "Village"),
    ("woodland_mansion", "Woodland mansion", "Woodland_Mansion"),
]


def lookup(table, key, kind):
    for prefix, name, page in table:
        if key.startswith(prefix):
            return name, page
    sys.exit(f"vanilla {kind} {key!r} has no name in generator/vanilla_worldgen.py")


def url(page):
    return f"https://minecraft.wiki/w/{page}"


def links(table, keys, kind):
    found = sorted({lookup(table, k, kind) for k in keys})
    return [f"- [{name}]({url(page)})" for name, page in found]


def biomes():
    """Vanilla biome display names and their minecraft.wiki pages."""
    jar = blockmodels.jar()
    lang = json.loads(jar.read("assets/minecraft/lang/en_us.json"))
    folder = "data/minecraft/worldgen/biome/"
    stems = [n[len(folder):-5] for n in jar.namelist() if n.startswith(folder) and n.endswith(".json")]
    names = [lang[f"biome.minecraft.{s}"] for s in stems]
    return {name: url(name.replace(" ", "_")) for name in names}


def tag_link(tag):
    namespace, path = tag.split(":", 1)
    structure = path.removeprefix("has_structure/")
    if namespace == "minecraft":
        page = lookup(STRUCTURES, structure, "structure")[1] if structure != path else "Biome_tag_(Java_Edition)"
        return f"[`#{tag}`]({url(page)})"
    page = "community:common_tags" if namespace == "c" else "tutorial:tags"
    return f"[`#{tag}`](https://wiki.fabricmc.net/{page})"


@cache
def vanilla_tags():
    jar = blockmodels.jar()
    folder = "data/minecraft/tags/worldgen/biome/"
    return {"minecraft:" + n[len(folder):-5]: {v["id"] if isinstance(v, dict) else v for v in json.loads(jar.read(n))["values"]}
            for n in jar.namelist() if n.startswith(folder) and n.endswith(".json")}


def structures_in(biome_id, mod_tags):
    tags = {tag: set(values) for tag, values in vanilla_tags().items()}
    for tag, values in mod_tags.items():
        tags.setdefault(tag, set()).update(values)

    def contains(tag, stack=()):
        return any(v == biome_id or (v.startswith("#") and v[1:] not in stack and contains(v[1:], stack + (tag,)))
                   for v in tags.get(tag, ()))

    prefix = "minecraft:has_structure/"
    return sorted(t[len(prefix):] for t in tags if t.startswith(prefix) and contains(t))
