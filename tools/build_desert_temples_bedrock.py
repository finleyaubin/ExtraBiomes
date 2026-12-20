"""Generate the Bedrock desert temples from the Java ones.

Usage:
    python tools/build_desert_temples_bedrock.py [git-ref]

Converts the structure templates and loot tables that tools/build_desert_temples.py writes for Java, and adds the
Bedrock jigsaw, structure set and template pool for each temple. The Java files are read from git-ref (default 26.4,
the Java development branch), since Bedrock branches carry an older copy of the Java project. Needs nbtlib.
Re-runnable: overwrites its own output.
"""
import gzip
import io
import json
import os
import subprocess
import sys

import nbtlib

import build_floating_islands as bfi
from bedrock_features import write_json
from mcstructure import T_byte, T_comp, T_int, T_str

GIT_REF = sys.argv[1] if len(sys.argv) > 1 else "26.4"
JAVA_DATA = "ExtraBiomes - Java/common/src/main/resources/data/extrabiomes"
GROUND_Y = 16
SALT = 14357617

# Temple name -> the Bedrock biome tag it generates in.
TEMPLES = {
    "desert_bryce": "desert_bryce",
    "grand_oasis": "oasis",
    "future_desert": "future",
    "volcanic_moss_tundra": "volcanic_moss_tundra",
}

# Bedrock's weirdo_direction is the side the tall half of the stair is on, the same as Java's facing.
WEIRDO_DIRECTION = {"east": 0, "west": 1, "south": 2, "north": 3}
BLOCK_ENTITIES = {
    "minecraft:chest": ("Chest", "chests"),
    "minecraft:brushable_block": ("BrushableBlock", "archaeology"),
}
VANILLA_LOOT = {
    "minecraft:chests/desert_pyramid": "loot_tables/chests/desert_pyramid.json",
    "minecraft:archaeology/desert_pyramid": "loot_tables/entities/desert_pyramid_brushable_block.json",
}


def read_java(path):
    return subprocess.check_output(["git", "-C", bfi.HERE, "show", f"{GIT_REF}:{JAVA_DATA}/{path}"])


def bedrock_states(name, props):
    short = name.split(":")[1]
    if name == "extrabiomes:black_sandstone_stairs":
        assert props["shape"] == "straight", props
        return {"extrabiomes:is_upside_down": T_byte(props["half"] == "top"), "extrabiomes:direction": T_int(0),
                "minecraft:vertical_half": T_str(props["half"]), "minecraft:cardinal_direction": T_str(props["facing"])}
    if short.endswith("_stairs"):
        assert props["shape"] == "straight", props
        return {"weirdo_direction": T_int(WEIRDO_DIRECTION[props["facing"]]),
                "upside_down_bit": T_byte(props["half"] == "top")}
    if name == "extrabiomes:cut_black_sandstone_slab":
        return {"extrabiomes:is_double": T_byte(0), "minecraft:vertical_half": T_str(props["type"])}
    if short.endswith("_slab"):
        return {"minecraft:vertical_half": T_str(props["type"])}
    if short == "chest":
        return {"minecraft:cardinal_direction": T_str(props["facing"])}
    if short == "pointed_dripstone":
        return {"dripstone_thickness": T_str(props["thickness"]),
                "hanging": T_byte(props["vertical_direction"] == "down")}
    if short == "stone_pressure_plate":
        return {"redstone_signal": T_int(0)}
    if short == "suspicious_sand":
        return {"brushed_progress": T_int(0), "hanging": T_byte(0)}
    if short == "tnt":
        return {"explode_bit": T_byte(0)}
    if short == "water":
        return {"liquid_depth": T_int(int(props["level"]))}
    assert not props, f"no Bedrock state mapping for {name} {props}"
    return {}


def loot_path(java_id):
    return f"loot_tables/{java_id.split(':')[1]}.json"


def convert_structure(temple):
    root = nbtlib.File.parse(io.BytesIO(gzip.decompress(read_java(f"structure/desert_temple/{temple}.nbt"))))
    palette = []
    for entry in root["palette"]:
        name = str(entry["id"])
        props = {k: str(v) for k, v in entry.get("properties", {}).items()}
        key = name + json.dumps(props, sort_keys=True)
        bfi.BLOCKS[key] = (name, bedrock_states(name, props))
        palette.append(key)
    cells = {}
    for block in root["blocks"]:
        pos = tuple(int(v) for v in block["pos"])
        cells[pos] = palette[int(block["state"])]
        if "nbt" in block:
            entity_id, _ = BLOCK_ENTITIES[str(block["nbt"]["id"])]
            bfi.RAW_BE[pos] = T_comp({"block_entity_data": T_comp({
                "id": T_str(entity_id), "LootTable": T_str(loot_path(str(block["nbt"]["LootTable"])))})})
    bfi.STRUCT_DIR = os.path.join(bfi.BP, "structures", "extrabiomes", "desert_temple")
    bfi.write_bedrock_structure(temple, *(int(v) for v in root["size"]), cells, pad=False)


def convert_entry(entry):
    weight = {"weight": entry["weight"]} if "weight" in entry else {}
    if entry["type"] == "minecraft:loot_table":
        return {"type": "loot_table", "name": VANILLA_LOOT[entry["value"]], **weight}
    functions = [{"function": "set_count", "count": {"min": f["count"]["min"], "max": f["count"]["max"]}}
                 for f in entry.get("functions", [])]
    return {"type": "item", "name": entry["name"], **weight, **({"functions": functions} if functions else {})}


def convert_loot(temple, kind):
    name = f"desert_temple_{temple}"
    table = json.loads(read_java(f"loot_table/{kind}/{name}.json"))
    pools = []
    for pool in table["pools"]:
        rolls = pool["rolls"]
        if isinstance(rolls, dict):
            rolls = {"min": rolls["min"], "max": rolls["max"]}
        pools.append({"rolls": rolls, "entries": [convert_entry(e) for e in pool["entries"]]})
    write_json(os.path.join(bfi.BP, "loot_tables", kind), name, {"pools": pools})


def write_worldgen(temple, biome_tag, salt):
    identifier = f"extrabiomes:desert_temple_{temple}"
    worldgen = os.path.join(bfi.BP, "worldgen")
    write_json(os.path.join(worldgen, "template_pools", "desert_temple"), temple, {
        "format_version": "1.26.10",
        "minecraft:template_pool": {
            "description": {"identifier": identifier},
            "elements": [{"weight": 1, "element": {
                "element_type": "minecraft:single_pool_element",
                "location": f"extrabiomes/desert_temple/{temple}",
                "projection": "rigid"}}],
        },
    })
    write_json(os.path.join(worldgen, "structures"), f"desert_temple_{temple}", {
        "format_version": "1.26.10",
        "minecraft:jigsaw": {
            "description": {"identifier": identifier},
            "step": "surface_structures",
            "heightmap_projection": "ocean_floor",
            "liquid_settings": "ignore_waterlogging",
            "start_height": {"type": "constant", "value": {"absolute": -GROUND_Y}},
            "max_depth": 1,
            "terrain_adaptation": "beard_thin",
            "start_pool": identifier,
            "max_distance_from_center": 80,
            "biome_filters": [{"test": "has_biome_tag", "value": biome_tag}],
        },
    })
    write_json(os.path.join(worldgen, "structure_sets"), f"desert_temple_{temple}", {
        "format_version": "1.21.100",
        "minecraft:structure_set": {
            "description": {"identifier": identifier},
            "placement": {"type": "minecraft:random_spread", "salt": salt, "separation": 8, "spacing": 32,
                          "spread_type": "linear"},
            "structures": [{"structure": identifier, "weight": 1}],
        },
    })


if __name__ == "__main__":
    for index, (temple, biome_tag) in enumerate(TEMPLES.items()):
        convert_structure(temple)
        for kind in ("chests", "archaeology"):
            convert_loot(temple, kind)
        write_worldgen(temple, biome_tag, SALT + index)
        print(f"{temple}: done")
