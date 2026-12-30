"""Generate the pirate cove caves: a rocky headland with a flooded cavern, open to the sea and to the sky.

Usage:
    python tools/build_pirate_cove.py

The mouth faces south (+z) and y = 0 is the first layer above the sea. The game adds the shipwreck itself, so keep
ANCHOR and the pool in sync with PirateCoveStructure.java. Re-runnable: overwrites its own output.
"""
import math
import multiprocessing
import os

from build_tropical_island import FACES, SIDES, STRUCTURES, outline, rand, smooth_noise, write_java
from nbt_edit import TAG_COMPOUND, TAG_STRING, Tag

OUT_DIR = os.path.join(STRUCTURES, "pirate_cove")
SEEDS = {"cave_1": 51, "cave_2": 52, "cave_3": 53}

ANCHOR = (34, 15, 34)
REACH = ANCHOR[0]
OUTER_HEIGHT = 40
# How high the headland stands at each distance from the middle: a broken plateau, a cliff, then shoulders sloping into the sea.
PROFILE = [(0, 32), (15, 30), (20, 25), (23, 13), (27, 6), (31, 0), (37, -13)]
LANDWARD_PROFILE = [(0, 32), (15, 30), (20, 25), (25, 17), (30, 9), (37, 0)]
LEDGE_HEIGHT = 6
# Below this the island itself may stand against the cliff.
LOWEST_OUTER_VINE = 9
SHELL = 4
CAVE_RADIUS, CAVE_HEIGHT = 17.5, 22
POOL_HALF_WIDTH, POOL_HALF_LENGTH, POOL_DEPTH = 10.5, 17.5, 6
MOUTH_HALF_WIDTH, MOUTH_HEIGHT = 10, 15
SKYLIGHT_CENTRE_Z, SKYLIGHT_HALF_WIDTH, SKYLIGHT_HALF_LENGTH = -3, 8, 10
WATERFALL_ANGLES = (-150, -115, -90, -60, -25)
HOARD = (-13, 5)

AIR, WATER = "air", "water"
ROCK = {"stone", "andesite", "mossy_cobblestone", "moss_block", "grass_block", "dirt", "sand", "gravel", "tuff", "cobblestone"}


def is_open(cells, cell):
    return cells.get(cell) == AIR


def height_at(profile, distance):
    for (near, high), (far, low) in zip(profile, profile[1:]):
        if distance <= far:
            return high + (low - high) * (distance - near) / (far - near)
    return profile[-1][1]


def surface_height(seed, x, z):
    broad, fine = smooth_noise(seed + 11, x, 0, z, 11) - 0.5, smooth_noise(seed + 12, x, 0, z, 5) - 0.5
    distance = max(0, math.hypot(x, z) + 9 * broad + 5 * fine)
    landward = min(1, max(0, -z - 0.6 * abs(x)) / 18)
    height = landward * height_at(LANDWARD_PROFILE, distance) + (1 - landward) * height_at(PROFILE, distance)
    if height > 8:
        tall_side = rand(seed, 14) * math.tau
        tilt = 0.3 * (x * math.cos(tall_side) + z * math.sin(tall_side)) / 20
        height = 8 + (height - 8) * (0.55 + 0.85 * smooth_noise(seed + 13, x, 0, z, 8) + tilt)
    if height > 2:
        ledge = LEDGE_HEIGHT * round((height + 4 * fine) / LEDGE_HEIGHT) + 2 * fine
        height += 0.65 * (ledge - height)
    from_edge = REACH - max(abs(x), abs(z))
    sunk = 2.4 * from_edge - ANCHOR[1] * (1 - landward) + 4 * fine
    return min(max(height, rock_beside_mouth(seed, x, z) + 3 * fine), sunk)


def rock_beside_mouth(seed, x, z):
    """Weathered stumps standing in the sea to either side of the entrance."""
    tallest = -ANCHOR[1]
    for i, side in enumerate((-1, 1)):
        centre = side * (15 + 5 * rand(seed, 20 + i)), 26 + 2 * rand(seed, 22 + i)
        height, radius = 5 + 7 * rand(seed, 24 + i), 2.2 + 1.5 * rand(seed, 26 + i)
        from_rock = math.dist((x, z), centre) / radius
        tallest = max(tallest, height * (1.25 - from_rock ** 3) if from_rock < 1.6 else tallest)
    return tallest


def headland(seed):
    """Never thinner than SHELL around the cavern, and under water or ground before it reaches the template's edge."""
    solid = set()
    for x in range(-REACH, REACH + 1):
        for z in range(-REACH, REACH + 1):
            height = surface_height(seed, x, z)
            for y in range(-ANCHOR[1], OUTER_HEIGHT):
                near_surface = y > 1 and abs(y - height) <= 2
                ragged = 4 * (smooth_noise(seed + 1, x, y, z, 3) - 0.5) if near_surface else 0
                if y <= height + ragged or in_shell(x, y, z):
                    solid.add((x, y, z))
    return solid


def in_shell(x, y, z):
    if y < 0:
        return math.hypot(x, z) <= CAVE_RADIUS + SHELL
    return math.hypot(x / (CAVE_RADIUS + SHELL), z / (CAVE_RADIUS + SHELL), y / (CAVE_HEIGHT + SHELL)) < 1


def in_cavern(seed, x, y, z):
    ragged = 0.35 * (smooth_noise(seed + 2, x, y, z, 4) - 0.5)
    if math.hypot(x / CAVE_RADIUS, z / CAVE_RADIUS, y / CAVE_HEIGHT) + ragged < 1:
        return True
    if z > 0 and math.hypot(x / MOUTH_HALF_WIDTH, y / MOUTH_HEIGHT) + ragged < 1:
        return True
    widening = 1 + 0.02 * (y - CAVE_HEIGHT)
    return y > 10 and math.hypot(x / SKYLIGHT_HALF_WIDTH, (z - SKYLIGHT_CENTRE_Z) / SKYLIGHT_HALF_LENGTH) + ragged < widening


def seabed(seed, x, z):
    """Height of the top block of the cavern floor: deep under the ship, rising to a beach along the walls."""
    along = 0 if z > 0 else z / POOL_HALF_LENGTH
    inward = 1 - math.hypot(x / POOL_HALF_WIDTH, along)
    bumps = smooth_noise(seed + 4, x, 0, z, 4)
    if inward > 0:
        return -2 - round(min(1, 1.8 * inward) * (POOL_DEPTH - 1))
    return -1 + (1 if -inward + 0.3 * bumps > 0.42 else 0)


def rock(seed, x, y, z):
    shade = smooth_noise(seed + 9, x, y, z, 3)
    return "mossy_cobblestone" if shade > 0.62 else "andesite" if shade < 0.34 else "stone"


def beach(seed, x, z):
    return "gravel" if smooth_noise(seed + 6, x, 0, z, 3) > 0.52 else "sand"


def carve(seed, solid):
    cells = {cell: rock(seed, *cell) for cell in solid}
    for x in range(-REACH, REACH + 1):
        for z in range(-REACH, REACH + 1):
            floor = seabed(seed, x, z)
            inside = in_cavern(seed, x, 0, z)
            for y in range(-ANCHOR[1], OUTER_HEIGHT):
                if y < 0 and inside or y >= 0 and in_cavern(seed, x, y, z):
                    outside = (x, y, z) not in solid
                    if y > floor and not (outside and y > MOUTH_HEIGHT):
                        cells[x, y, z] = AIR if y >= 0 else WATER
                    elif not outside and y > floor - 3 and y <= floor:
                        cells[x, y, z] = beach(seed, x, z) if y > floor - 2 else "stone"
    drop_floating_rock(cells)
    return cells


def drop_floating_rock(cells):
    grounded = [cell for cell in cells if cell[1] == -ANCHOR[1]]
    seen = set(grounded)
    while grounded:
        x, y, z = grounded.pop()
        for dx, dy, dz in FACES:
            beside = (x + dx, y + dy, z + dz)
            if cells.get(beside) in ROCK and beside not in seen:
                seen.add(beside)
                grounded.append(beside)
    for cell, block in cells.items():
        if block in ROCK and cell not in seen:
            cells[cell] = AIR if cell[1] >= 0 else WATER


def is_bare_rock(cells, cell):
    return cells.get(cell) in ("stone", "andesite", "mossy_cobblestone")


def grow_turf(seed, cells, solid):
    """Turf and moss outside, and moss where the cavern walls catch the light."""
    for (x, y, z), block in list(cells.items()):
        if not is_bare_rock(cells, (x, y, z)):
            continue
        above = (x, y + 1, z)
        if above not in solid and above not in cells:
            cover_ledge(seed, cells, solid, x, y, z)
        elif y >= 1 and any(is_open(cells, (x + dx, y + dy, z + dz)) for dx, dy, dz in FACES):
            if smooth_noise(seed + 7, x, y, z, 4) > (0.42 if is_open(cells, above) else 0.6):
                cells[x, y, z] = "moss_block"
        elif any((x + dx, y, z + dz) not in cells for dx, dz in SIDES):
            cells[x, y, z] = weathered_cliff(seed, x, y, z)


def cover_ledge(seed, cells, solid, x, y, z):
    """Grass only shows its dirt sides at an edge, so edges get moss instead."""
    level = sum((x + dx, y, z + dz) in solid and (x + dx, y + 1, z + dz) not in solid for dx, dz in SIDES)
    walled = sum((x + dx, y, z + dz) in solid for dx, dz in SIDES)
    if y <= 1:
        cells[x, y, z] = beach(seed, x, z) if y < 1 or level >= 3 else "mossy_cobblestone"
    elif walled == 4:
        cells[x, y, z] = "grass_block" if level >= 2 else "moss_block"
        if is_bare_rock(cells, (x, y - 1, z)):
            cells[x, y - 1, z] = "dirt"
    elif level >= 1 and smooth_noise(seed + 14, x, y, z, 4) > 0.36:
        cells[x, y, z] = "moss_block"


def weathered_cliff(seed, x, y, z):
    streak = smooth_noise(seed + 15, x, y * 0.35, z, 3)
    if y > 2 and streak > 0.72:
        return "moss_block"
    return "mossy_cobblestone" if streak > 0.54 else "cobblestone" if streak < 0.24 else "tuff" if streak < 0.36 else rock(seed, x, y, z)


def open_sides(cells, x, y, z):
    return [(x + dx, y, z + dz) for dx, dz in SIDES if is_open(cells, (x + dx, y, z + dz))]


def pour_waterfalls(seed, cells):
    """Springs in the wall that already look settled, so they don't change once the game starts them flowing."""
    poured = set()
    for i, degrees in enumerate(WATERFALL_ANGLES):
        height = 12 + round(4 * rand(seed, 60 + i))
        width = 3 + round(3 * rand(seed, 70 + i))
        poured |= pour_waterfall(cells, math.radians(degrees + 16 * (rand(seed, 80 + i) - 0.5)), height, width)
    return poured


def pour_waterfall(cells, angle, height, width):
    across = (-math.sin(angle), math.cos(angle))
    poured = set()
    for step in range(width * 2):
        offset = (step - width + 0.5) / 2
        spring = next((spring for y in range(height, 7, -1) if (spring := find_spring(cells, angle, across, offset, y))), None)
        if spring is None:
            continue
        cells[spring] = WATER
        for lip in open_sides(cells, *spring):
            for cell in column_to_pool(cells, *lip):
                cells[cell] = "falling_water"
                poured.add(cell)
            cells[lip] = "flowing_water"
    return poured


def find_spring(cells, angle, across, offset, y):
    distance = 0
    while distance < REACH:
        x, z = (round(math.cos(angle) * distance + across[0] * offset), round(math.sin(angle) * distance + across[1] * offset))
        if cells.get((x, y, z)) in ROCK:
            held = all(cells.get(beside) in ROCK | {WATER} for beside in ((x, y - 1, z), (x, y + 1, z)))
            lips = open_sides(cells, x, y, z)
            sides_known = all((x + dx, y, z + dz) in cells for dx, dz in SIDES)
            return (x, y, z) if held and lips and sides_known and all(column_to_pool(cells, *lip) for lip in lips) else None
        distance += 0.5
    return None


def column_to_pool(cells, x, y, z):
    """The open cells a waterfall falls through, or nothing if it would land on dry ground."""
    column = []
    while cells.get((x, y, z)) in (AIR, "falling_water", "flowing_water"):
        column.append((x, y, z))
        y -= 1
    return column if cells.get((x, y, z)) == WATER else []


def hang_greenery(seed, cells):
    for (x, y, z), block in list(cells.items()):
        if block not in ROCK or not is_open(cells, (x, y - 1, z)) or y < 6:
            continue
        chance = rand(seed, 90, x, y, z)
        room = 0
        while is_open(cells, (x, y - 1 - room, z)):
            room += 1
        if chance < 0.09:
            hang_dripstone(cells, x, y - 1, z, min(room - 2, 2 + round(4 * rand(seed, 91, x, z))))
        elif chance < 0.17 and block == "moss_block" or chance < 0.12:
            hang_cave_vines(seed, cells, x, y - 1, z, min(room - 3, 2 + round(6 * rand(seed, 92, x, z))))


def hang_dripstone(cells, x, top, z, length):
    for i in range(length):
        from_tip = length - 1 - i
        thickness = "tip" if from_tip == 0 else "frustum" if from_tip == 1 else "base" if i == 0 else "middle"
        cells[x, top - i, z] = f"pointed_dripstone[thickness={thickness},vertical_direction=down,waterlogged=false]"


def hang_cave_vines(seed, cells, x, top, z, length):
    for i in range(length):
        berries = "true" if rand(seed, 93, x, top - i, z) < 0.3 else "false"
        cells[x, top - i, z] = f"cave_vines[age=25,berries={berries}]" if i == length - 1 else f"cave_vines_plant[berries={berries}]"


def creep_vines(seed, cells):
    sides = {(1, 0): "east", (-1, 0): "west", (0, 1): "south", (0, -1): "north"}
    for (x, y, z), block in list(cells.items()):
        if block != "moss_block" or y < 5:
            continue
        for dx, dz in sides:
            beside = (x + dx, y, z + dz)
            outside = beside not in cells and y >= LOWEST_OUTER_VINE
            if not (is_open(cells, beside) or outside) or rand(seed, 94, x, y, z) > (0.16 if outside else 0.12):
                continue
            attached = {name: str(name == sides[-dx, -dz]).lower() for name in sides.values()}
            state = ",".join(f"{k}={v}" for k, v in sorted({**attached, "up": "false"}.items()))
            lowest = LOWEST_OUTER_VINE - 3 if outside else 1
            for drop in range(2 + round(5 * rand(seed, 95, x, y, z))):
                cell = (x + dx, y - drop, z + dz)
                if y - drop < lowest or not (cell not in cells if outside else is_open(cells, cell)):
                    break
                cells[cell] = f"vine[{state}]"


def grow_shrubs(seed, cells):
    """Ferns and leafy clumps on the ledges, and seagrass, pickles and coral in the pool."""
    for (x, y, z), block in list(cells.items()):
        above = (x, y + 1, z)
        chance = rand(seed, 96, x, y, z)
        if block == "moss_block" and is_open(cells, above):
            if chance < 0.22:
                cells[above] = "fern"
            elif chance < 0.40:
                cells[above] = "moss_carpet"
            elif chance < 0.52:
                cells[above] = "flowering_azalea" if chance < 0.45 else "azalea"
        elif block in ("sand", "gravel") and cells.get(above) == WATER:
            if chance < 0.22:
                cells[above] = "seagrass"
            elif chance < 0.27:
                cells[above] = f"sea_pickle[pickles={1 + round(3 * rand(seed, 97, x, z))},waterlogged=true]"
            elif chance < 0.32:
                kind = ("tube", "brain", "bubble", "fire", "horn")[int(5 * rand(seed, 98, x, z))]
                cells[above] = f"{kind}_coral_fan[waterlogged=true]"


def drop_boulders(seed, cells):
    for i in range(9):
        side = 1 if i % 2 else -1
        x, z = side * (8 + 5 * rand(seed, 100 + i)), -12 + 30 * rand(seed, 110 + i)
        if math.hypot(x - HOARD[0], z - HOARD[1]) < 5:
            continue
        radius = 1.2 + 1.1 * rand(seed, 120 + i)
        centre_y = seabed(seed, round(x), round(z)) + 0.6
        for cell in list(cells):
            if cells[cell] in (AIR, WATER) and math.dist(cell, (x, centre_y, z)) < radius:
                cells[cell] = "moss_block" if cells.get((cell[0], cell[1] + 1, cell[2])) == AIR else "mossy_cobblestone"


def bury_hoard(seed, cells):
    """A chest on a heap of gold against the west wall, coins and gems spilling towards the water."""
    hx, hz = HOARD
    heap = {}
    for x in range(hx - 4, hx + 5):
        for z in range(hz - 5, hz + 6):
            ground = top_of_ground(cells, x, z)
            if ground is None:
                continue
            distance = math.hypot(x - hx, (z - hz) * 0.85)
            height = 2 if distance < 1.5 else 1 if distance < 2.8 else 0
            for y in range(ground + 1, ground + 1 + height):
                if is_open(cells, (x, y, z)):
                    cells[x, y, z] = "raw_gold_block" if rand(seed, 130, x, y, z) < 0.22 else beach(seed, x, z)
            heap[x, z] = ground + height + 1, distance
    furnish(seed, cells, heap)


def top_of_ground(cells, x, z):
    return next((y for y in range(2, -2, -1) if cells.get((x, y, z)) in ROCK and is_open(cells, (x, y + 1, z))), None)


def furnish(seed, cells, heap):
    hx, hz = HOARD
    for (x, z), (y, distance) in heap.items():
        if not is_open(cells, (x, y, z)) or distance > 4.6:
            continue
        chance = rand(seed, 131, x, z)
        if chance < 0.26:
            cells[x, y, z] = "light_weighted_pressure_plate[power=0]"
        elif chance < 0.34:
            cells[x, y, z] = "amethyst_cluster[facing=up,waterlogged=false]"
        elif chance < 0.42:
            cells[x, y, z] = "yellow_candle[candles=3,lit=true,waterlogged=false]"
    pieces = {(0, 0): "treasure_chest", (-1, 2): "chest", (1, -3): "barrel", (0, -3): "barrel", (2, -2): "lantern[hanging=false,waterlogged=false]",
              (0, 3): "lantern[hanging=false,waterlogged=false]"}
    for (dx, dz), piece in pieces.items():
        if (hx + dx, hz + dz) in heap:
            y = heap[hx + dx, hz + dz][0]
            assert is_open(cells, (hx + dx, y, hz + dz)) or cells[hx + dx, y, hz + dz].split("[")[0] in (
                "light_weighted_pressure_plate", "amethyst_cluster", "yellow_candle"), f"no room for the {piece}"
            cells[hx + dx, y, hz + dz] = piece
        else:
            assert "chest" not in piece, f"the {piece} has nowhere to stand"


CONTAINERS = {
    "treasure_chest": ("chest[facing=east,type=single,waterlogged=false]", "minecraft:chest", "extrabiomes:chests/pirate_village_captain"),
    "chest": ("chest[facing=east,type=single,waterlogged=false]", "minecraft:chest", "extrabiomes:chests/pirate_village"),
    "barrel": ("barrel[facing=up,open=false]", "minecraft:barrel", "extrabiomes:chests/pirate_village_barrel"),
}
STATES = {
    "water": "water[level=0]", "flowing_water": "water[level=1]", "falling_water": "water[level=8]", "grass_block": "grass_block[snowy=false]",
}


def loot_containers(cells):
    block_nbt = {}
    for cell, block in list(cells.items()):
        if block in CONTAINERS:
            cells[cell], kind, table = CONTAINERS[block]
            block_nbt[cell] = Tag(TAG_COMPOUND, [("id", Tag(TAG_STRING, kind)), ("LootTable", Tag(TAG_STRING, table))])
    return block_nbt


def java_state(block, _):
    name, _, properties = STATES.get(block, block).rstrip("]").partition("[")
    entries = [("Name", Tag(TAG_STRING, f"minecraft:{name}"))]
    if properties:
        pairs = sorted(p.split("=") for p in properties.split(","))
        entries.append(("Properties", Tag(TAG_COMPOUND, [(k, Tag(TAG_STRING, v)) for k, v in pairs])))
    return Tag(TAG_COMPOUND, entries)


def check_water_is_held(cells):
    """Every edge of the pool is rock or more water, apart from the mouth, which opens onto the sea."""
    for (x, y, z), block in cells.items():
        if block == WATER and z < CAVE_RADIUS:
            for dx, dy, dz in FACES[:2] + FACES[3:]:
                beside = cells.get((x + dx, y + dy, z + dz))
                spills = beside is None or beside == AIR
                assert not spills or beside is None and y < 0 and z > 14, f"water at {(x, y, z)} leaks towards {(dx, dy, dz)}"


def cave(seed):
    solid = headland(seed)
    cells = carve(seed, solid)
    grow_turf(seed, cells, solid)
    drop_boulders(seed, cells)
    poured = pour_waterfalls(seed, cells)
    assert len(poured) > 60, "hardly any waterfalls"
    check_water_is_held(cells)
    bury_hoard(seed, cells)
    hang_greenery(seed, cells)
    creep_vines(seed, cells)
    grow_shrubs(seed, cells)
    return cells


def build(name):
    cells = cave(SEEDS[name])
    block_nbt = loot_containers(cells)
    write_java(name, cells, ANCHOR, OUT_DIR, java_state, block_nbt)


if __name__ == "__main__":
    with multiprocessing.Pool(len(SEEDS)) as pool:
        pool.map(build, SEEDS)
