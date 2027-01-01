"""Inventory-style icons for recipe grids: flat items are upscaled, blocks are drawn isometric from boxes."""
import json
import math
from pathlib import Path

import flipbook
import png

ROOT = Path(__file__).resolve().parents[3]
ASSETS = [ROOT / "ExtraBiomes - Java/common/src" / x / "resources/assets" for x in ("main", "generated")]
VANILLA = ROOT / "docs/wiki/content/vanilla"
SIZE = 48

FULL = [(0, 0, 0, 16, 16, 16)]
SHAPES = {
    "leaves": FULL, "cube_all": FULL, "cube_bottom_top": FULL, "cube_column": FULL,
    "slab": [(0, 0, 0, 16, 8, 16)],
    "stairs": [(0, 0, 0, 16, 8, 16), (0, 8, 0, 16, 16, 8)],
    "pressure_plate_up": [(1, 0, 1, 15, 2, 15)],
    "button_inventory": [(5, 6, 6, 11, 10, 10)],
    "template_orientable_trapdoor_bottom": [(0, 0, 0, 16, 3, 16)],
    "template_trapdoor_bottom": [(0, 0, 0, 16, 3, 16)],
    "template_shelf_inventory": [(0, 0, 5, 16, 16, 11)],
    "wall_inventory": [(4, 0, 4, 12, 16, 12), (0, 0, 5, 16, 13, 11)],
    "fence_inventory": [(0, 0, 6, 4, 16, 10), (12, 0, 6, 16, 16, 10),
                        (4, 12, 7, 12, 15, 9), (4, 6, 7, 12, 9, 9)],
    "template_fence_gate": [(0, 5, 7, 2, 16, 9), (14, 5, 7, 16, 16, 9), (6, 6, 7, 10, 15, 9),
                            (2, 6, 7, 6, 9, 9), (2, 12, 7, 6, 15, 9), (10, 6, 7, 14, 9, 9), (10, 12, 7, 14, 15, 9)],
}
VANILLA_CUBES = {
    "cobblestone": {}, "glass": {}, "lime_wool": {}, "mossy_cobblestone": {}, "sand": {}, "stone": {},
    "tnt": {"side": "tnt_side", "top": "tnt_top"},
}


tick = 0
animated = set()


def texture(ref):
    ns, path = ref.split(":") if ":" in ref else ("minecraft", ref)
    if ns == "minecraft":
        found = VANILLA / f"{path.split('/')[-1]}.png"
    else:
        found = next((f for root in ASSETS if (f := root / ns / "textures" / f"{path}.png").exists()), None)
    if not found:
        raise FileNotFoundError(f"no texture {ref}")
    loaded = flipbook.load(found)
    if isinstance(loaded, flipbook.Flipbook):
        animated.add(loaded)
        return loaded.at(tick)
    return loaded


def model(ref):
    ns, path = ref.split(":")
    for root in ASSETS:
        f = root / ns / "models" / f"{path}.json"
        if f.exists():
            return json.loads(f.read_text())
    raise FileNotFoundError(f"no model {ref}")


def flat(tex):
    height, width = len(tex), len(tex[0])
    side = max(height, width)
    left, top = (side - width) / 2, (side - height) / 2
    blank = (0, 0, 0, 0)

    def pixel(x, y):
        u, v = int(x * side / SIZE - left), int(y * side / SIZE - top)
        return tex[v][u] if 0 <= u < width and 0 <= v < height else blank

    return [[pixel(x, y) for x in range(SIZE)] for y in range(SIZE)]


def isometric(boxes, top, side, front=None):
    s, c, h = 0.5, math.sqrt(3) / 2, math.sqrt(0.5)
    right, up = (h, 0, -h), (-s * h, c, -s * h)
    ray = (-c * h, -s, -c * h)
    scale = 25.6 / SIZE
    out = []
    for py in range(SIZE):
        row = []
        for px in range(SIZE):
            u, v = (px + 0.5 - SIZE / 2) * scale, (SIZE / 2 - py - 0.5) * scale
            origin = [8 + u * right[i] + v * up[i] - 64 * ray[i] for i in range(3)]
            hits = []
            for box in boxes:
                near, far, axis = -1e9, 1e9, 0
                for i in range(3):
                    a, b = (box[i + 3] - origin[i]) / ray[i], (box[i] - origin[i]) / ray[i]
                    if a > near:
                        near, axis = a, i
                    far = min(far, b)
                if near < far:
                    hits.append((near, axis))
            pixel = (0, 0, 0, 0)
            for t, axis in sorted(hits):
                x, y, z = (min(15.999, max(0, origin[i] + t * ray[i])) for i in range(3))
                tex, a, b, shade = [(side, 16 - z, 16 - y, 0.6), (top, x, z, 1.0), (front or side, x, 16 - y, 0.8)][axis]
                n = len(tex[0])
                r, g, bl, al = tex[min(n - 1, int(b * n / 16))][min(n - 1, int(a * n / 16))]
                if al > 20:
                    pixel = (int(r * shade), int(g * shade), int(bl * shade), al)
                    break
            row.append(pixel)
        out.append(row)
    return out


def vanilla(name):
    if name == "chest":
        return flat(texture("chest_item"))
    if name in VANILLA_CUBES:
        t = VANILLA_CUBES[name]
        side = texture(t.get("side", name))
        return isometric(FULL, texture(t["top"]) if "top" in t else side, side)
    tex = texture(name)
    if name == "short_grass":  # greyscale in the source, tinted by the game
        tex = [[(r * 0x91 // 255, g * 0xBD // 255, b * 0x59 // 255, a) for r, g, b, a in row] for row in tex]
    return flat(tex)


def mod(name):
    m = model(f"extrabiomes:item/{name}")
    if "layer0" in m.get("textures", {}):
        return flat(texture(m["textures"]["layer0"]))
    textures = dict(m.get("textures", {}))
    while m["parent"].startswith("extrabiomes:"):
        m = model(m["parent"])
        textures = {**m.get("textures", {}), **textures}
        if "elements" in m:
            boxes = [(*e["from"], *e["to"]) for e in m["elements"]]
            return isometric(boxes, texture(textures["core"]), texture(textures["stick"]))
    shape = m["parent"].split("/")[-1]
    if shape not in SHAPES:
        raise ValueError(f"{name}: don't know how to draw a {shape}")
    if shape == "template_shelf_inventory":
        # 32x32 atlas: front is the top-left quarter, back is the top-right.
        atlas = texture(textures["all"])
        half = len(atlas) // 2
        front = [row[:half] for row in atlas[:half]]
        back = [row[half:] for row in atlas[:half]]
        return isometric(SHAPES[shape], back, back, front)
    pick = lambda *keys: next(textures[k] for k in keys if k in textures)
    return isometric(SHAPES[shape], texture(pick("top", "end", "all", "texture", "wall")),
                     texture(pick("side", "all", "texture", "wall")))


def render(item_id):
    """[(rows, milliseconds)]: one frame per step of the item's flipbook texture, or just one."""
    global tick
    ns, name = item_id.split(":")
    draw = lambda: mod(name) if ns == "extrabiomes" else vanilla(name)
    animated.clear()
    tick = 0
    still = draw()
    if not animated:
        return [(still, 0)]
    book = max(animated, key=lambda b: b.cycle)
    frames = []
    for start, duration in zip(book.starts(), book.ticks):
        tick = start
        frames.append((draw(), duration * flipbook.TICK_MS))
    tick = 0
    return frames


def write(item_id, directory):
    ns, name = item_id.split(":")
    png.write_animation(render(item_id), directory / f"{ns}-{name}.png")
    return f"{ns}-{name}.png"
