"""Extract 'group' pages (Mushrooms, later Wood, Flowers, ...): per-block facts, sources, drops and recipes."""
import gzip
import json
import re
from collections import defaultdict
from pathlib import Path


def build(ctx, recipes):
    roots, common, root, resolve, fail = ctx["roots"], ctx["common"], ctx["root"], ctx["resolve"], ctx["fail"]
    lang = ctx["lang"]

    def load(kind):
        out = {}
        for r in roots:
            for p in r.glob(f"*/{kind}/**/*.json"):
                rel = p.relative_to(r)
                skip = len(Path(kind).parts) + 1
                out[f"{rel.parts[0]}:{Path(*rel.parts[skip:]).with_suffix('').as_posix()}"] = json.loads(p.read_text())
        return out

    placed, configured = load("worldgen/placed_feature"), load("worldgen/feature")

    def strings(value):
        if isinstance(value, str):
            yield value
        elif isinstance(value, dict):
            for v in value.values():
                yield from strings(v)
        elif isinstance(value, list):
            for v in value:
                yield from strings(v)

    def blocks_in(start):
        found, seen, todo = set(), set(), [start]
        while todo:
            ref = todo.pop()
            if ref in seen:
                continue
            seen.add(ref)
            for defs in (placed, configured):
                for s in strings(defs.get(ref, {})):
                    if s in placed or s in configured:
                        todo.append(s)
                    elif s.startswith("extrabiomes:"):
                        found.add(s)
                        ns, path = s.split(":")
                        for r in roots:
                            nbt = r / ns / "structure" / f"{path}.nbt"
                            if nbt.exists():
                                raw = nbt.read_bytes()
                                if raw[:2] == b"\x1f\x8b":
                                    raw = gzip.decompress(raw)
                                found |= {m.decode() for m in re.findall(rb"extrabiomes:[a-z0-9_]+", raw)}
        return found

    biome_features = defaultdict(set)
    own_biomes = {k: v for k, v in load("worldgen/biome").items() if not ctx["unreleased"](k)}
    for bid, data in own_biomes.items():
        biome_features[bid] |= {f for step in data["features"] for f in step}
    for mod in load("neoforge/biome_modifier").values():
        if mod["type"] != "neoforge:add_features":
            continue
        targets = mod["biomes"] if isinstance(mod["biomes"], list) else [mod["biomes"]]
        features = mod["features"] if isinstance(mod["features"], list) else [mod["features"]]
        for target in targets:
            for bid in (resolve(target[1:]) if target.startswith("#") else [target]):
                biome_features[bid] |= set(features)
    found_in, cache = defaultdict(lambda: {"surface": set(), "caves": set()}), {}
    for bid, features in biome_features.items():
        for f in features:
            if f not in cache:
                cache[f] = blocks_in(f)
            # Cave features are placed by height_range, surface ones by heightmap.
            placement = placed.get(f, {}).get("placement", [])
            where = "caves" if any(p["type"] == "minecraft:height_range" for p in placement) else "surface"
            for block in cache[f]:
                found_in[block][where].add(bid)

    def name(ref):
        ns, path = ref.split(":")
        for kind in ("block", "item", "biome"):
            if f"{kind}.{ns}.{path}" in lang:
                return lang[f"{kind}.{ns}.{path}"]
        return path.replace("_", " ").title()

    loot = load("loot_table")

    def drops(block_id):
        table = loot.get(block_id.replace(":", ":blocks/"))
        if not table:
            return []
        out = []

        def entry(e, otherwise):
            kind = e["type"].removeprefix("minecraft:")
            if kind == "alternatives":
                for i, child in enumerate(e["children"]):
                    entry(child, i > 0)
            elif kind == "item":
                lo = hi = 1
                for m in e.get("modifier", []):
                    if m["type"] == "minecraft:set_count":
                        c = m["count"]
                        lo, hi = (c["min"], c["max"]) if isinstance(c, dict) else (c, c)
                lo, hi = max(0, int(lo)), int(hi)
                text = f"{lo if lo == hi else f'{lo}–{hi}'} × {name(e['name'])}"
                if "can_silk_touch" in json.dumps(e.get("condition", "")):
                    text += " (with Silk Touch)"
                elif otherwise:
                    text += " (otherwise)"
                out.append(text)
            else:
                fail(f"loot table for {block_id}: unsupported entry type {kind!r}")

        for pool in table.get("pools", []):
            for e in pool["entries"]:
                entry(e, False)
        return out

    java = common / "main/java/net/winepicfin/extrabiomes"
    registrations = {m.group(1): m.group(0) for m in
                     re.finditer(r'registerBlock\("(\w+)".*', (java / "block/ModBlocks.java").read_text())}
    # Not every block goes through registerBlock() directly (wood sets use a helper), so list them from lang.
    all_blocks = [m[1] for k in lang if (m := re.fullmatch(r"block\.extrabiomes\.(\w+)", k)) and not ctx["unreleased"](m[1])]
    constants = {}
    for p in java.rglob("*Tuning.java"):
        constants.update(re.findall(r"int (\w+) = (\d+);", p.read_text()))
    flammable = set(re.findall(r"registerFlammable\(ModBlocks\.(\w+)\.get", (root / "ExtraBiomes - Java/fabric/src/main/java/net/winepicfin/extrabiomes/fabric/util/FabricVanillaCompat.java").read_text()))
    textures = common / "main/resources/assets/extrabiomes/textures/block"

    def recipe_uses(r):
        return set(r["ingredient_ids"])

    def tag_members(ref):
        if not ref.startswith("#"):
            return {ref}
        ns, path = ref[1:].split(":")
        out = set()
        for r in roots:
            p = r / ns / "tags/item" / f"{path}.json"
            if p.exists():
                for v in json.loads(p.read_text())["values"]:
                    out |= tag_members(v["id"] if isinstance(v, dict) else v)
        return out

    groups = []
    for config_path in sorted((root / "wiki/content/groups").glob("*.json")):
        config = json.loads(config_path.read_text())
        sections = defaultdict(list)
        for rule in config["sections"]:
            for block in all_blocks:
                m = re.match(rule["match"], block)
                if m:
                    sections[m["name"]].append(block)
        if not sections:
            fail(f"{config_path.name} matches no blocks")
        out = []
        for key, blocks in sorted(sections.items()):
            entries = []
            for block in sorted(blocks, key=lambda b: (len(b), b)):
                bid, reg = f"extrabiomes:{block}", registrations.get(block, "")
                light = re.search(r"lightLevel\(.*?\.([A-Z_]+)\)", reg)
                matches = sorted(textures.rglob(f"{block}.png"))
                entries.append({
                    "id": bid, "name": name(bid),
                    "texture": str(matches[0].relative_to(root)) if matches else None,
                    "light": int(constants[light[1]]) if light else 0,
                    "flammable": block.upper() in flammable,
                    "found_in": {where: sorted(({"id": b, "name": name(b)} for b in ids), key=lambda b: b["name"])
                                 for where, ids in found_in[bid].items()},
                    "biome_total": len(own_biomes),
                    "drops": drops(bid),
                    "made_by": [r for r in recipes if r["result_id"] == bid],
                    "used_in": [r for r in recipes if any(bid in tag_members(i) for i in recipe_uses(r))],
                })
            out.append({"title": entries[0]["name"], "blocks": entries})
        groups.append({"title": config["title"], "intro": config["intro"], "sections": out})
    return groups
