"""Extract 'group' pages (Mushrooms, wood sets, ...): per-block facts, sources, drops and recipes.

Each file in wiki/content/groups/ is one page. Every block named in en_us.json must land on exactly one of them,
except the ids in SKIP.
"""
import gzip
import json
import re
from collections import defaultdict
from pathlib import Path

SKIP = {
    "air_block": "lang key only; no block is registered with this id",
    "mystic_stripped_log": "stale lang key; the registered block is stripped_mystic_log",
    **{f"{size}_{kind}": "stale lang key; pebble piles are one block (pebble_block / mossy_pebble_block) with a size state"
       for size in ("small", "medium", "large") for kind in ("pebble", "mossy_pebble")},
}
# Lang keys that don't match the id the block is registered under.
LANG_TO_ID = {"goo": "goo_block"}
# Top-level folder under data/extrabiomes/structure/ -> what a player would call it. Folders not listed
# here are placed by features, which found_in already covers.
STRUCTURES = {"desert_temple": "Desert temples", "sky_city": "Sky City",
              "the_netherlands": "Windmills", "pirate_village": "Pirate villages", "pirate_cove": "Pirate coves", "floating_jungle": "Floating Jungle structures"}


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
            for k, v in value.items():
                # A block named in a condition is one the feature looks for, not one it places.
                if k in ("predicate", "target", "would_survive") or "would_survive" in str(value.get("type", "")):
                    continue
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
    own_biomes = load("worldgen/biome")
    for bid, data in own_biomes.items():
        biome_features[bid] |= {f for step in data["features"] for f in step}
    modifiers = sorted(load("neoforge/biome_modifier").values(), key=lambda m: m["type"] == "neoforge:remove_features")
    for mod in modifiers:
        if mod["type"] not in ("neoforge:add_features", "neoforge:remove_features"):
            continue
        targets = mod["biomes"] if isinstance(mod["biomes"], list) else [mod["biomes"]]
        features = mod["features"] if isinstance(mod["features"], list) else [mod["features"]]
        for target in targets:
            for bid in (resolve(target[1:]) if target.startswith("#") else [target]):
                if mod["type"] == "neoforge:add_features":
                    biome_features[bid] |= set(features)
                else:
                    biome_features[bid] -= set(features)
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
                return re.sub("\u00a7.", "", lang[f"{kind}.{ns}.{path}"])
        return path.replace("_", " ").title()

    loot = load("loot_table")

    def conditions(c, block_id):
        """Player-facing notes for a loot condition."""
        if c is None:
            return []
        if isinstance(c, str):
            c = {"type": c}
        kind = c["type"].removeprefix("minecraft:")
        if kind == "tool/can_silk_touch":
            return ["with Silk Touch"]
        if kind == "tool/can_shear":
            return ["with shears"]
        if kind == "survives_explosion":
            return []
        if kind == "any_of":
            terms = [n for t in c["terms"] for n in conditions(t, block_id)]
            return ["with " + " or ".join(t.removeprefix("with ") for t in terms)]
        if kind == "all_of":
            return [n for t in c["terms"] for n in conditions(t, block_id)]
        if kind == "inverted":
            return ["without " + n.removeprefix("with ") for n in conditions(c["term"], block_id)]
        if kind == "table_bonus":
            return [f"{c['chances'][0] * 100:g}% chance, higher with Fortune"]
        if kind == "match_block":
            state = c.get("state", {})
            if state == {"half": "lower"}:
                return []
            if set(state) == {"size"}:
                return [f"from a pile of {state['size']}"]
            if state == {"type": "double"}:
                return ["from a double slab"]
        fail(f"loot table for {block_id}: unsupported condition {c}")

    def drops(block_id):
        table = loot.get(block_id.replace(":", ":blocks/"))
        if not table:
            return []
        out = []

        def amount(lo, hi):
            lo, hi = max(0, int(lo)), int(hi)
            return str(lo) if lo == hi else f"{lo}–{hi}"

        def entry(e, otherwise, inherited):
            kind = e["type"].removeprefix("minecraft:")
            notes = inherited + conditions(e.get("condition"), block_id)
            if kind == "alternatives":
                for i, child in enumerate(e["children"]):
                    entry(child, i > 0, notes)
            elif kind == "item":
                count, extra, fortune = "1", [], False
                modifiers = e.get("modifier", [])
                for m in modifiers if isinstance(modifiers, list) else [modifiers]:
                    if m["type"] == "minecraft:set_count":
                        c = m["count"]
                        n = amount(c["min"], c["max"]) if isinstance(c, dict) else amount(c, c)
                        if "condition" in m:
                            extra += [f"{n} {w}" for w in conditions(m["condition"], block_id)]
                        else:
                            count = n
                    elif m["type"] == "minecraft:apply_bonus":
                        fortune = True
                if otherwise and not notes:
                    notes = ["otherwise"]
                if fortune:
                    notes = notes + ["more with Fortune"]
                notes += extra
                text = f"{count} × {name(e['name'])}"
                out.append(text + (f" ({'; '.join(notes)})" if notes else ""))
            else:
                fail(f"loot table for {block_id}: unsupported entry type {kind!r}")

        for pool in table.get("pools", []):
            for e in pool["entries"]:
                entry(e, False, conditions(pool.get("condition"), block_id))
        return out

    java = common / "main/java/net/winepicfin/extrabiomes"
    modblocks = (java / "block/ModBlocks.java").read_text()
    registrations = {m.group(1): m.group(0) for m in re.finditer(r'registerBlock\("(\w+)".*', modblocks)}
    # Not every block goes through registerBlock() directly (wood sets use a helper), so list them from lang.
    named = [m[1] for k in lang if (m := re.fullmatch(r"block\.extrabiomes\.(\w+)", k))]
    lang_keys = {LANG_TO_ID.get(k, k): k for k in named if k not in SKIP}
    all_blocks = list(lang_keys)

    def display(block):
        return re.sub("\u00a7.", "", lang[f"block.extrabiomes.{lang_keys[block]}"])

    constants = {}
    for p in java.rglob("*Tuning.java"):
        constants.update(re.findall(r"int (\w+) = (\d+);", p.read_text()))

    def flammable_list(path):
        src = (root / "ExtraBiomes - Java" / path).read_text()
        return {b.lower() for b in re.findall(r"registerFlammable\(ModBlocks\.(\w+)\.get", src)}

    fabric = flammable_list("fabric/src/main/java/net/winepicfin/extrabiomes/fabric/util/FabricVanillaCompat.java")
    neoforge = flammable_list("neoforge/src/main/java/net/winepicfin/extrabiomes/neoforge/util/ModVanillaCompat.java")
    # On NeoForge every log block is a ModLogs, which overrides isFlammable() to true.
    log_class = (root / "ExtraBiomes - Java/neoforge/src/main/java/net/winepicfin/extrabiomes/neoforge/block/custom/ModLogs.java").read_text()
    if re.search(r"isFlammable\(.*?\{\s*return true;", log_class, re.S):
        neoforge |= set(re.findall(r'registerBlock\("(\w+)", \(\) -> ExtraBiomesExpectPlatform\.createLogBlock', modblocks))

    def flammable(block):
        return {(True, True): "Yes", (True, False): "Fabric only", (False, True): "NeoForge only",
                (False, False): "No"}[block in fabric, block in neoforge]

    # Blocks placed as terrain never appear in a feature, only in the surface rules.
    rules = (java / "worldgen/biomes/surface/ModSurfaceRules.java").read_text()
    rule_blocks = {m[1]: m[2].lower() for m in
                   re.finditer(r"MaterialRule (\w+) = makeStateRule\([\w.]*ModBlocks\.(\w+)\.get\(\)\)", rules)}
    body = rules[rules.index("makeRules(HolderGetter<Biome> biomes)"):]
    for chunk in body.split("MaterialRules.isBiome(biomes, ModBiomes.")[1:]:
        biome = "extrabiomes:" + re.match(r"\w+", chunk)[0].lower()
        chunk = chunk.split("\n    }\n")[0]
        for constant, block in rule_blocks.items():
            if re.search(rf"\b{constant}\b", chunk):
                found_in[f"extrabiomes:{block}"]["surface"].add(biome)

    structures_with = defaultdict(set)
    for r in roots:
        base = r / "extrabiomes/structure"
        for p in base.rglob("*.nbt"):
            label = STRUCTURES.get(p.relative_to(base).parts[0])
            if not label:
                continue
            raw = p.read_bytes()
            if raw[:2] == b"\x1f\x8b":
                raw = gzip.decompress(raw)
            for m in set(re.findall(rb"extrabiomes:[a-z0-9_]+", raw)):
                structures_with[m.decode()].add(label)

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

    groups, placed_on = [], {}
    for config_path in sorted((root / "docs/wiki/content/groups").glob("*.json")):
        config = json.loads(config_path.read_text())
        sections = {}
        for rule in config["sections"]:
            for block in all_blocks:
                m = re.fullmatch(rule["match"], block)
                if m:
                    if block in placed_on:
                        fail(f"{block} is matched by both {placed_on[block]} and {config_path.name}")
                    placed_on[block] = config_path.name
                    sections.setdefault(rule.get("title") or m["name"], []).append(block)
        if not sections:
            fail(f"{config_path.name} matches no blocks")
        out = []
        ordered = sections.items() if "title" in config["sections"][0] else sorted(sections.items())
        for key, blocks in ordered:
            entries = []
            for block in sorted(blocks, key=lambda b: (len(b), b)):
                bid, reg = f"extrabiomes:{block}", registrations.get(block, "")
                light = re.search(r"lightLevel\(.*?\.([A-Z_]+)\)", reg)
                matches = sorted(textures.rglob(f"{block}.png"))
                # A block can be handled as a differently named item (pebble piles, goo buckets).
                item = config.get("items", {}).get(block, bid)
                where_found = {w: set(ids) for w, ids in found_in[bid].items()}
                for where, ids in config.get("found", {}).get(block, {}).items():
                    where_found.setdefault(where, set()).update(ids)
                entries.append({
                    "id": bid, "name": display(block), "item": item,
                    "beta": f"extrabiomes:{lang_keys[block]}" in ctx["beta"],
                    "texture": str(matches[0].relative_to(root)) if matches else None,
                    "light": int(constants[light[1]]) if light else 0,
                    "flammable": flammable(block),
                    "found_in": {where: sorted(({"id": b, "name": name(b)} for b in where_found.get(where, ())), key=lambda b: b["name"])
                                 for where in ("surface", "caves")},
                    "structures": sorted(structures_with[bid]),
                    "biome_total": len(own_biomes),
                    "drops": drops(bid),
                    "made_by": [r for r in recipes if r["result_id"] in (bid, item)],
                    "used_in": [r for r in recipes if any({bid, item} & tag_members(i) for i in recipe_uses(r))],
                })
            title = key if "title" in config["sections"][0] else entries[0]["name"]
            out.append({"title": title, "blocks": entries})
        groups.append({"title": config["title"], "intro": config["intro"], "sections": out,
                       **{k: config[k] for k in ("parent", "order", "style", "blurb", "photos")}})
    missing = sorted(set(all_blocks) - set(placed_on))
    if missing:
        fail(f"blocks on no page in wiki/content/groups/: {', '.join(missing)}")
    return groups
