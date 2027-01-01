"""Block shapes and textures from Minecraft's own blockstate and model files.

Vanilla assets are read from the client jar that building the mod downloads; the mod's from its resources.
"""
import json
import math
import re
import sys
import zipfile
from functools import cache
from pathlib import Path

import flipbook
import icons
import png

ROOT = Path(__file__).resolve().parents[3]
JAVA = ROOT / "ExtraBiomes - Java"

# Placeholders, blocks drawn entirely by code we don't run, and blocks from mods we don't have.
INVISIBLE = re.compile(r"(^minecraft:(cave_|void_)?air$|structure_void$|barrier$|_sign$|_banner$|^create:)")

FACES = ("west", "east", "down", "up", "north", "south")
FLUIDS = {
    "minecraft:water": "minecraft:block/water_still",
    "minecraft:bubble_column": "minecraft:block/water_still",
    "minecraft:lava": "minecraft:block/lava_still",
    "extrabiomes:goo_block": "extrabiomes:misc/goo_still",
}
RENAMED = {"minecraft:chain": "minecraft:iron_chain"}
CHESTS = {"minecraft:chest": "normal", "minecraft:trapped_chest": "trapped", "minecraft:ender_chest": "ender"}

GRASS, FOLIAGE, WATER = (0x91, 0xBD, 0x59), (0x59, 0xAE, 0x30), (0x3F, 0x76, 0xE4)
TINTS = {
    **dict.fromkeys(["grass_block", "short_grass", "tall_grass", "fern", "large_fern", "sugar_cane", "bush",
                     "potted_fern"], GRASS),
    **dict.fromkeys(["oak_leaves", "jungle_leaves", "dark_oak_leaves", "acacia_leaves", "mangrove_leaves", "vine"], FOLIAGE),
    "spruce_leaves": (0x61, 0x99, 0x61), "birch_leaves": (0x80, 0xA7, 0x55), "lily_pad": (0x20, 0x80, 0x30),
    "water": WATER, "bubble_column": WATER, "water_cauldron": WATER, "redstone_wire": (0xC0, 0x10, 0x10),
    "leaf_litter": (0xA3, 0x75, 0x46), "melon_stem": FOLIAGE, "attached_melon_stem": FOLIAGE, "larch_leaves": (0xED, 0xB4, 0x2B),
}


@cache
def jar():
    version = re.search(r"^minecraft_version=(.+)$", (JAVA / "gradle.properties").read_text(), re.M)[1].strip()
    path = Path.home() / f".gradle/caches/fabric-loom/{version}/minecraft-client.jar"
    if not path.exists():
        sys.exit(f"{path} is missing. Build the mod once so Gradle downloads Minecraft {version}.")
    return zipfile.ZipFile(path)


def asset(ns, path):
    if ns == "minecraft":
        found = zipfile.Path(jar(), f"assets/minecraft/{path}")
        if found.exists():
            return found
    for root in icons.ASSETS:
        if (root / ns / path).exists():
            return root / ns / path
    raise FileNotFoundError(f"no asset {ns}:{path}")


def split(ref):
    return ref.split(":") if ":" in ref else ("minecraft", ref)


@cache
def texture(ref, tint):
    ns, path = split(ref)
    texture = flipbook.load(asset(ns, f"textures/{path}.png"))
    if not path.startswith("entity/") and not isinstance(texture, flipbook.Flipbook):
        texture = texture[:len(texture[0])]  # a tall texture without a .mcmeta is still a single square
    if not tint:
        return texture
    tinted = lambda rows: [[(p[0] * tint[0] // 255, p[1] * tint[1] // 255, p[2] * tint[2] // 255, p[3]) for p in row] for row in rows]
    return texture.map(tinted) if isinstance(texture, flipbook.Flipbook) else tinted(texture)


@cache
def model(ref):
    """(elements, textures) with the parent chain applied."""
    ns, path = split(ref)
    data = json.loads(asset(ns, f"models/{path}.json").read_text())
    elements, textures = [], {}
    if "parent" in data and not split(data["parent"])[1].startswith("builtin/"):
        elements, textures = model(data["parent"])
    return data.get("elements", elements), {**textures, **data.get("textures", {})}


def matches(condition, props):
    if "OR" in condition:
        return any(matches(c, props) for c in condition["OR"])
    if "AND" in condition:
        return all(matches(c, props) for c in condition["AND"])
    return all(props.get(k, "false") in str(v).split("|") for k, v in condition.items())


def applied_models(name, props):
    ns, n = split(name)
    states = json.loads(asset(ns, f"blockstates/{n}.json").read_text())
    first = lambda v: v[0] if isinstance(v, list) else v
    if "multipart" in states:
        return [first(part["apply"]) for part in states["multipart"] if "when" not in part or matches(part["when"], props)]
    for key, variant in states["variants"].items():
        wanted = dict(pair.split("=") for pair in key.split(",") if pair)
        # Templates may leave out properties that are at their default.
        if all(props.get(k, v) == v for k, v in wanted.items()):
            return [first(variant)]
    sys.exit(f"no blockstate variant of {name} matches {props}")


def rotation(axis, degrees):
    c, s = math.cos(math.radians(degrees)), math.sin(math.radians(degrees))
    return {"x": ((1, 0, 0), (0, c, -s), (0, s, c)),
            "y": ((c, 0, s), (0, 1, 0), (-s, 0, c)),
            "z": ((c, -s, 0), (s, c, 0), (0, 0, 1))}[axis]


def times(a, b):
    return tuple(tuple(sum(a[i][k] * b[k][j] for k in range(3)) for j in range(3)) for i in range(3))


def apply(m, v):
    return tuple(sum(m[i][k] * v[k] for k in range(3)) for i in range(3))


IDENTITY = ((1, 0, 0), (0, 1, 0), (0, 0, 1))


def default_uv(face, lo, hi):
    (x1, y1, z1), (x2, y2, z2) = lo, hi
    return {"up": (x1, z1, x2, z2), "down": (x1, 16 - z2, x2, 16 - z1),
            "north": (16 - x2, 16 - y2, 16 - x1, 16 - y1), "south": (x1, 16 - y2, x2, 16 - y1),
            "west": (z1, 16 - y2, z2, 16 - y1), "east": (16 - z2, 16 - y2, 16 - z1, 16 - y1)}[face]


def primitive(element, textures, state, tint):
    """One box, ready for ray casting: its inverse transform, bounds in model space and textured faces."""
    spin = times(rotation("y", -state.get("y", 0)), rotation("x", -state.get("x", 0)))
    turn, scale, pivot = IDENTITY, IDENTITY, (0.5, 0.5, 0.5)
    r = element.get("rotation")
    if r and "axis" in r:
        turn = rotation(r["axis"], r["angle"])
        pivot = tuple(c / 16 for c in r["origin"])
        if r.get("rescale"):
            k = 1 / math.cos(math.radians(r["angle"]))
            scale = tuple(tuple((1 if "xyz"[i] == r["axis"] else k) if i == j else 0 for j in range(3)) for i in range(3))
    elif r:
        for axis in "xyz":
            turn = times(rotation(axis, r.get(axis, 0)), turn)
        pivot = tuple(c / 16 for c in r.get("origin", (8, 8, 8)))
    local = times(turn, scale)
    moved = apply(local, pivot)
    shift = apply(spin, tuple(pivot[i] - moved[i] - 0.5 for i in range(3)))
    shift = tuple(s + 0.5 for s in shift)
    forward = times(spin, local)
    unscale = tuple(tuple(1 / scale[i][i] if i == j else 0 for j in range(3)) for i in range(3))
    transpose = lambda m: tuple(zip(*m))
    inverse = times(unscale, times(transpose(turn), transpose(spin)))

    lo, hi = tuple(c / 16 for c in element["from"]), tuple(c / 16 for c in element["to"])
    faces = [None] * 6
    for name, face in element["faces"].items():
        ref = face["texture"]
        while isinstance(ref, str) and ref.startswith("#"):
            ref = textures[ref[1:]]
            if isinstance(ref, dict):
                ref = ref["sprite"]
        index = FACES.index(name)
        normal = [0, 0, 0]
        normal[index // 2] = 1 if index % 2 else -1
        n = apply(times(spin, turn), normal)
        shade = n[0] ** 2 * .62 + n[1] ** 2 * (1 if n[1] > 0 else .5) + n[2] ** 2 * .8
        tex = texture(ref, tint if "tintindex" in face else None)
        span = default_uv(name, element["from"], element["to"])
        faces[index] = (tex, span, tuple(face.get("uv", span)), face.get("rotation", 0), shade)
    return (None if forward == IDENTITY and shift == (0, 0, 0) else inverse), shift, lo, hi, faces


def cube(lo, hi, ref, uvs=None):
    faces = {f: {"texture": ref, "tintindex": 0, **({"uv": uvs[f]} if uvs else {})} for f in FACES}
    return {"from": lo, "to": hi, "faces": faces}


def chest(kind, props):
    def px(x, y, w, h):
        return (x / 4, y / 4, (x + w) / 4, (y + h) / 4)

    def part(y, height, depth_top, side_y):
        sides = {"north": px(14, side_y, 14, height), "west": px(0, side_y, 14, height),
                 "east": px(28, side_y, 14, height), "south": px(42, side_y, 14, height)}
        return cube((1, y, 1), (15, y + height, 15), f"minecraft:entity/chest/{kind}",
                    {**sides, "up": px(14, depth_top, 14, 14), "down": px(28, depth_top, 14, 14)})

    state = {"y": {"south": 0, "west": 90, "north": 180, "east": 270}[props.get("facing", "north")]}
    return [primitive(e, {}, state, None) for e in (part(0, 10, 19, 33), part(10, 5, 0, 14))]


def entity_box(ref, texture_size, uv, lo, size):
    """A box textured the way Minecraft unwraps the boxes of its entity models."""
    (u, v), (w, h, d) = uv, size
    scale_x, scale_y = 16 / texture_size[0], 16 / texture_size[1]
    corners = {"up": (u + d, v, w, d), "down": (u + d + w, v, w, d), "east": (u, v + d, d, h), "north": (u + d, v + d, w, h),
               "west": (u + d + w, v + d, d, h), "south": (u + 2 * d + w, v + d, w, h)}
    uvs = {f: (x * scale_x, y * scale_y, (x + fw) * scale_x, (y + fh) * scale_y) for f, (x, y, fw, fh) in corners.items()}
    return cube(lo, tuple(a + b for a, b in zip(lo, size)), ref, uvs)


def skeleton_head(x, y, z):
    return [entity_box("minecraft:entity/skeleton/skeleton", (64, 32), (0, 0), (x - 4, y, z), (8, 8, 8))]


def piglin_head(x, y, z):
    ref, size = "minecraft:entity/piglin/piglin", (64, 64)
    ears = [entity_box(ref, size, uv, (x + side * 5 - 0.5, y + 1, z + 2), (1, 5, 4)) for uv, side in (((51, 6), 1), ((39, 6), -1))]
    for ear, angle in zip(ears, (30, -30)):
        ear["rotation"] = {"axis": "z", "angle": angle, "origin": (ear["from"][0] + 0.5, y + 6, z + 4)}
    return [entity_box(ref, size, (0, 0), (x - 5, y, z), (10, 8, 8)),
            entity_box(ref, size, (31, 1), (x - 2, y, z - 1), (4, 4, 1)),
            entity_box(ref, size, (2, 4), (x - 3, y, z - 1), (1, 2, 1)),
            entity_box(ref, size, (2, 0), (x + 2, y, z - 1), (1, 2, 1)), *ears]


HEADS = {"skeleton_skull": skeleton_head, "skeleton_wall_skull": skeleton_head,
         "piglin_head": piglin_head, "piglin_wall_head": piglin_head}


def head(shape, props):
    if "facing" in props:
        return [primitive(e, {}, {"y": {"north": 0, "east": 90, "south": 180, "west": 270}[props["facing"]]}, None) for e in shape(8, 4, 8)]
    return [primitive(e, {}, {"y": 22.5 * int(props.get("rotation", 0))}, None) for e in shape(8, 0, 4)]


def decorated_pot():
    base, side = "minecraft:entity/decorated_pot/decorated_pot_base", "minecraft:entity/decorated_pot/decorated_pot_side"
    body = cube((1, 0, 1), (15, 16, 15), side, dict.fromkeys(FACES, (1, 0, 15, 16)))
    body["faces"]["up"] = {"texture": base, "uv": (0, 6.5, 7, 13.5)}
    body["faces"]["down"] = {"texture": base, "uv": (7, 6.5, 14, 13.5)}
    return [primitive(body, {}, {}, None)]


def primitives(name, props, under_same_fluid=False):
    name = RENAMED.get(name, name)
    if INVISIBLE.search(name):
        return []
    tint = TINTS.get(split(name)[1])
    if name in FLUIDS:
        return [primitive(cube((0, 0, 0), (16, 16 if under_same_fluid else 14, 16), FLUIDS[name]), {}, {}, tint)]
    if name in CHESTS:
        return chest(CHESTS[name], props)
    if split(name)[1] in HEADS:
        return head(HEADS[split(name)[1]], props)
    if name == "minecraft:decorated_pot":
        return decorated_pot()
    out = []
    for state in applied_models(name, props):
        elements, textures = model(state["model"])
        out += [primitive(e, textures, state, tint) for e in elements]
    if not out:
        sys.exit(f"{name} {props} has no model elements; add it to blockmodels.INVISIBLE or draw it there")
    return out
