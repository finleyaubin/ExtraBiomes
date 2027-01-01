"""Generate the Crystal Valley for Bedrock: crystal and obelisk templates, features and feature rules.

Usage:
    python tools/build_crystal_valley_bedrock.py

Bedrock has no custom feature code, so CrystalClusterFeature and CrystalShard are run here to bake fixed variants.
Frequencies mirror CrystalValleyFeatures.java. Re-runnable: overwrites its own output.
"""
import math
import os
import random

import build_floating_islands as bfi
import java2mc
from bedrock_features import NAMESPACE, FeatureWriter
from mcstructure import T_str, save

BIOME_TAG = "crystal_valley"
WRITER = FeatureWriter(BIOME_TAG, BIOME_TAG)
SURFACE_Y = "query.heightmap(variable.worldx, variable.worldz)"
OBELISK_NBT = os.path.join(os.path.dirname(__file__), "..", "ExtraBiomes - Java", "common", "src", "main", "resources",
                           "data", "extrabiomes", "structure", "crystal_valley", "obelisk.nbt")

ROOT_DEPTH = 4
TAPER_START = 0.6
MIN_RADIUS = 0.9
HALF_SQRT_3 = math.sqrt(3) / 2
LIT_ABOVE = 0.5
GLOW_CHANCE = 0.15
OBELISK_FOUNDATION_DEPTH = 4

AIR = "minecraft:air"
SOIL = ["minecraft:grass_block", "minecraft:dirt"]
ROCK = ["minecraft:stone", "minecraft:calcite", "minecraft:smooth_basalt", "minecraft:tuff", "minecraft:amethyst_block",
        "minecraft:gravel", "minecraft:clay", "minecraft:andesite", "minecraft:diorite", "minecraft:granite"]
PLANTS = ["minecraft:short_grass", "minecraft:tall_grass", "minecraft:fern", "minecraft:large_fern", "minecraft:bush",
          "minecraft:pink_petals"]
GROWABLE = [AIR, "minecraft:water"] + PLANTS + SOIL + ROCK
UP = {"minecraft:block_face": T_str("up")}
PILLAR = {"pillar_axis": T_str("y")}

bfi.BLOCKS.update({
    "amethyst": ("minecraft:amethyst_block", {}),
    "purple_glass": ("minecraft:purple_stained_glass", {}),
    "magenta_glass": ("minecraft:magenta_stained_glass", {}),
    "white_glass": ("minecraft:white_stained_glass", {}),
    "quartz": ("minecraft:quartz_block", PILLAR),
    "smooth_quartz": ("minecraft:smooth_quartz", PILLAR),
    "froglight": ("minecraft:pearlescent_froglight", PILLAR),
    "sea_lantern": ("minecraft:sea_lantern", {}),
    "bud": ("minecraft:amethyst_cluster", UP),
})

SPIRE = dict(core="amethyst", light="froglight", faces=["amethyst", "purple_glass", "magenta_glass"],
             lengths=(13, 22), radius=2.8, sides=(3, 5))
QUARTZ = dict(core="quartz", light="sea_lantern", faces=["quartz", "white_glass", "smooth_quartz"],
              lengths=(13, 22), radius=2.8, sides=(3, 5))
OUTCROP = dict(core="amethyst", light="amethyst", faces=["amethyst", "amethyst", "purple_glass"],
               lengths=(3, 6), radius=1.0, sides=(1, 3))


def dot(a, b):
    return sum(p * q for p, q in zip(a, b))


def cross(a, b):
    return (a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0])


def shard_cells(base, azimuth, lean, length, radius):
    """Yields (cell, face, depth_below_face, height_fraction) for a six-sided crystal leaning away from upright."""
    axis = (math.sin(lean) * math.cos(azimuth), math.cos(lean), math.sin(lean) * math.sin(azimuth))
    side = cross(axis, (1, 0, 0))
    norm = math.sqrt(dot(side, side))
    side = tuple(c / norm for c in side)
    front = cross(axis, side)
    root = [b - a * ROOT_DEPTH for b, a in zip(base, axis)]
    tip = [b + a * length for b, a in zip(base, axis)]
    margin = max(radius, MIN_RADIUS) / HALF_SQRT_3
    low = [math.floor(min(root[i], tip[i]) - margin) for i in (0, 1, 2)]
    high = [math.floor(max(root[i], tip[i]) + margin) for i in (0, 1, 2)]
    for x in range(low[0], high[0] + 1):
        for y in range(low[1], high[1] + 1):
            for z in range(low[2], high[2] + 1):
                offset = (x + 0.5 - base[0], y + 0.5 - base[1], z + 0.5 - base[2])
                along = dot(offset, axis)
                if along < -ROOT_DEPTH:
                    continue
                u, v = dot(offset, side), dot(offset, front)
                distances = (abs(u), abs(u / 2 + v * HALF_SQRT_3), abs(u / 2 - v * HALF_SQRT_3))
                face = max(range(3), key=lambda i: distances[i])
                taper = min(1.0, max(0.0, (along / length - TAPER_START) / (1 - TAPER_START)))
                here = max(MIN_RADIUS, radius * (1 - taper))
                distance = distances[face] if here > MIN_RADIUS else math.hypot(u, v, max(0, along - length))
                if here >= distance:
                    yield (x, y, z), face, here - distance, along / length


def cluster(seed, core, light, faces, lengths, radius, sides):
    """One tall crystal with shorter ones leaning out around its foot."""
    rng = random.Random(seed)
    foot = (0.5, 0.0, 0.5)
    length = rng.randint(*lengths)
    shards = [(foot, rng.random() * math.tau, math.radians(rng.random() * 14), length, radius)]
    count = rng.randint(*sides)
    first = rng.random() * math.tau
    for i in range(count):
        azimuth = first + (i + rng.random() * 0.5) * math.tau / count
        side_foot = (foot[0] + math.cos(azimuth) * radius, 0.0, foot[2] + math.sin(azimuth) * radius)
        shards.append((side_foot, azimuth, math.radians(rng.uniform(22, 42)), length * rng.uniform(0.3, 0.6),
                       radius * rng.uniform(0.45, 0.7)))
    cells = {}
    for shard in shards:
        highest = None
        for cell, face, depth, height in shard_cells(*shard):
            if cell in cells:
                continue
            if depth < 1:
                cells[cell] = faces[face % len(faces)]
            else:
                cells[cell] = light if height > LIT_ABOVE and rng.random() < GLOW_CHANCE else core
            if highest is None or cell[1] > highest[1]:
                highest = cell
        above = (highest[0], highest[1] + 1, highest[2])
        if cells[highest] in faces:
            cells.setdefault(above, "bud")
    return cells


def crystal_feature(name, cells):
    buried = -min(y for _, y, _ in cells)
    WRITER.write_template(name, {(x, y + buried, z): block for (x, y, z), block in cells.items()})
    return WRITER.structure_feature(name, buried, GROWABLE)


def spires(name, shape, variants, seed, chunks):
    features = [crystal_feature(f"{name}_{n}", cluster(seed + n, **shape)) for n in range(1, variants + 1)]
    snapped = WRITER.snap_feature(f"{name}_snap_feature", WRITER.any_of(name, features), "floor")
    WRITER.feature_rule(name, snapped, "surface_pass", 1, SURFACE_Y, scatter_chance={"numerator": 1, "denominator": chunks})


def build_obelisk():
    os.makedirs(WRITER.struct_dir, exist_ok=True)
    save(os.path.join(WRITER.struct_dir, "obelisk.mcstructure"), java2mc.convert(OBELISK_NBT))
    feature = WRITER.structure_feature("obelisk", OBELISK_FOUNDATION_DEPTH, GROWABLE)
    WRITER.feature_rule("obelisks", WRITER.snap_feature("obelisk_snap_feature", feature, "floor"), "surface_pass", 1,
                        SURFACE_Y, scatter_chance={"numerator": 1, "denominator": 160})


def build_trees():
    mushrooms = WRITER.select_feature("select_mushroom_feature", [
        (f"{NAMESPACE}:mushroom/huge_{colour}_mushroom", weight)
        for colour, weight in (("purple", 45), ("blue", 30), ("cyan", 15), ("white", 10))])
    blossoms = WRITER.any_of("blossom", ["minecraft:cherry_tree_feature", f"{NAMESPACE}:tree/mystic_tree"])
    for name, feature in (("mushroom_trees", mushrooms), ("blossom_trees", blossoms)):
        snapped = WRITER.snap_feature(f"{name}_snap_feature", feature, "floor")
        WRITER.feature_rule(name, snapped, "after_surface_pass", 1, SURFACE_Y, scatter_chance={"numerator": 1, "denominator": 3})


def build_plants():
    WRITER.plant_patch("flowers", [("minecraft:allium", 7), ("minecraft:azure_bluet", 4), ("minecraft:cornflower", 4),
                                   ("minecraft:lilac", 3), ("minecraft:firefly_bush", 1), ("minecraft:pink_petals", 16)],
                       SOIL, 64, 7, 4)
    WRITER.plant_patch("small_mushrooms", [(f"{NAMESPACE}:{colour}_mushroom_placed", weight) for colour, weight in
                                           (("purple", 3), ("blue", 3), ("cyan", 2), ("white", 1))], SOIL, 12, 7, 3)
    WRITER.plant_patch("undergrowth", [("minecraft:short_grass", 6), ("minecraft:fern", 3), ("minecraft:tall_grass", 2),
                                       ("minecraft:large_fern", 1), ("minecraft:bush", 1)], SOIL, 32, 7, 8)
    WRITER.plant_patch("buds", [("minecraft:amethyst_cluster", 1)], SOIL + ROCK, 8, 6, scatter_chance=30)

    water_bed = WRITER.select_feature("select_water_bed_feature", [
        (WRITER.feature(f"{name}_in_water_feature", "minecraft:single_block_feature", "1.17.0", {
            "places_block": f"minecraft:{name}", "enforce_survivability_rules": True,
            "enforce_placement_rules": True, "may_replace": ["minecraft:water"]}), weight)
        for name, weight in (("seagrass", 6), ("medium_amethyst_bud", 1), ("amethyst_cluster", 1))])
    WRITER.feature_rule("water_bed", WRITER.scatter_feature("scatter_water_bed_feature",
                        WRITER.snap_feature("water_bed_snap_feature", water_bed, "floor", underwater=True), 24, 7),
                        "after_surface_pass", 3, 62)


def main():
    spires("crystal_spire", SPIRE, 6, 100, 6)
    spires("quartz_spire", QUARTZ, 4, 200, 12)
    outcrops = [crystal_feature(f"outcrop_{n}", cluster(300 + n, **OUTCROP)) for n in range(1, 5)]
    WRITER.feature_rule("outcrops", WRITER.snap_feature("outcrop_snap_feature", WRITER.any_of("outcrop", outcrops), "floor"),
                        "surface_pass", "math.random_integer(0, 1)", SURFACE_Y)
    build_obelisk()
    build_trees()
    build_plants()


if __name__ == "__main__":
    main()
