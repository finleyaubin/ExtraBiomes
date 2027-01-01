"""Render the mod's mobs and boats from their Java model classes and entity textures. No dependencies.

The model classes are generated code, so every part is a plain addOrReplaceChild(...) call with literal
cubes and poses, which is read straight out of the source. Meshes are drawn in their rest pose.
"""
import hashlib
import math
import multiprocessing
import os
import re
import shutil
import struct
import zlib
from pathlib import Path

import png

WIKI = Path(__file__).resolve().parents[1]
ROOT = WIKI.parents[1]
COMMON = ROOT / "ExtraBiomes - Java/common/src/main"
MODELS = COMMON / "java/net/winepicfin/extrabiomes/entity/client"
TEXTURES = COMMON / "resources/assets/extrabiomes/textures/entity"
CACHE = WIKI / "build/mob-cache"
RENDER_VERSION = "1"  # bump to re-render everything after a change to how mobs are drawn
SIZE, FRAMES = 320, 36
PITCH = math.radians(25)


def puckoo(base, koi):
    return [(f"puckoo/puckoo_base_{base}.png", False), (f"puckoo/koi{koi}.png", True)]


HOPPLESHROOMS = ["Red", "Orange", "Yellow", "Green", "Cyan", "Blue", "Purple", "Brown", "Black", "White", "Crimson", "Warped"]

# mob id -> model class, and variants as (label, [(texture, translucent)]). The first variant is the one that spins.
MOBS = {
    "giant_tortoise": ("GiantTortoise", [("", [("giant_tortoise.png", False)])]),
    "harpy": ("Harpy", [("", [("harpy.png", False)])]),
    "hoppleshroom": ("Hoppleshroom", [(c, [(f"hopping_spore/{c.lower()}.png", False)]) for c in HOPPLESHROOMS]),
    "jellyfish": ("Jellyfish", [("Pink", [("fish/jellyfish.png", True)]), ("Purple", [("fish/jellyfish1.png", True)])]),
    "piranha": ("Piranha", [(f"Variant {n}", [(f"fish/piranha{'' if n == 1 else n}.png", False)]) for n in (1, 2, 3)]),
    "puckoo": ("Puckoo", [(label, puckoo(base, koi)) for label, base, koi in [
        ("White", 0, 0), ("Brown", 1, 0), ("Pink", 2, 0), ("Yellow", 3, 0),
        ("Full orange markings", 0, 1), ("Red markings", 0, 2), ("Semi orange markings", 0, 3)]]),
    "treefrog": ("Treefrog", [("", [("treefrog.png", False)])]),
    "worm": ("Worm", [(label, [("worm.png", False)]) for label in
                      ("Normal", "Named Archie", "Named Archie (close-up)", "Named Ciaran")]),
}
BOAT_WOODS = ("mystic", "palm", "sky", "gilded_sky", "larch")
# Item id -> model files in content/vanilla (the mod uses Minecraft's own boat model), and variants as above.
BOATS = {f"{wood}{chest}_boat": (("ChestBoat", "Boat") if chest else ("Boat",),
                                 [("", [(f"{chest[1:] + '_' if chest else ''}boat/boat_{wood}.png", False)])])
         for wood in BOAT_WOODS for chest in ("", "_chest")}
ENTITIES = {**MOBS, **BOATS}
# Scale that setupAnim applies even when the mob is standing still.
REST_SCALE = {"jellyfish": {"head": 1.5}}
# Parts that setupAnim hides, by variant label, along with everything attached to them.
HIDDEN = {"worm": {"Normal": {"Archie"}, "Named Archie": set(), "Named Archie (close-up)": set(), "Named Ciaran": {"body2"}}}
# Variants rendered for the page's own text instead of the variants gallery, because they spoil an Easter egg.
SPOILERS = {"worm": {"Named Archie (close-up)", "Named Ciaran"}}
# Variants only the interactive viewer shows (too long to picture on a page).
VIEWER_ONLY = {"worm": {"Named Archie"}}
# Variants that only exist as wiki pictures, not in the interactive viewer.
RENDER_ONLY = {"worm": {"Named Archie (close-up)"}}
# Mobs whose variants differ in shape, not just in texture.
VARIANT_MODELS = {"worm"}
# Boxes that start further along their part than this are left out, to zoom in on a very long part.
CLIPPED = {"worm": {"Named Archie (close-up)": 8}}


def identity():
    return [[1, 0, 0, 0], [0, 1, 0, 0], [0, 0, 1, 0]]


def combine(a, b):
    return [[sum(a[i][k] * b[k][j] for k in range(3)) + (a[i][3] if j == 3 else 0) for j in range(4)] for i in range(3)]


def pose(x, y, z, rx, ry, rz, scale):
    """ModelPart's transform: translate, rotate Z then Y then X, scale."""
    cx, sx, cy, sy, cz, sz = math.cos(rx), math.sin(rx), math.cos(ry), math.sin(ry), math.cos(rz), math.sin(rz)
    r = [[cz * cy, cz * sy * sx - sz * cx, cz * sy * cx + sz * sx],
         [sz * cy, sz * sy * sx + cz * cx, sz * sy * cx - cz * sx],
         [-sy, cy * sx, cy * cx]]
    return [[*(v * scale for v in r[i]), (x, y, z)[i]] for i in range(3)]


def cube_faces(u, v, x, y, z, w, h, d, grow, mirror):
    """[(four corners, normal, (u1, v1, u2, v2))], laid out the way ModelPart.Cube does it."""
    x0, y0, z0, x1, y1, z1 = x - grow, y - grow, z - grow, x + w + grow, y + h + grow, z + d + grow
    if mirror:
        x0, x1 = x1, x0
    t0, t1, t2, t3 = (x0, y0, z0), (x1, y0, z0), (x1, y1, z0), (x0, y1, z0)
    l0, l1, l2, l3 = (x0, y0, z1), (x1, y0, z1), (x1, y1, z1), (x0, y1, z1)
    side = -1 if mirror else 1
    return [
        ((l1, l0, t0, t1), (0, -1, 0), (u + d, v, u + d + w, v + d)),
        ((t2, t3, l3, l2), (0, 1, 0), (u + d + w, v + d, u + d + w + w, v)),
        ((t0, l0, l3, t3), (-side, 0, 0), (u, v + d, u + d, v + d + h)),
        ((t1, t0, t3, t2), (0, 0, -1), (u + d, v + d, u + d + w, v + d + h)),
        ((l1, t1, t2, l2), (side, 0, 0), (u + d + w, v + d, u + d + w + d, v + d + h)),
        ((l0, l1, l2, l3), (0, 0, 1), (u + d + w + d, v + d, u + d + w + d + w, v + d + h)),
    ]


def model_source(entity):
    if entity in BOATS:
        return "".join((WIKI / f"content/vanilla/{name}Model.java").read_text() for name in BOATS[entity][0])
    return (MODELS / f"{MOBS[entity][0]}Model.java").read_text()


def load_model(mob, variant):
    """(faces in world space, texture width, texture height). World space is y up, facing +z."""
    src = model_source(mob)
    size = re.search(r"LayerDefinition\.create\(meshdefinition, (\d+), (\d+)\)", src)
    transforms = {"partdefinition": [[1, 0, 0, 0], [0, -1, 0, 24], [0, 0, -1, 0]]}
    faces, hidden = [], set()
    number = r"(-?[\d.]+)F"
    statements = re.findall(r"PartDefinition (\w+) = (\w+)\.addOrReplaceChild\((.*?)\);", src, re.S)
    for var, parent, body in statements:
        name = re.match(r'"(\w+)"', body)[1]
        if parent in hidden or name in HIDDEN.get(mob, {}).get(variant, ()):
            hidden.add(var)
            continue
        p = re.search(r"PartPose\.(offsetAndRotation|offset)\(([^)]*)\)", body)
        values = [float(n) for n in re.findall(number, p[2])] if p else []
        values += [0.0] * (6 - len(values))
        m = combine(transforms[parent], pose(*values, REST_SCALE.get(mob, {}).get(name, 1)))
        transforms[var] = m
        u = vv = 0
        mirror = False
        for call, args in re.findall(r"\.(mirror|texOffs|addBox)\(((?:[^()]|\([^()]*\))*)\)", body):
            if call == "mirror":
                mirror = args.strip() != "false"
            elif call == "texOffs":
                u, vv = (int(a) for a in args.split(","))
            else:
                nums = [float(n) for n in re.findall(number, args)]
                if nums[2] > CLIPPED.get(mob, {}).get(variant, float("inf")):
                    continue
                grow = nums[6] if len(nums) > 6 else 0
                for corners, normal, uv in cube_faces(u, vv, *nums[:6], grow, mirror):
                    world = [tuple(sum(m[i][k] * c[k] for k in range(3)) + m[i][3] for i in range(3)) for c in corners]
                    n = [sum(m[i][k] * normal[k] for k in range(3)) for i in range(3)]
                    length = math.hypot(*n) or 1
                    faces.append((world, tuple(c / length for c in n), uv, 0 in nums[3:6] and grow == 0))
    return faces, int(size[1]), int(size[2])


JOB = None


def frame(degrees):
    faces, tw, th, layers = JOB
    yaw = math.radians(degrees)
    sy, cy, sp, cp = math.sin(yaw), math.cos(yaw), math.sin(PITCH), math.cos(PITCH)

    def view(p):
        x, z = p[0] * cy + p[2] * sy, -p[0] * sy + p[2] * cy
        return x, p[1] * cp - z * sp, p[1] * sp + z * cp  # right, up, towards the camera

    # Fitted to the whole turn, so the mob stays the same size as it spins.
    points = [p for f in faces for p in f[0]]
    lo, hi = min(p[1] for p in points), max(p[1] for p in points)
    radius = max(math.hypot(p[0], p[2]) for p in points)
    scale = SIZE * .92 / max(2 * radius, (hi - lo) * cp + 2 * radius * sp)
    middle = (lo + hi) / 2 * cp
    pixels = [[0.0, 0.0, 0.0, 0.0] for _ in range(SIZE * SIZE)]
    depth = [-1e9] * (SIZE * SIZE)

    def draw(face, texels, translucent):
        corners, normal, (u1, v1, u2, v2), flat = face
        n = view(normal)
        if flat and n[2] <= 1e-6:
            return
        if n[2] < 0:
            n = tuple(-c for c in n)
        shade = min(1.0, .58 + .5 * max(0, -.35 * n[0] + .75 * n[1] + .56 * n[2]))
        q = []
        for c in corners:
            x, y, z = view(c)
            q.append((SIZE / 2 + x * scale, SIZE / 2 - (y - middle) * scale, z))
        o, a, b = q[1], q[0], q[2]
        e1 = [a[i] - o[i] for i in range(3)]
        e2 = [b[i] - o[i] for i in range(3)]
        det = e1[0] * e2[1] - e1[1] * e2[0]
        if abs(det) < 1e-9:
            return
        ratio_u, ratio_v = len(texels[0]) / tw, len(texels) / th
        for py in range(max(0, int(min(p[1] for p in q))), min(SIZE, int(max(p[1] for p in q)) + 1)):
            dy = py + .5 - o[1]
            for px in range(max(0, int(min(p[0] for p in q))), min(SIZE, int(max(p[0] for p in q)) + 1)):
                dx = px + .5 - o[0]
                s, t = (dx * e2[1] - dy * e2[0]) / det, (dy * e1[0] - dx * e1[1]) / det
                if not (0 <= s <= 1 and 0 <= t <= 1):
                    continue
                z = o[2] + s * e1[2] + t * e2[2]
                i = py * SIZE + px
                if z < depth[i] - (.02 if translucent else 0):
                    continue
                tx = min(len(texels[0]) - 1, int((u1 + (u2 - u1) * min(s, .9999)) * ratio_u))
                ty = min(len(texels) - 1, int((v1 + (v2 - v1) * min(t, .9999)) * ratio_v))
                r, g, bl, al = texels[ty][tx]
                if al < 26:
                    continue
                alpha = al / 255 if translucent else 1.0
                dst = pixels[i]
                out = alpha + dst[3] * (1 - alpha)
                for k, col in enumerate((r, g, bl)):
                    dst[k] = (col * shade * alpha + dst[k] * dst[3] * (1 - alpha)) / out
                dst[3] = out
                if not translucent:
                    depth[i] = z

    for texels, translucent in layers:
        ordered = sorted(faces, key=lambda f: sum(view(c)[2] for c in f[0])) if translucent else faces
        for face in ordered:
            draw(face, texels, translucent)
    buf = bytearray()
    for y in range(SIZE):
        buf.append(0)
        for r, g, b, a in pixels[y * SIZE:(y + 1) * SIZE]:
            buf += bytes((int(r), int(g), int(b), round(a * 255)))
    return bytes(buf)


def chunk(kind, body):
    return struct.pack(">I", len(body)) + kind + body + struct.pack(">I", zlib.crc32(kind + body))


def apng(frames, dest):
    out = b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", SIZE, SIZE, 8, 6, 0, 0, 0))
    out += chunk(b"acTL", struct.pack(">II", len(frames), 0))
    seq = 0
    for n, f in enumerate(frames):
        out += chunk(b"fcTL", struct.pack(">IIIIIHHBB", seq, SIZE, SIZE, 0, 0, 1, 10, 1, 0))
        seq += 1
        z = zlib.compress(f, 9)
        if n == 0:
            out += chunk(b"IDAT", z)
        else:
            out += chunk(b"fdAT", struct.pack(">I", seq) + z)
            seq += 1
    dest.write_bytes(out + chunk(b"IEND", b""))


def still(raw, dest):
    dest.write_bytes(b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", SIZE, SIZE, 8, 6, 0, 0, 0))
                     + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b""))


def render(mob, out):
    """Write every image for one mob or boat into out/. Returns ({view: filename}, [(label, filename)])."""
    global JOB
    variants = ENTITIES[mob][1]
    variants = [v for v in variants if v[0] not in VIEWER_ONLY.get(mob, ())]
    digest = hashlib.sha256(RENDER_VERSION.encode() + model_source(mob).encode() + repr((variants, REST_SCALE.get(mob), CLIPPED.get(mob), sorted((k, sorted(v)) for k, v in HIDDEN.get(mob, {}).items()))).encode())
    for _, layers in variants:
        for texture, _ in layers:
            digest.update((TEXTURES / texture).read_bytes())
    key = digest.hexdigest()[:16]
    views = {v: f"{mob}-{v}.png" for v in ("front-right", "back-left", "spin")}
    gallery = [(label, f"{mob}-{re.sub(r'[^a-z0-9]+', '-', label.lower()).strip('-')}.png") for label, _ in variants] if len(variants) > 1 else []
    names = [*views.values(), *(f for _, f in gallery)]
    cache = CACHE / f"{mob}-{key}"
    if not all((cache / n).exists() for n in names):
        print(f"  rendering {mob}...", flush=True)
        cache.mkdir(parents=True, exist_ok=True)
        for index, (label, layers) in enumerate(variants):
            faces, tw, th = load_model(mob, label)
            JOB = faces, tw, th, [(png.read(TEXTURES / t), translucent) for t, translucent in layers]
            angles = [45 + 360 * n / FRAMES for n in range(FRAMES if index == 0 else 1)]
            with multiprocessing.get_context("fork").Pool() as pool:
                frames = pool.map(frame, angles)
            if index == 0:
                still(frames[0], cache / views["front-right"])
                still(frames[FRAMES // 2], cache / views["back-left"])
                apng(frames, cache / views["spin"])
            if gallery:
                still(frames[0], cache / gallery[index][1])
    out.mkdir(parents=True, exist_ok=True)
    for n in names:
        shutil.copyfile(cache / n, out / n)
    return views, gallery


def section(mob, name, out, folder="mobs", heading="##"):
    if os.environ.get("WIKI_SKIP_STRUCTURES"):
        return []
    views, gallery = render(mob, out / "images" / folder)
    labels = {"front-right": "Front right", "back-left": "Back left", "spin": "Rotating"}
    lines = [f"{heading} 3D model", "", "<table>", "<tr>" + "".join(f"<th>{labels[v]}</th>" for v in views) + "</tr>",
             "<tr>" + "".join(f'<td align="center"><img src="images/{folder}/{f}" width="260" alt="{name}, {labels[v].lower()}"></td>'
                              for v, f in views.items()) + "</tr>", "</table>", ""]
    gallery = [(label, f) for label, f in gallery if label not in SPOILERS.get(mob, ())]
    if len(gallery) > 1:
        lines += ["### Variants", "", "<table>"]
        for start in range(0, len(gallery), 4):
            cells = "".join(f'<td align="center"><img src="images/{folder}/{f}" width="180" alt="{name}, {label}"><br><sub>{label}</sub></td>'
                            for label, f in gallery[start:start + 4])
            lines.append(f"<tr>{cells}</tr>")
        lines += ["</table>", ""]
    return lines
