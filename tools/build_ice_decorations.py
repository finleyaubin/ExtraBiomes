"""Generate the icicles and ice crystals in the Taiga Spikes biomes and the Glacier's caves for Bedrock.

Usage:
    python tools/build_ice_decorations.py

Ports Java's 26.4 additions (GlacierFeatures). Needs Bedrock 1.26.60, the first version with icicles and ice crystals.
Re-runnable: overwrites its own output.
"""
import os
import shutil

import build_floating_islands as bfi
from bedrock_features import FeatureWriter
from mcstructure import T_byte, T_str

FOLDER = "ice_decorations"
SURFACE_Y = "query.heightmap(variable.worldx, variable.worldz)"


def uniform(low, high):
    return {"distribution": "uniform", "extent": [low, high]}


OVERHANG_Y = uniform(62, 200)
CAVE_Y = uniform(-56, 48)
GROUND = [f"minecraft:{name}" for name in
          ("grass_block", "dirt", "podzol", "snow", "packed_ice", "blue_ice", "stone")]
OVERHANGS = ["minecraft:packed_ice", "minecraft:blue_ice"]
CAVE_FLOORS = ["minecraft:packed_ice", "minecraft:blue_ice", "minecraft:ice"]
CAVE_SURFACES = CAVE_FLOORS + ["minecraft:stone", "minecraft:deepslate"]

WRITER = FeatureWriter(FOLDER, None, snap_range=12)


def thicknesses(height):
    """Base to tip."""
    if height == 1:
        return ["tip"]
    if height == 2:
        return ["frustum", "tip"]
    return ["base"] + ["middle"] * (height - 3) + ["frustum", "tip"]


def attached_block(name, block, face, surfaces):
    return WRITER.feature(name, "minecraft:single_block_feature", "1.17.0", {
        "places_block": block,
        "enforce_survivability_rules": False,
        "enforce_placement_rules": False,
        "may_replace": ["minecraft:air"],
        "may_attach_to": {face: surfaces},
    })


def icicle(name, height, hanging, surfaces):
    layers = thicknesses(height)
    # The block against the support is placed first, so the rest only generates if that one fits.
    anchor = attached_block(f"{name}_anchor", {
        "name": "minecraft:icicle",
        "states": {"attached_bit": False, "dripstone_thickness": layers[0], "hanging": hanging},
    }, "top" if hanging else "bottom", surfaces)
    cells = {}
    for i, thickness in enumerate(layers):
        key = f"icicle_{thickness}_{'down' if hanging else 'up'}"
        bfi.BLOCKS[key] = ("minecraft:icicle", {
            "attached_bit": T_byte(0), "dripstone_thickness": T_str(thickness), "hanging": T_byte(hanging)})
        cells[(0, height - 1 - i if hanging else i, 0)] = key
    WRITER.write_template(name, cells)
    body = {
        "structure_name": f"extrabiomes:{FOLDER}/{name}",
        "facing_direction": "south",
        "constraints": {"block_intersection": {"block_allowlist": ["minecraft:air", "minecraft:icicle"]}},
    }
    column = WRITER.feature(f"{name}_feature", "minecraft:structure_template_feature", "1.26.20", body)
    if hanging and height > 1:
        # Templates grow upwards from their origin, so a hanging one starts below the ceiling.
        column = WRITER.feature(f"{name}_offset", "minecraft:scatter_feature", "1.14.0", {
            "places_feature": column, "iterations": 1, "x": 0, "y": 1 - height, "z": 0})
    return WRITER.feature(f"{name}_attached", "minecraft:aggregate_feature", "1.14.0",
                          {"early_out": "first_failure", "features": [anchor, column]})


def icicles(prefix, heights, hanging, surfaces):
    variants = [(icicle(f"{prefix}_{h}", h, hanging, surfaces), 1) for h in heights]
    return WRITER.select_feature(f"select_{prefix}", variants)


def crystal(name, surfaces):
    return attached_block(name, {"name": "minecraft:ice_crystal", "states": {"minecraft:block_face": "up"}},
                          "bottom", surfaces)


def rule(biome_tag, name, places, iterations, y):
    WRITER.biome_tag = biome_tag
    WRITER.feature_rule(name, places, "final_pass", iterations, y)


if __name__ == "__main__":
    for directory in (WRITER.struct_dir, WRITER.feature_dir, WRITER.rule_dir):
        shutil.rmtree(directory, ignore_errors=True)
        os.makedirs(directory)

    standing = icicles("standing_icicle", range(1, 6), False, GROUND)
    hanging = WRITER.snap_feature("hanging_icicle_snap", icicle("overhang_icicle", 1, True, OVERHANGS), "ceiling")
    surface_crystal = crystal("surface_ice_crystal", GROUND)
    for tag in ("taiga_spikes", "shattered_taiga_spikes"):
        rule(tag, "standing_icicles", standing, 2, SURFACE_Y)
        rule(tag, "ice_crystals", surface_crystal, 8, SURFACE_Y)
        rule(tag, "hanging_icicles", hanging, 200, OVERHANG_Y)

    cave_crystal = WRITER.snap_feature("cave_ice_crystal_snap", crystal("cave_ice_crystal", CAVE_FLOORS), "floor")
    cave_floor = WRITER.snap_feature(
        "cave_standing_icicle_snap", icicles("cave_standing_icicle", range(1, 5), False, CAVE_SURFACES), "floor")
    cave_ceiling = WRITER.snap_feature(
        "cave_hanging_icicle_snap", icicles("cave_hanging_icicle", range(1, 6), True, CAVE_SURFACES), "ceiling")
    rule("glacier", "ice_crystals", cave_crystal, 112, CAVE_Y)
    rule("glacier", "standing_icicles", cave_floor, 48, CAVE_Y)
    rule("glacier", "hanging_icicles", cave_ceiling, 96, CAVE_Y)
    print("done")
