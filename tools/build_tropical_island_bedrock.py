"""Generate the Tropical Island worldgen for Bedrock: templates, features and feature rules.

Usage:
    python tools/build_tropical_island_bedrock.py

Shapes come from build_tropical_island.py and the frequencies mirror TropicalIslandFeatures.java.
Re-runnable: overwrites its own output.
"""
import math

import build_floating_islands as bfi
import build_tropical_island as island
from bedrock_features import NAMESPACE, FeatureWriter
from mcstructure import T_byte, T_int, T_str

BIOME_TAG = "tropical_island"
WRITER = FeatureWriter(BIOME_TAG, BIOME_TAG)
SURFACE_Y = "query.heightmap(variable.worldx, variable.worldz)"
SEA_LEVEL = 63
LOWEST_UNBROKEN_TURF = 68
LOWEST_TURF = 66
HIGHEST_BEACH = 68
NOWHERE_Y = -64
CLEARING_NOISE_LEVEL = -0.2
LAVA_COAST_NOISE_LEVEL = 0.15
LANDFORM_CLEARANCE = 7
SHORE_REACH = 5

AIR = "minecraft:air"
SOIL = ["minecraft:grass_block", "minecraft:dirt", "minecraft:moss_block"]
BEACH = ["minecraft:sand", "extrabiomes:black_sand"]
PLANTS = ["minecraft:short_grass", "minecraft:tall_grass", "minecraft:fern", "minecraft:large_fern",
          "minecraft:moss_carpet", "minecraft:short_dry_grass", "minecraft:tall_dry_grass", "minecraft:bush"]
SEA = ["minecraft:water", "minecraft:seagrass", "minecraft:kelp"]
SEA_FLOOR = ["minecraft:sand", "minecraft:sandstone", "minecraft:gravel", "minecraft:stone", "minecraft:clay",
             "minecraft:dirt", "minecraft:andesite", "minecraft:diorite", "minecraft:granite"]
PALM_LEAF_STATES = {"extrabiomes:persist": T_int(0), "extrabiomes:placed": T_byte(0), "extrabiomes:decay": T_int(0)}
JUNGLE_LEAF_STATES = {"persistent_bit": T_byte(0), "update_bit": T_byte(0)}

bfi.BLOCKS.update({
    "palm_log": ("extrabiomes:palm_log", {"minecraft:block_face": T_str("up")}),
    "palm_leaves": ("extrabiomes:palm_leaves", PALM_LEAF_STATES),
    "jungle_log": ("minecraft:jungle_log", {"pillar_axis": T_str("y")}),
    "jungle_leaves": ("minecraft:jungle_leaves", JUNGLE_LEAF_STATES),
    "driftwood_x": ("extrabiomes:stripped_palm_wood", {"minecraft:block_face": T_str("east")}),
    "driftwood_z": ("extrabiomes:stripped_palm_wood", {"minecraft:block_face": T_str("south")}),
    "sand": ("minecraft:sand", {}),
    "sandstone": ("minecraft:sandstone", {}),
    "basalt": ("minecraft:smooth_basalt", {}),
    "blackstone": ("minecraft:blackstone", {}),
    "tuff": ("minecraft:tuff", {}),
    "rough_basalt": ("minecraft:basalt", {"pillar_axis": T_str("y")}),
    "magma": ("minecraft:magma", {}),
    "lava": ("minecraft:lava", {"liquid_depth": T_int(0)}),
    "water": ("minecraft:water", {"liquid_depth": T_int(0)}),
    "air": (AIR, {}),
})


def template_feature(name, cells, allowlist):
    """Layers below y = 0 in a shape are buried or submerged."""
    buried = -min(y for _, y, _ in cells)
    WRITER.write_template(name, {(x, y + buried, z): block for (x, y, z), block in cells.items()})
    return WRITER.structure_feature(name, buried, allowlist)


def freshwater_pool(radius):
    cells = {}
    for x in range(-radius - 1, radius + 2):
        for z in range(-radius - 1, radius + 2):
            distance = math.hypot(x, z)
            if distance <= radius:
                cells[(x, -1, z)] = "water"
                cells[(x, 0, z)] = "air"
                cells[(x, -2, z)] = "water" if distance <= radius - 2 else "sandstone"
                cells.setdefault((x, -3, z), "sandstone")
            elif distance <= radius + 1:
                cells[(x, -1, z)] = cells[(x, -2, z)] = "sandstone"
    return cells


def per_column(name, feature, y, placement_pass="before_surface_pass"):
    WRITER.feature_rule(name, feature, placement_pass, 0, y, every_column=True)


def water_at(distance):
    """Molang tests for open water `distance` blocks away on each side."""
    return [f"query.above_top_solid(variable.worldx + {x}, variable.worldz + {z}) < {SEA_LEVEL}"
            for x, z in ((distance, 0), (-distance, 0), (0, distance), (0, -distance))]


def build_turf():
    """Bedrock surface builders can't follow height, so the turf is laid column by column."""
    def surface(name, block, replaceable):
        return WRITER.feature(name, "minecraft:single_block_feature", "1.17.0", {
            "places_block": block, "enforce_survivability_rules": False, "enforce_placement_rules": False,
            "may_replace": replaceable})

    grass = surface("turf_grass_feature", "minecraft:grass_block", ["minecraft:sand"])
    moss = surface("turf_moss_feature", "minecraft:moss_block", ["minecraft:grass_block"])
    black_sand = surface("black_sand_feature", "extrabiomes:black_sand", ["minecraft:sand"])
    soil = surface("turf_soil_feature", "minecraft:dirt", ["minecraft:stone", "minecraft:mossy_cobblestone", "minecraft:andesite"])
    top = f"{SURFACE_Y}-1"
    patch_noise = "query.noise(variable.worldx / 24, variable.worldz / 24)"
    lowest = f"({patch_noise} > 0 ? {LOWEST_TURF} : {LOWEST_UNBROKEN_TURF})"
    per_column("turf_grass", grass, f"({SURFACE_Y} >= {lowest} || !({near_water()})) ? {top} : {NOWHERE_Y}")
    per_column("turf_soil", soil, f"({SURFACE_Y} >= {lowest} || !({near_water()})) ? {SURFACE_Y}-2 : {NOWHERE_Y}")
    per_column("turf_moss", moss, f"{patch_noise} > 0.4 ? {top} : {NOWHERE_Y}", "surface_pass")
    streak = "query.noise(variable.worldx / 12, variable.worldz / 12) > 0.25 && math.random(0, 1) < 0.7"
    per_column("black_sand", black_sand, f"({streak} && {top} < {LOWEST_TURF}) ? {top} : {NOWHERE_Y}")


# query.heightmap counts the sea as ground, so this asks for solid ground.
DRY_GROUND = f"query.above_top_solid(variable.worldx, variable.worldz) >= {SEA_LEVEL}"


def near_water():
    return " || ".join(water_at(SHORE_REACH))


# Inland ground can be as low as a beach, so sand is told apart by the water beside it.
def on_beach():
    return f"({DRY_GROUND} && {SURFACE_Y} <= {HIGHEST_BEACH} && ({near_water()})) ? {SURFACE_Y} : {NOWHERE_Y}"


def inland():
    return f"({DRY_GROUND} && ({SURFACE_Y} > {HIGHEST_BEACH} || !({near_water()}))) ? {SURFACE_Y} : {NOWHERE_Y}"


def build_templates():
    templates = {name: cells for name, (cells, _) in island.all_templates().items()}

    volcano = WRITER.snap_feature("volcano_snap_feature", template_feature(
        "volcano", templates["volcano"], [AIR, "minecraft:water"] + SOIL + SEA_FLOOR + PLANTS), "floor")
    WRITER.feature_rule("volcano", volcano, "surface_pass", 1,
                        f"{SURFACE_Y} > {SEA_LEVEL} ? {SURFACE_Y} : {NOWHERE_Y}", scatter_chance={"numerator": 1, "denominator": 60})

    shallows_allowlist = [AIR] + SEA + SEA_FLOOR
    shallows = WRITER.any_of("shallows", [
        template_feature(name, templates[name], shallows_allowlist)
        for name in ("islet_1", "islet_2", "sea_stack_1", "sea_stack_2", "sea_stack_3", "lava_arch")])
    open_water = " && ".join(water_at(LANDFORM_CLEARANCE))
    WRITER.feature_rule("shallows", shallows, "surface_pass", 1, f"({open_water}) ? {SEA_LEVEL} : {NOWHERE_Y}", scatter_chance=50)

    lava_rocks = WRITER.any_of("lava_rock", [
        template_feature(f"lava_rock_{n}", templates[f"lava_rock_{n}"], shallows_allowlist + SOIL)
        for n in range(1, 6)])
    lava_coast = f"query.noise(variable.originx / 200, variable.originz / 200) > {LAVA_COAST_NOISE_LEVEL} ? 5 : 0"
    near, surrounded = " || ".join(water_at(SHORE_REACH)), " && ".join(water_at(SHORE_REACH))
    WRITER.feature_rule("lava_rock", lava_rocks, "surface_pass", lava_coast,
                        f"(({near}) && !({surrounded})) ? {SEA_LEVEL} : {NOWHERE_Y}")

    open_air = [AIR] + PLANTS
    palms = WRITER.any_of("coconut_palm", [
        template_feature(name, templates[name], open_air + ["extrabiomes:palm_leaves", "minecraft:jungle_leaves"])
        for name, *_ in island.PALMS])
    beach_palms = WRITER.snap_feature("beach_palm_snap_feature", palms, "floor")
    WRITER.feature_rule("beach_palms", beach_palms, "after_surface_pass", "1 + (math.random(0, 1) < 0.5)",
                        on_beach())

    grove = WRITER.feature("select_grove_feature", "minecraft:weighted_random_feature", "1.14.0", {"features": [
        [palms, 30],
        [f"{NAMESPACE}:tree/select_palm_tree_feature", 20],
        ["minecraft:jungle_tree_with_cocoa_feature", 25],
        ["minecraft:jungle_bush_feature", 25]]})
    clearing = f"query.noise(variable.originx / 80, variable.originz / 80) < {CLEARING_NOISE_LEVEL} ? 1 : 14"
    WRITER.feature_rule("grove", WRITER.snap_feature("grove_snap_feature", grove, "floor"), "after_surface_pass", clearing,
                        inland())

    driftwood = WRITER.any_of("driftwood", [
        template_feature(name, templates[name], open_air) for name in ("driftwood_1", "driftwood_2")])
    WRITER.feature_rule("driftwood", driftwood, "after_surface_pass", 1,
                        on_beach(), scatter_chance=50)

    pools = WRITER.any_of("freshwater_pool", [
        template_feature(f"freshwater_pool_{radius}", freshwater_pool(radius), [AIR] + SOIL + SEA_FLOOR + PLANTS)
        for radius in (3, 4, 5)])
    WRITER.feature_rule("freshwater_pool", WRITER.snap_feature("freshwater_pool_snap_feature", pools, "floor"), "surface_pass", 1,
                        f"{SURFACE_Y} >= {LOWEST_UNBROKEN_TURF} ? {SURFACE_Y} : {NOWHERE_Y}",
                        scatter_chance={"numerator": 1, "denominator": 12})


def build_plants():
    WRITER.plant_patch("undergrowth", [("minecraft:short_grass", 8), ("minecraft:fern", 6), ("minecraft:tall_grass", 2),
                          ("minecraft:large_fern", 3), ("minecraft:moss_carpet", 2), ("minecraft:bush", 2)], SOIL, 32, 7, 10)
    WRITER.plant_patch("flowers", [("minecraft:pink_tulip", 4), ("minecraft:red_tulip", 3), ("minecraft:orange_tulip", 3),
                      ("minecraft:blue_orchid", 2), ("minecraft:allium", 1)], SOIL, 24, 6, 2)
    WRITER.plant_patch("shrubs", [("minecraft:flowering_azalea", 3), ("minecraft:azalea", 1)], SOIL, 6, 6)
    WRITER.plant_patch("melons", [("minecraft:melon_block", 1)], SOIL, 10, 5, scatter_chance={"numerator": 1, "denominator": 8})
    WRITER.plant_patch("beach_grass", [("minecraft:short_dry_grass", 3), ("minecraft:tall_dry_grass", 1)], BEACH, 12, 5)
    WRITER.feature_rule("bamboo", "minecraft:bamboo_feature", "after_surface_pass", 24, SURFACE_Y,
                        scatter_chance={"numerator": 1, "denominator": 5})


def print_sapling_offsets():
    for seed, (name, *spec) in enumerate(island.PALMS, start=1):
        cells = island.palm(seed, *spec)
        print(f"sapling offset {name}: {min(x for x, _, _ in cells)} {min(z for _, _, z in cells)}")


def main():
    build_turf()
    build_templates()
    build_plants()
    print_sapling_offsets()


if __name__ == "__main__":
    main()
