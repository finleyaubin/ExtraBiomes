"""Generate the Future Desert circuit boards for Bedrock.

Usage:
    python tools/build_future_desert_circuits.py

Ports Java's CircuitPlan and CircuitBoardFeature. Java plans a new circuit every time it places one; Bedrock features
can't, so a fixed set of plans is baked in and one is picked at random. Each chip is a small template, and each
straight run of trace is a scatter feature that finds the ground under every block, so traces follow the dunes.
Re-runnable: overwrites its own output.
"""
import os
import random
import shutil

import build_floating_islands as bfi
from bedrock_features import FeatureWriter
from mcstructure import T_byte, T_int

BIOME_TAG = "future"
FOLDER = "future_desert/circuits"
WRITER = FeatureWriter(FOLDER, BIOME_TAG)
PLAN_COUNT = 6
CHUNKS_PER_CIRCUIT = 2
BOARD_BLOCKS = ["minecraft:white_concrete_powder", "minecraft:white_concrete"]

# Keep in sync with Java's CircuitPlan.
MIN_CHIP_HALF_LENGTH, MAX_CHIP_HALF_LENGTH = 1, 2
CHIP_WIDTH = 2
PIN_SPACING = 2
PIN_DEPTH = 1
MIN_CHIPS, MAX_CHIPS = 2, 3
MAX_CHIP_SHIFT = 4
BUNDLE_STRAIGHT_RUN = 2
BUNDLE_LENGTH = 2 * BUNDLE_STRAIGHT_RUN + 2 * MAX_CHIP_HALF_LENGTH
CHIP_PITCH = PIN_DEPTH + CHIP_WIDTH + PIN_DEPTH + BUNDLE_LENGTH
TRACE_FROM_PIN_CHANCE = 0.75
MIN_TRACE_LENGTH, MAX_TRACE_LENGTH = 6, 18
MIN_SEGMENT_LENGTH, MAX_SEGMENT_LENGTH = 2, 6
WINDOW_REACH = 15
CORES = ["redstone_block", "gold_block", "honey_block", "glowstone", "sea_lantern", "slime"]

EAST, SOUTH, WEST, NORTH = (1, 0), (0, 1), (-1, 0), (0, -1)
CLOCKWISE = {EAST: SOUTH, SOUTH: WEST, WEST: NORTH, NORTH: EAST}
COUNTER_CLOCKWISE = {after: before for before, after in CLOCKWISE.items()}
# Bedrock's weirdo_direction is the side the tall half of the stair is on.
WEIRDO_DIRECTION = {EAST: 0, WEST: 1, SOUTH: 2, NORTH: 3}

FOOTING_LAYERS = 3


def opposite(direction):
    return (-direction[0], -direction[1])


def offset(cell, direction, distance=1):
    return (cell[0] + direction[0] * distance, cell[1] + direction[1] * distance)


class CircuitPlan:
    def __init__(self, rng):
        self.rng = rng
        self.parts = {}
        self.pin_headings = {}
        self.core_rows = []
        self.chips = []

        along = rng.choice([EAST, SOUTH])
        outward = CLOCKWISE[along]
        half_length = rng.randint(MIN_CHIP_HALF_LENGTH, MAX_CHIP_HALF_LENGTH)
        chip_count = rng.randint(MIN_CHIPS, MAX_CHIPS)

        row_length = (chip_count - 1) * CHIP_PITCH + CHIP_WIDTH - 1
        corner = offset((0, 0), outward, -(row_length // 2))
        self.lay_chip(corner, along, outward, half_length)
        for _ in range(1, chip_count):
            shift = rng.randint(-MAX_CHIP_SHIFT, MAX_CHIP_SHIFT)
            self.lay_bundle(corner, along, outward, half_length, shift)
            corner = offset(offset(corner, outward, CHIP_PITCH), along, shift)
            self.lay_chip(corner, along, outward, half_length)
        for pin, heading in list(self.pin_headings.items()):
            self.lay_trace(pin, heading)

    def lay_chip(self, corner, along, outward, half_length):
        chip = []
        for a in range(-half_length, half_length + 1):
            has_pins = (a + half_length) % PIN_SPACING == 0
            row = [offset(offset(corner, along, a), outward, w) for w in range(CHIP_WIDTH)]
            for cell in row:
                self.parts[cell] = "housing" if has_pins else "core"
            chip.extend(row)
            if has_pins:
                chip.append(self.lay_pin(row[0], opposite(outward)))
                chip.append(self.lay_pin(row[-1], outward))
            else:
                self.core_rows.append(row)
        self.chips.append(chip)

    def lay_pin(self, housing, heading):
        pin = offset(housing, heading, PIN_DEPTH)
        self.parts[pin] = "pin"
        self.pin_headings[pin] = heading
        return pin

    def lay_bundle(self, corner, along, outward, half_length, shift):
        sideways = opposite(along) if shift < 0 else along
        bend = BUNDLE_STRAIGHT_RUN
        for lead in range(half_length, -half_length - 1, -PIN_SPACING):
            current = offset(offset(corner, outward, CHIP_WIDTH - 1 + PIN_DEPTH), sideways, lead)
            for step in range(1, BUNDLE_LENGTH + 1):
                current = offset(current, outward)
                self.parts[current] = "trace"
                if step == bend:
                    for _ in range(abs(shift)):
                        current = offset(current, sideways)
                        self.parts[current] = "trace"
            bend += PIN_SPACING

    def random_side(self, outward):
        return self.rng.choice([CLOCKWISE[outward], COUNTER_CLOCKWISE[outward]])

    def lay_trace(self, pin, outward):
        if self.rng.random() >= TRACE_FROM_PIN_CHANCE:
            return
        current, heading = pin, outward
        until_turn = self.rng.randint(MIN_SEGMENT_LENGTH, MAX_SEGMENT_LENGTH)
        for _ in range(self.rng.randint(MIN_TRACE_LENGTH, MAX_TRACE_LENGTH)):
            planned = heading
            if until_turn <= 0:
                planned = self.random_side(outward) if heading == outward else outward
            if current == pin:
                options = [outward]
            else:
                side = self.random_side(outward)
                options = [planned, outward, side, opposite(side)]
            chosen = next((o for o in options if o != opposite(heading) and self.is_open(offset(current, o), o)), None)
            if chosen is None:
                break
            if chosen != heading:
                heading = chosen
                until_turn = self.rng.randint(MIN_SEGMENT_LENGTH, MAX_SEGMENT_LENGTH)
            current = offset(current, heading)
            self.parts[current] = "trace"
            until_turn -= 1
        if current != pin:
            self.parts[current] = "pad"

    def is_open(self, cell, heading):
        if abs(cell[0]) > WINDOW_REACH or abs(cell[1]) > WINDOW_REACH or cell in self.parts:
            return False
        sides = (CLOCKWISE[heading], COUNTER_CLOCKWISE[heading], heading)
        return not any(offset(cell, side) in self.parts for side in sides)


def pin_key(heading):
    return f"pin_{WEIRDO_DIRECTION[heading]}"


def register_blocks():
    for name in CORES + ["polished_deepslate", "white_concrete", "waxed_copper"]:
        bfi.BLOCKS[name] = (f"minecraft:{name}", {})
    for heading in CLOCKWISE:
        bfi.BLOCKS[pin_key(heading)] = ("minecraft:quartz_stairs", {
            "weirdo_direction": T_int(WEIRDO_DIRECTION[opposite(heading)]), "upside_down_bit": T_byte(0)})


def chip_cells(plan, chip, cores):
    cells = {}
    for x, z in chip:
        part = plan.parts[(x, z)]
        for y in range(FOOTING_LAYERS):
            cells[(x, y, z)] = "waxed_copper" if part == "pin" else "white_concrete"
        if part == "housing":
            top = "polished_deepslate"
        elif part == "core":
            top = cores[(x, z)]
        else:
            top = pin_key(plan.pin_headings[(x, z)])
        cells[(x, FOOTING_LAYERS, z)] = top
    return cells


def runs_of(cells):
    """Splits cells into straight runs, each (x0, x1, z0, z1) inclusive and one block wide."""
    remaining = set(cells)
    runs = []
    for direction in (EAST, SOUTH):
        for cell in sorted(remaining):
            if cell not in remaining or offset(cell, direction, -1) in remaining:
                continue
            run = [cell]
            while offset(run[-1], direction) in remaining:
                run.append(offset(run[-1], direction))
            if len(run) > 1:
                runs.append((run[0][0], run[-1][0], run[0][1], run[-1][1]))
                remaining.difference_update(run)
    runs.extend((x, x, z, z) for x, z in sorted(remaining))
    return runs


def axis(low, high):
    # One value past the last cell, matching how the pack's other fixed grids are written.
    return low if low == high else {"distribution": "fixed_grid", "extent": [low, high + 1]}


def scatter(name, target, x, z, iterations, y):
    return WRITER.feature(name, "minecraft:scatter_feature", "1.14.0", {
        "places_feature": target, "iterations": iterations, "coordinate_eval_order": "xzy",
        "x": x, "y": y, "z": z,
    })


def ground_block(name, block):
    return WRITER.feature(name, "minecraft:single_block_feature", "1.21.40", {
        "places_block": block, "enforce_survivability_rules": False, "enforce_placement_rules": False,
        "may_replace": BOARD_BLOCKS,
    })


def build_plan(number, trace, pad):
    rng = random.Random(number)
    plan = CircuitPlan(rng)
    cores = {}
    for row in plan.core_rows:
        block = rng.choice(CORES)
        cores.update({cell: block for cell in row})

    surface = "query.heightmap(variable.worldx, variable.worldz)"
    parts = []
    for i, chip in enumerate(plan.chips, 1):
        name = f"plan_{number}_chip_{i}"
        WRITER.write_template(name, chip_cells(plan, chip, cores))
        template = WRITER.feature(f"{name}_feature", "minecraft:structure_template_feature", "1.26.20", {
            "structure_name": f"extrabiomes:{FOLDER}/{name}",
            "facing_direction": "south",
            "constraints": {"block_intersection": {"block_allowlist": ["minecraft:air"] + BOARD_BLOCKS}},
        })
        min_x, min_z = min(x for x, _ in chip), min(z for _, z in chip)
        parts.append(scatter(f"{name}_placement", template, min_x, min_z, 1, f"{surface} - {FOOTING_LAYERS}"))

    traces = []
    trace_cells = [cell for cell, part in plan.parts.items() if part == "trace"]
    for i, (x0, x1, z0, z1) in enumerate(runs_of(trace_cells), 1):
        traces.append(scatter(f"plan_{number}_trace_{i}", trace, axis(x0, x1), axis(z0, z1),
                              (x1 - x0 + 1) * (z1 - z0 + 1), f"{surface} - 1"))
    pads = [cell for cell, part in plan.parts.items() if part == "pad"]
    for i, (x, z) in enumerate(pads, 1):
        traces.append(scatter(f"plan_{number}_pad_{i}", pad, x, z, 1, f"{surface} - 1"))
    parts.append(WRITER.feature(f"plan_{number}_traces", "minecraft:aggregate_feature", "1.14.0",
                                {"early_out": "none", "features": traces}))
    # Chips go first, so a circuit that doesn't fit leaves no traces wired to nothing.
    return WRITER.feature(f"plan_{number}", "minecraft:aggregate_feature", "1.14.0",
                          {"early_out": "first_failure", "features": parts})


if __name__ == "__main__":
    for directory in (WRITER.struct_dir, WRITER.feature_dir, WRITER.rule_dir):
        shutil.rmtree(directory, ignore_errors=True)
        os.makedirs(directory)
    register_blocks()
    trace = ground_block("trace_block", "minecraft:waxed_cut_copper")
    pad = WRITER.select_feature("pad_block", [
        (ground_block("glowing_pad_block", "minecraft:sea_lantern"), 1),
        (ground_block("copper_pad_block", "minecraft:waxed_copper"), 1),
    ])
    plans = [build_plan(n, trace, pad) for n in range(1, PLAN_COUNT + 1)]
    select = WRITER.select_feature("select_circuit", [(plan, 1) for plan in plans])
    WRITER.feature_rule("circuit_boards", select, "surface_pass", 1, 0, scatter_chance=100 // CHUNKS_PER_CIRCUIT)
    print("done")
