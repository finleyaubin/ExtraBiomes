"""Render structure .nbt files as isometric stills and a rotating APNG. No dependencies."""
import sys
import gzip
import hashlib
import json
import math
import multiprocessing
import os
import re
import shutil
import struct
import zlib
from pathlib import Path

import blockmodels
import flipbook
import png

WIKI = Path(__file__).resolve().parents[1]
ROOT = WIKI.parents[1]
NBT = ROOT / "ExtraBiomes - Java/common/src/main/resources/data/extrabiomes/structure"
EXAMPLES = WIKI / "content/examples"
CACHE = WIKI / "build/structure-cache"
VOX = DIM = None
TICK = 0
TICKS_PER_SPIN_FRAME = 2.5  # the rotating image shows each frame for 1/8 s
RENDER_VERSION = "5"  # bump to re-render everything after a change to how structures are drawn

def parse(b):
    p = 0
    def take(n):
        nonlocal p; v = b[p:p+n]; p += n; return v
    def num(f): return struct.unpack('>'+f, take(struct.calcsize(f)))[0]
    def s(): return take(num('H')).decode()
    def val(t):
        if t in (1,2,3,4,5,6): return num(' bhiqfd'[t])
        if t == 7: return take(num('i'))
        if t == 8: return s()
        if t == 9:
            k = num('b'); return [val(k) for _ in range(num('i'))]
        if t == 10:
            d = {}
            while (k := num('b')):
                n = s(); d[n] = val(k)
            return d
        if t == 11: return [num('i') for _ in range(num('i'))]
        if t == 12: return [num('q') for _ in range(num('i'))]
    t = num('b'); s(); return val(t)

def parse_block_state(state):
    name, _, props = state.removesuffix(']').partition('[')
    if ':' not in name: name = f'minecraft:{name}'
    return name, dict(p.split('=') for p in props.split(',') if p)


def placed_state(block, pal):
    name, props = pal[block['state']]
    return parse_block_state(block['nbt']['final_state']) if name == 'minecraft:jigsaw' else (name, props)


SIZE, FRAMES = 320, 36
OPAQUE = .99
def load(path):
    raw = Path(path).read_bytes()
    if raw[:2] == b'\x1f\x8b': raw = gzip.decompress(raw)
    d = parse(raw)
    pal = [(x.get('Name') or x.get('id'), x.get('Properties') or x.get('properties') or {}) for x in (d.get('palette') or d['palettes'][0])]
    contents = with_waterlogging({tuple(b['pos']): placed_state(b, pal) for b in d['blocks']})
    vox = {pos: kind for pos in contents if (kind := visible_primitives(pos, contents))}
    lo = [min(k[i] for k in vox) for i in range(3)]
    vox = {tuple(k[i]-lo[i] for i in range(3)): v for k, v in vox.items()}
    return vox, [max(k[i] for k in vox)+1 for i in range(3)]


WATER = ('minecraft:water', {})


def is_waterlogged(name, props):
    # Coral is waterlogged unless a template says otherwise.
    default = 'true' if re.search(r'_coral(_fan|_wall_fan)?$', name) else 'false'
    return props.get('waterlogged', default) == 'true'


def with_waterlogging(states):
    """Each cell's blocks. Templates without any water of their own rely on the sea around them, so theirs stay dry."""
    has_water = any(name == WATER[0] for name, _ in states.values())
    return {pos: [state, WATER] if has_water and is_waterlogged(*state) else [state] for pos, state in states.items()}


def same_block(a, b):
    if a[0] in blockmodels.FLUIDS: return blockmodels.FLUIDS[a[0]] == blockmodels.FLUIDS.get(b[0])
    return a == b and not a[0].endswith('_leaves')


def visible_primitives(pos, contents):
    """The cell's boxes without the faces they share with an identical neighbour, which would show through water and glass."""
    neighbours = [contents.get(tuple(c + (side if i == axis else 0) for i, c in enumerate(pos)), []) for axis in range(3) for side in (-1, 1)]
    visible = []
    for state in contents[pos]:
        shared = [any(same_block(state, other) for other in n) for n in neighbours]
        prims = blockmodels.primitives(*state, under_same_fluid=shared[blockmodels.FACES.index('up')])
        for inverse, _, lo, hi, faces in prims:
            fills_cell_sideways = lo[0] == lo[2] == 0 and hi[0] == hi[2] == 1
            if inverse or not fills_cell_sideways: continue
            for f in range(6):
                reaches_neighbour = hi[f//2] == 1 if f % 2 else lo[f//2] == 0
                if shared[f] and reaches_neighbour: faces[f] = None
        visible += prims
    return visible


def hits(prims, cell, origin, ray):
    found = []
    for order, (inverse, shift, lo, hi, faces) in enumerate(prims):
        o = [origin[i] - cell[i] - shift[i] for i in range(3)]
        d = ray
        if inverse:
            o = [inverse[i][0]*o[0] + inverse[i][1]*o[1] + inverse[i][2]*o[2] for i in range(3)]
            d = [inverse[i][0]*ray[0] + inverse[i][1]*ray[1] + inverse[i][2]*ray[2] for i in range(3)]
        near, far, enter, leave = -1e9, 1e9, 0, 0
        for i in range(3):
            di = d[i] if abs(d[i]) > 1e-12 else 1e-12
            a, b = (lo[i]-o[i])/di, (hi[i]-o[i])/di
            fa, fb = i*2, i*2+1
            if a > b: a, b, fa, fb = b, a, fb, fa
            if a > near: near, enter = a, fa
            if b < far: far, leave = b, fb
        if near > far + 1e-9: continue
        for t, f, from_inside in ((near, enter, False), (far, leave, True)):
            if faces[f]: found.append((t - order*1e-6, t, f, faces[f], o, d, from_inside))
    found.sort(key=lambda h: h[0])
    return found


def sample(t, f, face, o, d):
    x, y, z = ((o[i] + t*d[i]) * 16 for i in range(3))
    u, v = ((z, 16-y), (16-z, 16-y), (x, 16-z), (x, z), (16-x, 16-y), (x, 16-y))[f]
    tex, span, uv, turn, shade = face
    if isinstance(tex, flipbook.Flipbook): tex = tex.at(TICK)
    s = (u - span[0]) / ((span[2] - span[0]) or 1)
    w = (v - span[1]) / ((span[3] - span[1]) or 1)
    if turn == 90: s, w = w, 1-s
    elif turn == 180: s, w = 1-s, 1-w
    elif turn == 270: s, w = 1-w, s
    u, v = uv[0] + s*(uv[2]-uv[0]), uv[1] + w*(uv[3]-uv[1])
    rows = len(tex); cols = len(tex[0])
    r, g, b, a = tex[min(rows-1, max(0, int(v*rows/16)))][min(cols-1, max(0, int(u*cols/16)))]
    return r*shade, g*shade, b*shade, a/255


def behind(front, back):
    """`back` seen through `front`; both are colours already multiplied by their alpha."""
    return tuple(f + b*(1-front[3]) for f, b in zip(front, back))


def frame(degrees, tick=0):
    global TICK
    TICK = int(tick)
    vox, dim = VOX, DIM
    yaw = math.radians(degrees)
    s, c = .5, math.sqrt(3)/2
    sy, cy = math.sin(yaw), math.cos(yaw)
    right = (cy, 0, -sy); up = (-s*sy, c, -s*cy); ray = (-c*sy, -s, -c*cy)
    diag = math.hypot(dim[0], dim[2])
    scale = max(diag, dim[1]*c + diag*s) * 1.04 / SIZE
    ctr = [x/2 for x in dim]
    ray = [r if abs(r) > 1e-9 else 1e-9 for r in ray]
    far = sum(dim)
    buf = bytearray()
    for py in range(SIZE):
        buf.append(0)
        for px in range(SIZE):
            u, v = (px+.5-SIZE/2)*scale, (SIZE/2-py-.5)*scale
            o = [ctr[i] + u*right[i] + v*up[i] - far*ray[i] for i in range(3)]
            t0, t1 = 0, 1e9
            for i in range(3):
                a, b = -o[i]/ray[i], (dim[i]-o[i])/ray[i]
                if a > b: a, b = b, a
                t0, t1 = max(t0, a), min(t1, b)
            col = (0, 0, 0, 0)
            if t0 < t1:
                pt = [o[i] + (t0+1e-6)*ray[i] for i in range(3)]
                cell = [min(dim[i]-1, max(0, int(math.floor(pt[i])))) for i in range(3)]
                step = [1 if r > 0 else -1 for r in ray]
                nxt = [(cell[i] + (step[i] > 0) - o[i]) / ray[i] for i in range(3)]
                dt = [abs(1/r) for r in ray]
                while col[3] < OPAQUE and 0 <= cell[0] < dim[0] and 0 <= cell[1] < dim[1] and 0 <= cell[2] < dim[2]:
                    k = vox.get((cell[0], cell[1], cell[2]))
                    if k:
                        for _, t, f, face, lo_, ld, from_inside in hits(k, cell, o, ray):
                            r, g, b, a = sample(t, f, face, lo_, ld)
                            if a == 0 or from_inside and a < 1: continue
                            col = behind(col, (r*a, g*a, b*a, a))
                            if col[3] >= OPAQUE: break
                    i = 0 if nxt[0] < nxt[1] and nxt[0] < nxt[2] else 1 if nxt[1] < nxt[2] else 2
                    cell[i] += step[i]; nxt[i] += dt[i]
            alpha = col[3]
            buf += bytes((*(min(255, round(c/alpha)) for c in col[:3]), round(alpha*255)) if alpha else (0, 0, 0, 0))
    return bytes(buf)

def chunk(kind, body): return struct.pack('>I', len(body)) + kind + body + struct.pack('>I', zlib.crc32(kind+body))
def apng(frames, dest):
    o = b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB', SIZE, SIZE, 8, 6, 0,0,0)) + chunk(b'acTL', struct.pack('>II', len(frames), 0))
    seq = 0
    for n, f in enumerate(frames):
        o += chunk(b'fcTL', struct.pack('>IIIIIHHBB', seq, SIZE, SIZE, 0, 0, 1, 8, 1, 0)); seq += 1
        z = zlib.compress(f, 9)
        if n == 0: o += chunk(b'IDAT', z)
        else: o += chunk(b'fdAT', struct.pack('>I', seq) + z); seq += 1
    dest.write_bytes(o + chunk(b'IEND', b''))


VIEWS = ("front-right", "back-left", "spin")
FACING = {"south": 0, "east": 90, "north": 180, "west": 270}


def source_of(file):
    if file.startswith("examples/"):
        return EXAMPLES / f"{file.removeprefix('examples/')}.nbt"
    return NBT / f"{file}.nbt"


def render(entry, out):
    """Write the three images for one structure into out/, reusing the cache if nothing changed."""
    global VOX, DIM
    source = source_of(entry['file'])
    key = hashlib.sha256(source.read_bytes() + entry["front"].encode() + RENDER_VERSION.encode()).hexdigest()[:16]
    stem = f"{entry['file'].replace('/', '-')}-{entry['front']}"
    cached = {v: CACHE / f"{stem}-{key}-{v}.png" for v in VIEWS}
    if not all(p.exists() for p in cached.values()):
        print(f"  rendering {entry['name']}...", flush=True)
        CACHE.mkdir(parents=True, exist_ok=True)
        VOX, DIM = load(source)
        start = FACING[entry["front"]] + 45
        angles = [start + 360 * n / FRAMES for n in range(FRAMES)]
        with multiprocessing.get_context("fork").Pool() as pool:
            frames = pool.starmap(frame, [(angle, n * TICKS_PER_SPIN_FRAME) for n, angle in enumerate(angles)])
        stride = SIZE * 4 + 1
        for view, raw in (("front-right", frames[0]), ("back-left", frames[FRAMES // 2])):
            png.write([[tuple(raw[y * stride + 1 + x * 4:y * stride + 5 + x * 4]) for x in range(SIZE)]
                       for y in range(SIZE)], cached[view])
        apng(frames, cached["spin"])
    out.mkdir(parents=True, exist_ok=True)
    names = {}
    for view, path in cached.items():
        names[view] = f"{stem}-{view}.png"
        shutil.copyfile(path, out / names[view])
    return names


def expand(entries):
    """An entry with a `glob` instead of a `file` stands for every template that matches, numbered in order."""
    out = []
    for e in entries:
        if "glob" not in e:
            out.append(e)
            continue
        natural = lambda p: [int(t) if t.isdigit() else t for t in re.split(r"(\d+)", p.as_posix())]
        root = EXAMPLES.parent if e["glob"].startswith("examples/") else NBT
        found = sorted(root.glob(f"{e['glob']}.nbt"), key=natural)
        if not found:
            sys.exit(f"nothing matches {e['glob']!r} under {root}")
        for n, p in enumerate(found, 1):
            rest = {k: v for k, v in e.items() if k != "glob"}
            out.append({"front": "south", **rest, "file": p.relative_to(root).with_suffix("").as_posix(),
                        "name": e["name"] if len(found) == 1 else f"{e['name']} {n}"})
    return out


shown = set()


def section(entry, out, heading):
    import loot
    shown.add(entry["file"])
    chests = [] if entry["file"].startswith("examples/") else loot.sections(loot.for_nbt(entry["file"]))
    if os.environ.get("WIKI_SKIP_STRUCTURES"):
        return [f"{heading} {entry['name']}", "", "_(structure render skipped)_", "", *chests]
    files = render(entry, out / "images/structures")
    labels = {"front-right": "Front right", "back-left": "Back left", "spin": "Rotating"}
    head = "".join(f"<th>{labels[v]}</th>" for v in VIEWS)
    cells = "".join(f'<td align="center"><img src="images/structures/{files[v]}" width="260" alt="{entry["name"]}, {labels[v].lower()}"></td>'
                    for v in VIEWS)
    return [f"{heading} {entry['name']}", "", "<table>", f"<tr>{head}</tr>", f"<tr>{cells}</tr>", "</table>", "", *chests]


def for_page(page):
    config = json.loads((WIKI / "content/structures.json").read_text())
    return expand([e for e in config if e["page"] == page])
