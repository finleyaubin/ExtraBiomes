"""Convert the Pirate Village and Pirate Cove to Bedrock: templates, loot tables, jigsaws and structure set.

Usage:
    python tools/build_pirate_bedrock.py

The committed Java templates are the source of truth (they carry hand edits), so nothing is regenerated from code.
Re-runnable: overwrites its own output.
"""
import glob
import json
import os
import tempfile
import zipfile

import java2mc
from bedrock_features import NAMESPACE, write_json
from mcstructure import save

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
DATA = os.path.join(ROOT, "ExtraBiomes - Java", "common", "src", "main", "resources", "data", NAMESPACE)
BP = os.path.join(ROOT, "ExtraBiomes - Bedrock", "packs", "BP")

# Java PirateCoveStructure puts the pool one block above the water, 15 blocks up its template.
COVE_BOTTOM_Y = 63 - 15
# PirateCoveStructure's ship corner inside a cave template: anchor + 2 towards the mouth - ship pivot - 4 down.
SHIP_CORNER = (30, 11, 21)
SHIPS = ("with_mast", "with_mast_degraded")
# Vanilla rolls one of its wood palettes per ship; each baked cove gets a different one.
PALETTE_STEP = 3
SHIP_LOOT = {"supply_chest": "shipwrecksupply", "map_chest": "shipwreck", "treasure_chest": "shipwrecktreasure"}
# Bedrock has no spectral arrow.
MISSING_ITEMS = {"minecraft:spectral_arrow"}
MINECRAFT_JAR = os.path.expanduser("~/.gradle/caches/fabric-loom/26.4.1/minecraft-merged.jar")


def read(*path):
    with open(os.path.join(DATA, *path), encoding="utf-8") as f:
        return json.load(f)


def convert_templates(folder):
    out = os.path.join(BP, "structures", NAMESPACE, folder)
    os.makedirs(out, exist_ok=True)
    for source in sorted(glob.glob(os.path.join(DATA, "structure", folder, "*.nbt"))):
        name = os.path.splitext(os.path.basename(source))[0]
        save(os.path.join(out, f"{name}.mcstructure"), java2mc.convert(source))


def vanilla_shipwreck(name):
    with zipfile.ZipFile(MINECRAFT_JAR) as jar, tempfile.TemporaryDirectory() as tmp:
        return java2mc.load(jar.extract(f"data/minecraft/structure/shipwreck/{name}.nbt", tmp))


def is_water(kind):
    return kind.get("id", kind.get("Name")) == "minecraft:water"


def add_ship(cave, ship, wood):
    """Returns the cave with the ship placed over it, as vanilla places one: air and data markers left out."""
    palette = ship["palettes"][wood % len(ship["palettes"])]
    loot = {}
    for block in ship["blocks"]:
        marker = block.get("nbt", {}).get("metadata")
        if marker:
            x, y, z = block["pos"]
            loot[(x, y - 1, z)] = SHIP_LOOT[marker]
    merged = {tuple(block["pos"]): block for block in cave["blocks"]}
    drowned = []
    for block in ship["blocks"]:
        kind = palette[block["state"]]
        if kind.get("id", kind.get("Name")) in ("minecraft:air", "minecraft:structure_block"):
            continue
        position = [offset + value for offset, value in zip(SHIP_CORNER, block["pos"])]
        placed = {"pos": position, "state": len(cave["palette"]) + block["state"]}
        properties = kind.get("properties", kind.get("Properties", {}))
        replaced = merged.get(tuple(position))
        if "waterlogged" in properties and replaced and is_water(cave["palette"][replaced["state"]]):
            placed["state"] = len(cave["palette"]) + len(palette) + len(drowned)
            drowned.append({**kind, "properties": {**properties, "waterlogged": "true"}})
        table = loot.get(tuple(block["pos"]))
        if table:
            placed["nbt"] = {"id": "minecraft:chest", "LootTable": f"minecraft:chests/{table}"}
        merged[tuple(position)] = placed
    return {**cave, "palette": cave["palette"] + palette + drowned, "blocks": list(merged.values())}


def build_cove():
    out = os.path.join(BP, "structures", NAMESPACE, "pirate_cove")
    os.makedirs(out, exist_ok=True)
    ships = {name: vanilla_shipwreck(name) for name in SHIPS}
    elements = []
    caves = sorted(glob.glob(os.path.join(DATA, "structure", "pirate_cove", "*.nbt")))
    for cave_number, source in enumerate(caves):
        cave = java2mc.load(source)
        for ship_number, (ship_name, ship) in enumerate(ships.items()):
            name = f"{os.path.splitext(os.path.basename(source))[0]}_{ship_name}"
            wood = (cave_number * len(ships) + ship_number) * PALETTE_STEP
            save(os.path.join(out, f"{name}.mcstructure"), java2mc.convert_structure(add_ship(cave, ship, wood)))
            elements.append({"weight": 1, "element": {"element_type": "minecraft:single_pool_element",
                                                      "location": f"{NAMESPACE}/pirate_cove/{name}", "projection": "rigid"}})
    write_json(os.path.join(BP, "worldgen", "template_pools", "pirate_cove"), "cave", {
        "format_version": "1.26.10",
        "minecraft:template_pool": {"description": {"identifier": f"{NAMESPACE}:pirate_cove/cave"}, "elements": elements}})


def number(value):
    if isinstance(value, dict):
        assert value["type"] == "minecraft:uniform", value
        return {"min": value["min"], "max": value["max"]}
    return value


def loot_function(modifier):
    kind = modifier["type"].split(":")[1]
    if kind == "set_count":
        return {"function": "set_count", "count": number(modifier["count"])}
    if kind == "enchant_randomly":
        return {"function": "enchant_randomly"}
    if kind == "enchant_with_levels":
        return {"function": "enchant_with_levels", "levels": number(modifier["levels"])}
    if kind == "exploration_map":
        return {"function": "exploration_map", "destination": "buriedtreasure"}
    raise ValueError(f"unported loot modifier: {kind}")


def loot_entry(entry):
    weight = {"weight": entry["weight"]} if "weight" in entry else {}
    if entry["type"] == "minecraft:empty":
        return {"type": "empty", **weight}
    assert entry["type"] == "minecraft:item", entry
    converted = {"type": "item", "name": entry["name"].replace("minecraft:buried_treasure_map", "minecraft:map"), **weight}
    modifiers = entry.get("modifier", [])
    modifiers = modifiers if isinstance(modifiers, list) else [modifiers]
    # Java discards a map that found no treasure; Bedrock's exploration_map has no such case.
    functions = [loot_function(m) for m in modifiers if m["type"] != "minecraft:filtered"]
    if functions:
        converted["functions"] = functions
    return converted


def build_loot_tables():
    for name in ("pirate_village", "pirate_village_barrel", "pirate_village_captain"):
        table = read("loot_table", "chests", f"{name}.json")
        write_json(os.path.join(BP, "loot_tables", "chests"), name, {"pools": [
            {"rolls": number(pool["rolls"]),
             "entries": [loot_entry(e) for e in pool["entries"] if e.get("name") not in MISSING_ITEMS]}
            for pool in table["pools"]]})


def build_pools(structure):
    for source in sorted(glob.glob(os.path.join(DATA, "worldgen", "template_pool", structure, "*.json"))):
        name = os.path.splitext(os.path.basename(source))[0]
        pool = read("worldgen", "template_pool", structure, f"{name}.json")
        # `corner_constraint` has no Bedrock counterpart.
        elements = [{"weight": e["weight"], "element": {
            "element_type": "minecraft:single_pool_element",
            "location": e["element"]["location"].replace(":", "/"),
            "projection": e["element"]["projection"]}} for e in pool["elements"]]
        write_json(os.path.join(BP, "worldgen", "template_pools", structure), name, {
            "format_version": "1.26.10",
            "minecraft:template_pool": {"description": {"identifier": f"{NAMESPACE}:{structure}/{name}"},
                                        "elements": elements}})


def build_jigsaw(name, variant, start_pool, heightmap, start_height, adaptation, depth):
    write_json(os.path.join(BP, "worldgen", "structures"), name, {
        "format_version": "1.26.10",
        "minecraft:jigsaw": {
            "description": {"identifier": f"{NAMESPACE}:{name}"},
            "step": "surface_structures",
            "heightmap_projection": heightmap,
            "liquid_settings": "apply_waterlogging",
            "start_height": {"type": "constant", "value": {"absolute": start_height}},
            "max_depth": depth,
            "terrain_adaptation": adaptation,
            "start_pool": f"{NAMESPACE}:{start_pool}",
            "max_distance_from_center": 80,
            "biome_filters": [{"test": "has_biome_tag", "value": f"tropical_island_{variant}"}],
        }})


def build_structure_sets():
    """One set each: Java shares one, but here they spawn in different biomes."""
    java = read("worldgen", "structure_set", "pirate_village.json")
    # Rarer than Java's, as Bedrock's island covers more ground. Separation must stay under half the spacing or the set is dropped.
    placement = {**java["placement"], "spacing": 16, "separation": 7}
    for offset, name in enumerate(("pirate_village", "pirate_cove")):
        write_json(os.path.join(BP, "worldgen", "structure_sets"), name, {
            "format_version": "1.21.100",
            "minecraft:structure_set": {"description": {"identifier": f"{NAMESPACE}:{name}"},
                                        "placement": {**placement, "salt": placement["salt"] + offset},
                                        "structures": [{"structure": f"{NAMESPACE}:{name}", "weight": 1}]}})


def main():
    convert_templates("pirate_village")
    build_pools("pirate_village")
    build_cove()
    build_loot_tables()
    village = read("worldgen", "structure", "pirate_village.json")
    build_jigsaw("pirate_village", "dry", "pirate_village/start", "world_surface", 0, village["terrain_adaptation"], village["size"])
    build_jigsaw("pirate_cove", "wet", "pirate_cove/cave", "none", COVE_BOTTOM_Y, "none", 1)
    build_structure_sets()


if __name__ == "__main__":
    main()
