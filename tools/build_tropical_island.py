"""Generate the Tropical Island templates: coconut palms, driftwood, sea stacks, sand islets, lava rock and the volcano.

Usage:
    python tools/build_tropical_island.py

Shapes are built from edition-neutral block names, so a Bedrock port only needs its own BLOCKS table and writer.
Every template of a kind is padded to one size with its origin block at a fixed cell; keep those anchors in sync
with TropicalIslandFeatures.java. Re-runnable: overwrites its own output.
"""
import math
import os
from collections import deque

import nbt_edit as nbt
from nbt_edit import TAG_COMPOUND, TAG_DOUBLE, TAG_INT, TAG_LIST, TAG_STRING, Tag

HERE = os.path.dirname(os.path.abspath(__file__))
STRUCTURES = os.path.join(HERE, "..", "ExtraBiomes - Java", "common", "src", "main", "resources", "data", "extrabiomes", "structure")
OUT_DIR = os.path.join(STRUCTURES, "tropical_island")
DATA_VERSION_SOURCE = os.path.join(STRUCTURES, "palm", "palm_tree_1.nbt")

MAX_LEAF_DISTANCE = 6
PALM_ANCHOR = (10, 0, 10)
SHALLOWS_ANCHOR = (14, 9, 14)
VOLCANO_ANCHOR = (15, 7, 15)

LOGS = {"palm_log", "jungle_log"}
LEAVES = {"palm_leaves", "jungle_leaves"}
BLOCKS = {
    "palm_log": ("extrabiomes:palm_log", {"axis": "y"}),
    "palm_leaves": ("extrabiomes:palm_leaves", {"persistent": "false", "waterlogged": "false"}),
    "jungle_log": ("minecraft:jungle_log", {"axis": "y"}),
    "jungle_leaves": ("minecraft:jungle_leaves", {"persistent": "false", "waterlogged": "false"}),
    "driftwood_x": ("extrabiomes:stripped_palm_wood", {"axis": "x"}),
    "driftwood_z": ("extrabiomes:stripped_palm_wood", {"axis": "z"}),
    "sand": ("minecraft:sand", {}),
    "sandstone": ("minecraft:sandstone", {}),
    "grass": ("minecraft:grass_block", {"snowy": "false"}),
    "dirt": ("minecraft:dirt", {}),
    "stone": ("minecraft:stone", {}),
    "andesite": ("minecraft:andesite", {}),
    "mossy_cobble": ("minecraft:mossy_cobblestone", {}),
    "moss": ("minecraft:moss_block", {}),
    "basalt": ("minecraft:smooth_basalt", {}),
    "blackstone": ("minecraft:blackstone", {}),
    "tuff": ("minecraft:tuff", {}),
    "rough_basalt": ("minecraft:basalt", {"axis": "y"}),
    "magma": ("minecraft:magma_block", {}),
    "lava": ("minecraft:lava", {"level": "0"}),
    "air": ("minecraft:air", {}),
}

# name, height, how far the crown leans out from the foot, sideways drift, fronds' longest reach
PALMS = [
    ("coconut_palm_1", 9, 3, 1, 4),
    ("coconut_palm_2", 11, 4, -1, 4),
    ("coconut_palm_3", 13, 5, 2, 4),
    ("coconut_palm_4", 14, 2, 0, 4),
    ("coconut_palm_5", 6, 2, 1, 3),
]
FACES = [(1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1)]
SIDES = [(1, 0), (0, 1), (-1, 0), (0, -1)]


def rand(*key):
    n = 2166136261
    for value in key:
        n = ((n ^ (value & 0xFFFFFFFF)) * 16777619) & 0xFFFFFFFF
        n ^= n >> 13
    return ((n * 1274126177) & 0xFFFFFFFF) / 2 ** 32


def outline(seed, angle):
    return 1 + sum(a * math.sin(k * angle + rand(seed, k) * math.tau) for k, a in ((2, 0.13), (3, 0.09), (5, 0.05)))


def smooth_noise(seed, x, y, z, scale):
    fx, fy, fz = x / scale, y / scale, z / scale
    ix, iy, iz = math.floor(fx), math.floor(fy), math.floor(fz)
    total = 0
    for dx in (0, 1):
        for dy in (0, 1):
            for dz in (0, 1):
                weight = (1 - abs(fx - ix - dx)) * (1 - abs(fy - iy - dy)) * (1 - abs(fz - iz - dz))
                total += weight * rand(seed, ix + dx, iy + dy, iz + dz)
    return total


def straight_frond(dx, dz, reach):
    """Rises off the crown, arches over and hangs at the tip."""
    arch = [(step * dx, 1, step * dz) for step in range(1, reach)]
    return arch + [((reach - 1) * dx, 0, (reach - 1) * dz), (reach * dx, 0, reach * dz), (reach * dx, -1, reach * dz)]


def diagonal_frond(dx, dz, along_x):
    first, second = ((dx, 0), (0, dz)) if along_x else ((0, dz), (dx, 0))
    x, z = 0, 0
    cells = []
    for step_x, step_z in (first, second, first, second):
        x, z = x + step_x, z + step_z
        cells.append((x, 0, z))
    return cells + [(x, -1, z), (x, -2, z)]


def palm(seed, height, lean, drift, reach):
    cells = {}
    for y in range(height):
        bend = (y / (height - 1)) ** 1.7
        crown = (round(lean * bend), y, round(drift * bend))
        cells[crown] = "palm_log"
    cx, cy, cz = crown
    fronds = [cell for dx, dz in SIDES for cell in straight_frond(dx, dz, reach)]
    for i, (dx, dz) in enumerate([(1, 1), (-1, 1), (-1, -1), (1, -1)]):
        fronds += diagonal_frond(dx, dz, rand(seed, i) < 0.5)
    # The trunk runs up into the crown, or the frond tips would be too far from a log and decay.
    cells[(cx, cy + 1, cz)] = "palm_log"
    fronds.append((0, 2, 0))
    for dx, dy, dz in fronds:
        cells.setdefault((cx + dx, cy + dy, cz + dz), "palm_leaves")
    return cells


def driftwood(length, branch_at):
    cells = {(x, 0, 0): "driftwood_x" for x in range(length)}
    cells[(branch_at, 0, 1)] = "driftwood_z"
    return cells


def is_buried(solid, x, y, z):
    return all((x + dx, y + dy, z + dz) in solid for dx, dy, dz in FACES)


def round_column(seed, radius_at, low, high):
    """Cells of a lumpy column whose radius varies with height."""
    solid = set()
    for y in range(low, high):
        radius = radius_at(y)
        span = math.ceil(radius * 1.3)
        for x in range(-span, span + 1):
            for z in range(-span, span + 1):
                if math.hypot(x, z) <= radius * outline(seed, math.atan2(z, x)):
                    solid.add((x, y, z))
    return solid


def islet(seed, radius, palm_spec):
    """A sand bank breaking the surface: y = 0 is the first layer above the sea."""
    depth = SHALLOWS_ANCHOR[1]
    dome = [radius, radius * 0.72, radius * 0.42]
    solid = round_column(seed, lambda y: dome[y] if y >= 0 else min(radius + 0.55 * -y, 10.5), -depth, len(dome))
    cells = {}
    for x, y, z in solid:
        buried = is_buried(solid, x, y, z) or y == -depth
        cells[(x, y, z)] = "sandstone" if buried else "sand"
    top = len(dome) - 1
    for x, y, z in solid:
        if y == top:
            cells[(x, y, z)] = "grass"
            cells[(x, y - 1, z)] = "dirt"
    add_plant(cells, palm(seed, *palm_spec), 0, top + 1, 0)
    return cells


def sea_stack(seed, radius, height, palm_spec=None):
    """A karst tower: undercut at the waterline, bulging above it, with a green top."""
    depth = SHALLOWS_ANCHOR[1]

    def radius_at(y):
        if y < 0:
            return radius * 0.8 + 0.45 * -y
        t = y / height
        return radius * (0.72 + 0.5 * math.sin(min(1.0, t * 1.25) * math.pi * 0.62)) * (1 - 0.35 * t ** 3)

    solid = round_column(seed, radius_at, -depth, height)
    cells = {}
    for x, y, z in solid:
        open_above = (x, y + 1, z) not in solid
        shade = smooth_noise(seed + 9, x, y, z, 3)
        if y >= 1 and open_above:
            cells[(x, y, z)] = "grass"
        elif y >= 1 and (x, y + 2, z) not in solid:
            cells[(x, y, z)] = "dirt"
        else:
            cells[(x, y, z)] = "mossy_cobble" if shade > 0.62 else "andesite" if shade < 0.36 else "stone"
    add_bushes(cells, solid, seed, height)
    if palm_spec:
        add_plant(cells, palm(seed, *palm_spec), 0, height, 0)
    return cells


def add_bushes(cells, solid, seed, height):
    """Shrubs around the rim of the top, spilling over the edge."""
    for i in range(3):
        angle = (i + rand(seed, 40 + i)) * math.tau / 3
        distance = 0
        while (round(math.cos(angle) * (distance + 1)), height - 1, round(math.sin(angle) * (distance + 1))) in solid:
            distance += 1
        x, z = round(math.cos(angle) * distance), round(math.sin(angle) * distance)
        if (x, z) == (0, 0):
            continue
        bush = {(0, 0, 0): "jungle_log", (0, 1, 0): "jungle_leaves"}
        for dx, dz in SIDES:
            bush[(dx, 0, dz)] = "jungle_leaves"
            if rand(seed, i, dx, dz) < 0.6:
                bush[(dx, -1, dz)] = "jungle_leaves"
        add_plant(cells, bush, x, height, z)


def add_plant(cells, plant, x, y, z):
    for (px, py, pz), block in plant.items():
        cells.setdefault((x + px, y + py, z + pz), block)


def lava_shelf(seed, half_length, half_width, crags):
    """A bench of lava at the waterline with a few crags on it, each sloping up to a steep face. crags: (x, z, radius, height)."""
    depth = SHALLOWS_ANCHOR[1]
    heights = {}
    for x in range(-SHALLOWS_ANCHOR[0], SHALLOWS_ANCHOR[0] + 1):
        for z in range(-SHALLOWS_ANCHOR[2], SHALLOWS_ANCHOR[2] + 1):
            from_middle = math.hypot(x / half_length, z / half_width) / outline(seed, math.atan2(z / half_width, x / half_length))
            height = 0.8 if from_middle < 0.8 else -0.5 if from_middle < 1 else -0.5 - 12 * (from_middle - 1)
            for i, (crag_x, crag_z, radius, crag_height) in enumerate(crags):
                angle = math.atan2(z - crag_z, x - crag_x)
                from_crag = math.hypot(x - crag_x, z - crag_z) / (radius * outline(seed + 10 + i, angle))
                if from_crag < 1:
                    towards_face = math.cos(angle - rand(seed, 53, i) * math.tau) * from_crag
                    height = max(height, crag_height * (0.8 + 0.45 * towards_face) * (1 - from_crag ** 5))
            heights[x, z] = math.floor(height + 1.6 * (smooth_noise(seed + 1, x, 0, z, 5) - 0.5))
    return {(x, y, z): lava_rock_block(seed, x, y, z)
            for (x, z), height in without_stray_columns(heights).items() for y in range(-depth, height + 1)}


def without_stray_columns(heights):
    """Lone pillars and pits read as noise, so each column joins the middle height of its neighbourhood."""
    def middle(x, z):
        around = sorted(heights[x + dx, z + dz] for dx in (-1, 0, 1) for dz in (-1, 0, 1) if (x + dx, z + dz) in heights)
        return around[len(around) // 2]
    return {(x, z): middle(x, z) for x, z in heights}


def lava_rock_block(seed, x, y, z):
    return "rough_basalt" if smooth_noise(seed + 3, x, y, z, 6) > 0.58 else "basalt"


def lava_arch(seed, half_span, height, thickness):
    """Two lava legs standing in the shallows, joined by a bridge the sea has worn through beneath."""
    depth = SHALLOWS_ANCHOR[1]
    cells = {}
    for x in range(-SHALLOWS_ANCHOR[0], SHALLOWS_ANCHOR[0] + 1):
        for y in range(-depth, height + math.ceil(thickness) + 3):
            for z in range(-SHALLOWS_ANCHOR[2], SHALLOWS_ANCHOR[2] + 1):
                along = math.hypot(x / half_span, max(0, y) / height)
                off_ring = math.hypot((along - 1) * (half_span + height) / 2, z * 0.9)
                footing = 0.35 * max(0, 3 - y)
                if off_ring + 1.6 * (smooth_noise(seed, x, y, z, 4) - 0.5) <= thickness + footing:
                    cells[(x, y, z)] = lava_rock_block(seed, x, y, z)
    return cells


def volcano(seed, base_radius, height, crater_radius, crater_depth):
    depth = VOLCANO_ANCHOR[1]

    def radius_at(y):
        if y < 0:
            return base_radius + 0.15 * -y
        return crater_radius + 1.6 + (base_radius - crater_radius - 1.6) * (1 - y / (height - 1)) ** 1.35

    solid = round_column(seed, radius_at, -depth, height)
    lava_level = height - 1 - crater_depth
    cells = {}
    for x, y, z in solid:
        from_axis = math.hypot(x, z)
        if y > lava_level and from_axis <= crater_radius + 0.35 * (y - height + 1):
            cells[(x, y, z)] = "air"
        elif y == lava_level and from_axis <= crater_radius - 1.6:
            cells[(x, y, z)] = "lava"
        else:
            cells[(x, y, z)] = volcanic_rock(seed, x, y, z, height)
    return cells


def volcanic_rock(seed, x, y, z, height):
    shade = smooth_noise(seed + 3, x, y, z, 3.5)
    climb = max(0, y) / height
    if climb < 0.45 and smooth_noise(seed + 5, x, y, z, 4) > 0.5 + climb:
        return "moss"
    if climb > 0.7 and rand(seed, x, y, z) < 0.1:
        return "magma"
    return "tuff" if shade < 0.38 else "blackstone" if shade > 0.58 else "basalt"


def leaf_distances(cells):
    distances = {}
    queue = deque((cell, 0) for cell, block in cells.items() if block in LOGS)
    while queue:
        (x, y, z), distance = queue.popleft()
        for dx, dy, dz in FACES:
            beside = (x + dx, y + dy, z + dz)
            if cells.get(beside) in LEAVES and beside not in distances:
                distances[beside] = distance + 1
                queue.append((beside, distance + 1))
    return distances


def java_state(block, distance):
    name, properties = BLOCKS[block]
    if distance is not None:
        properties = {**properties, "distance": str(distance)}
    entries = [("Name", Tag(TAG_STRING, name))]
    if properties:
        entries.append(("Properties", Tag(TAG_COMPOUND, [(k, Tag(TAG_STRING, v)) for k, v in sorted(properties.items())])))
    return Tag(TAG_COMPOUND, entries)


def int_list(values):
    return Tag(TAG_LIST, (TAG_INT, [Tag(TAG_INT, v) for v in values]))


def write_java(name, cells, anchor=None, out_dir=OUT_DIR, state=java_state, block_nbt=None, entities=(), data_version=None):
    block_nbt = block_nbt or {}
    if anchor is None:
        anchor = tuple(-min(cell[axis] for cell in cells) for axis in range(3))
        size = tuple(max(cell[axis] for cell in cells) + anchor[axis] + 1 for axis in range(3))
    else:
        size = (2 * anchor[0] + 1, max(y for _, y, _ in cells) + anchor[1] + 1, 2 * anchor[2] + 1)
    distances = leaf_distances(cells)
    palette, blocks = {}, []
    for cell, block in sorted(cells.items(), key=lambda item: (item[0][1], item[0][2], item[0][0])):
        position = [cell[axis] + anchor[axis] for axis in range(3)]
        assert all(0 <= position[axis] < size[axis] for axis in range(3)), f"{name}: {cell} is outside the template"
        if block in LEAVES:
            assert distances.get(cell, 99) <= MAX_LEAF_DISTANCE, f"{name}: leaves at {cell} would decay"
        index = palette.setdefault((block, distances.get(cell)), len(palette))
        entry = [("pos", int_list(position)), ("state", Tag(TAG_INT, index))]
        if cell in block_nbt:
            entry.append(("nbt", block_nbt[cell]))
        blocks.append(Tag(TAG_COMPOUND, entry))
    placed_entities = []
    for cell, entity in entities:
        position = [cell[axis] + anchor[axis] for axis in range(3)]
        centre = [Tag(TAG_DOUBLE, position[0] + 0.5), Tag(TAG_DOUBLE, position[1]), Tag(TAG_DOUBLE, position[2] + 0.5)]
        placed_entities.append(Tag(TAG_COMPOUND, [("pos", Tag(TAG_LIST, (TAG_DOUBLE, centre))), ("blockPos", int_list(position)), ("nbt", entity)]))
    if data_version is None:
        _, reference = nbt.load(DATA_VERSION_SOURCE)
        data_version = nbt.compound_get(reference, "DataVersion").value
    root = Tag(TAG_COMPOUND, [
        ("size", int_list(size)),
        ("entities", Tag(TAG_LIST, (TAG_COMPOUND, placed_entities))),
        ("blocks", Tag(TAG_LIST, (TAG_COMPOUND, blocks))),
        ("palette", Tag(TAG_LIST, (TAG_COMPOUND, [state(*key) for key in palette]))),
        ("DataVersion", Tag(TAG_INT, data_version)),
    ])
    os.makedirs(out_dir, exist_ok=True)
    nbt.save(os.path.join(out_dir, f"{name}.nbt"), "", root)
    print(f"{name}: size {size}, {len(blocks)} blocks")


def all_templates():
    """name -> (cells, anchor)"""
    templates = {name: (palm(seed, *spec), PALM_ANCHOR) for seed, (name, *spec) in enumerate(PALMS, start=1)}
    templates["driftwood_1"] = (driftwood(5, 3), None)
    templates["driftwood_2"] = (driftwood(3, 1), None)
    templates["islet_1"] = (islet(21, 5.5, (8, 3, 1, 4)), SHALLOWS_ANCHOR)
    templates["islet_2"] = (islet(22, 7.0, (10, 4, -1, 4)), SHALLOWS_ANCHOR)
    templates["sea_stack_1"] = (sea_stack(31, 4.0, 11), SHALLOWS_ANCHOR)
    templates["sea_stack_2"] = (sea_stack(32, 5.0, 16, (7, 2, 1, 3)), SHALLOWS_ANCHOR)
    templates["sea_stack_3"] = (sea_stack(33, 3.2, 8), SHALLOWS_ANCHOR)
    lava_shelves = [
        (11, 7, [(-5, 0, 4.5, 6), (2, 2, 3.5, 4)]),
        (9, 6, [(0, -1, 5, 8)]),
        (12, 6, [(-7, 1, 3, 3), (0, -1, 4, 5), (6, 1, 3.5, 4)]),
        (8, 7, [(3, 1, 3.5, 4)]),
        (12, 8, [(-4, -1, 5, 7), (4, 1, 5, 9)]),
    ]
    for i, spec in enumerate(lava_shelves, start=1):
        templates[f"lava_rock_{i}"] = (lava_shelf(60 + i, *spec), SHALLOWS_ANCHOR)
    templates["lava_arch"] = (lava_arch(71, 7, 8, 2.3), SHALLOWS_ANCHOR)
    templates["volcano"] = (volcano(41, 12.0, 22, 4.0, 4), VOLCANO_ANCHOR)
    return templates


if __name__ == "__main__":
    for template_name, (template_cells, template_anchor) in all_templates().items():
        write_java(template_name, template_cells, template_anchor)
