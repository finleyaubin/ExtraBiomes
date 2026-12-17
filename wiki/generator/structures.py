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

import icons
import png

WIKI = Path(__file__).resolve().parents[1]
ROOT = WIKI.parent
NBT = ROOT / "ExtraBiomes - Java/common/src/main/resources/data/extrabiomes/structure"
EXAMPLES = WIKI / "content/examples"
CACHE = WIKI / "build/structure-cache"
VOX = DIM = None
RENDER_VERSION = "1"  # bump to re-render everything after a change to how structures are drawn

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

SKIP = re.compile(r'air$|structure_void|jigsaw|tripwire|redstone_wire|^create:|water$|_button$|lever|_sign$|_candle$|string')
TINT = {'leaves': (0x59,0xAE,0x30), 'vine': (0x59,0xAE,0x30), 'grass_block': (0x91,0xBD,0x59)}
MOD_TINT = {'larch_leaves': (0xED,0xB4,0x2B)}
missing = set()


def tinted(tex, c):
    return [[(p[0]*c[0]//255, p[1]*c[1]//255, p[2]*c[2]//255, p[3]) for p in row] for row in tex]


def vanilla_tex(name, face):
    f = icons.VANILLA / "blocks" / f"{name}_{face}.png"
    return png.read(f) if f.exists() else None

# Blocks drawn from the boxes of their real block model, with the vanilla texture that model uses.
MODELLED = {'extrabiomes:pebble_block': 'minecraft:stone', 'extrabiomes:mossy_pebble_block': 'minecraft:mossy_cobblestone'}


def model_boxes(name, p):
    ns, n = name.split(':')
    states = next(f for root in icons.ASSETS if (f := root / ns / 'blockstates' / f'{n}.json').exists())
    variants = json.loads(states.read_text())['variants']
    model = icons.model(variants[','.join(f'{k}={v}' for k, v in sorted(p.items()))]['model'])
    return [tuple(c / 16 for c in (*e['from'], *e['to'])) for e in model['elements']]


def textures_for(name):
    name = MODELLED.get(name, name)
    ns, n = name.split(':')
    if ns == 'extrabiomes':
        base = re.sub(r'_(stairs|slab|fence)$', '', n)
        for cand in (n, base, base + '_planks', base + 's'):
            try:
                t = icons.model(f'extrabiomes:block/{cand}').get('textures', {})
            except FileNotFoundError:
                continue
            pick = lambda *ks: next((t[k] for k in ks if k in t), None)
            top, side = pick('top','end','all','texture','particle'), pick('side','all','texture','particle')
            if top and side:
                try: found = icons.texture(top), icons.texture(side)
                except FileNotFoundError: continue
                return tuple(tinted(tx, MOD_TINT[n]) for tx in found) if n in MOD_TINT else found
        hits = sorted((icons.ASSETS[0]/'extrabiomes/textures/block').rglob(f'{n}.png')) or sorted((icons.ASSETS[0]/'extrabiomes/textures/block').rglob(f'{n}_bottom.png'))
        if hits: return (png.read(hits[0]),)*2
    else:
        r = (vanilla_tex(n, 'top'), vanilla_tex(n, 'side'))
        if r[0] and r[1]:
            for k, c in TINT.items():
                if k in n:
                    r = (tinted(r[0], c), r[1] if k == 'grass_block' else tinted(r[1], c))
            return r
    missing.add(name)
    grey = [[(160,160,160,255)]]
    return grey, grey

def boxes_for(name, p):
    if name in MODELLED: return model_boxes(name, p)
    if name.endswith('_bed'): return [(0,0,0,1,.5625,1)]
    if name.endswith('_slab'):
        t = p.get('type', 'bottom')
        return [(0,0,0,1,.5,1)] if t == 'bottom' else [(0,.5,0,1,1,1)] if t == 'top' else [(0,0,0,1,1,1)]
    if name.endswith('_stairs'):
        top = p.get('half') == 'top'
        a, b = ((.5,1),(0,.5)) if top else ((0,.5),(.5,1))
        x0,x1,z0,z1 = {'north':(0,1,0,.5),'south':(0,1,.5,1),'west':(0,.5,0,1),'east':(.5,1,0,1)}[p.get('facing','north')]
        return [(0,a[0],0,1,a[1],1), (x0,b[0],z0,x1,b[1],z1)]
    if re.search(r'fence$|_pane$|chain$|end_rod|lightning_rod|lantern|_wall$', name):
        return [(.35,0,.35,.65,1,.65)]
    if re.search(r'carpet$|pressure_plate$|rail$', name): return [(0,0,0,1,.08,1)]
    if re.search(r'trapdoor$', name): return [(0,0,0,1,.19,1)]
    if re.search(r'door$', name): return [(0,0,0,1,1,.19)]
    if name.endswith('snow'): return [(0,0,0,1,.125*int(p.get('layers',1)),1)]
    return [(0,0,0,1,1,1)]

SIZE, FRAMES = 320, 36
def load(path):
    raw = Path(path).read_bytes()
    if raw[:2] == b'\x1f\x8b': raw = gzip.decompress(raw)
    d = parse(raw)
    pal = [(x.get('Name') or x.get('id'), x.get('Properties') or x.get('properties') or {}) for x in (d.get('palette') or d['palettes'][0])]
    kinds = [None if SKIP.search(n) else (boxes_for(n, p), textures_for(n)) for n, p in pal]
    vox = {tuple(b['pos']): kinds[b['state']] for b in d['blocks'] if kinds[b['state']]}
    lo = [min(k[i] for k in vox) for i in range(3)]
    vox = {tuple(k[i]-lo[i] for i in range(3)): v for k, v in vox.items()}
    return vox, [max(k[i] for k in vox)+1 for i in range(3)]

def frame(degrees):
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
            col = (0,0,0,0)
            if t0 < t1:
                pt = [o[i] + (t0+1e-6)*ray[i] for i in range(3)]
                cell = [min(dim[i]-1, max(0, int(math.floor(pt[i])))) for i in range(3)]
                step = [1 if r > 0 else -1 for r in ray]
                nxt = [(cell[i] + (step[i] > 0) - o[i]) / ray[i] for i in range(3)]
                dt = [abs(1/r) for r in ray]
                while 0 <= cell[0] < dim[0] and 0 <= cell[1] < dim[1] and 0 <= cell[2] < dim[2]:
                    k = vox.get((cell[0], cell[1], cell[2]))
                    if k:
                        best = None
                        for bx in k[0]:
                            near, fa, axis = -1e9, 1e9, 0
                            for i in range(3):
                                a, b = (cell[i]+bx[i]-o[i])/ray[i], (cell[i]+bx[i+3]-o[i])/ray[i]
                                if a > b: a, b = b, a
                                if a > near: near, axis = a, i
                                fa = min(fa, b)
                            if near < fa and (best is None or near < best[0]): best = (near, axis)
                        if best:
                            t, axis = best
                            q = [min(.9999, max(0, o[i] + t*ray[i] - cell[i])) for i in range(3)]
                            top, side = k[1]
                            tex, a, b, sh = [(side, q[2], 1-q[1], .62), (top, q[0], q[2], 1.0 if ray[1] < 0 else .5), (side, q[0], 1-q[1], .8)][axis]
                            w = len(tex[0]); r_, g_, b_, al = tex[int(b*w)][int(a*w)]
                            if al > 60:
                                col = (int(r_*sh), int(g_*sh), int(b_*sh), 255); break
                    i = 0 if nxt[0] < nxt[1] and nxt[0] < nxt[2] else 1 if nxt[1] < nxt[2] else 2
                    cell[i] += step[i]; nxt[i] += dt[i]
            buf += bytes(col)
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
        missing.clear()
        VOX, DIM = load(source)
        if missing:
            print(f"  warning: no texture for {', '.join(sorted(missing))} (drawn grey)")
        start = FACING[entry["front"]] + 45
        angles = [start + 360 * n / FRAMES for n in range(FRAMES)]
        with multiprocessing.get_context("fork").Pool() as pool:
            frames = pool.map(frame, angles)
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
