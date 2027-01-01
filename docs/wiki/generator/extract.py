#!/usr/bin/env python3
"""Read the mod's data and write renderer-neutral JSON to wiki/build/data.json.

Nothing in here knows about GitHub Wiki, Pages or wiki.gg; that belongs in a render_*.py.
"""
import json
import re
import subprocess
import sys
from collections import defaultdict
from pathlib import Path

import groups as group_pages

import vanilla_worldgen

ROOT = Path(__file__).resolve().parents[3]
COMMON = ROOT / "ExtraBiomes - Java/common/src"
DATA_ROOTS = [COMMON / "main/resources/data", COMMON / "generated/resources/data"]
LANG = COMMON / "main/resources/assets/extrabiomes/lang/en_us.json"
MODIFIERS = ROOT / ("ExtraBiomes - Java/neoforge/src/main/java/net/winepicfin/extrabiomes/"
                    "neoforge/worldgen/ModBiomeModifiers.java")
TUNING = COMMON / "main/java/net/winepicfin/extrabiomes/worldgen/MobSpawnWeightTuning.java"
OUT = ROOT / "docs/wiki/build/data.json"


def beta_info(lang):
    """Anything with a name in en_us.json now that didn't have one at the last full Java release is beta."""
    tags = subprocess.check_output(["git", "-C", str(ROOT), "tag", "-l", "Java-v*"], text=True).split()
    releases = [(tuple(map(int, m[1].split("."))), t) for t in tags if (m := re.fullmatch(r"Java-v([\d.]+)", t))]
    if not releases:
        fail("no full-release tags (Java-vX.Y.Z) found, so beta content can't be detected. Try `git fetch --tags`")
    tag = max(releases)[1]
    old = json.loads(subprocess.check_output(["git", "-C", str(ROOT), "show", f"{tag}:{LANG.relative_to(ROOT).as_posix()}"]))

    def ids(names):
        return {"extrabiomes:" + m[1] for k in names
                if (m := re.fullmatch(r"(?:biome|block|item|entity)\.extrabiomes\.(\w+)", k))}

    return tag.removeprefix("Java-v"), ids(lang) - ids(old)


def fail(msg):
    sys.exit(f"extract.py: {msg}")


def load_tags():
    raw = defaultdict(set)
    for root in DATA_ROOTS:
        for path in root.glob("*/tags/worldgen/biome/**/*.json"):
            rel = path.relative_to(root)
            tag = f"{rel.parts[0]}:{Path(*rel.parts[4:]).with_suffix('').as_posix()}"
            for value in json.loads(path.read_text())["values"]:
                raw[tag].add(value["id"] if isinstance(value, dict) else value)

    def resolve(tag, stack=()):
        out = set()
        for value in raw.get(tag, ()):
            if not value.startswith("#"):
                out.add(value)
            elif value[1:] not in stack:
                out |= resolve(value[1:], stack + (tag,))
        return out

    return raw, resolve


def tag_id(expr):
    if expr == "IS_OVERWORLD":
        return "minecraft:is_overworld"
    # A modifier aimed at one biome directly (HolderSet.direct(biomes.getOrThrow(ModBiomes.X))) is
    # its own single-value set rather than a tag.
    if expr.startswith("ModBiomes."):
        return f"extrabiomes:{expr[len('ModBiomes.'):].lower()}"
    for prefix, namespace in [("ModTags.Biomes.", "extrabiomes"), ("BiomeTags.", "minecraft"),
                              ("Tags.Biomes.", "c")]:
        if expr.startswith(prefix):
            return f"{namespace}:{expr[len(prefix):].lower()}"
    fail(f"don't know which biome tag {expr!r} is")


def target_id(expr):
    if expr.startswith("ModBiomes."):
        return f"extrabiomes:{expr.removeprefix('ModBiomes.').lower()}"
    return tag_id(expr)


def modifier_additions():
    """Spawns and features that are added by tag in Java rather than baked into biome JSON."""
    src = MODIFIERS.read_text()
    constants = {k: int(v) for k, v in re.findall(r"int (\w+) = (\d+);", TUNING.read_text())}

    def number(token):
        token = token.removeprefix("MobSpawnWeightTuning.")
        return int(token) if token.isdigit() else constants[token]

    spawn_re = re.compile(
        r"singleSpawn\(\s*biomes\.getOrThrow\(([\w.]+)\),\s*new Weighted<>\(new MobSpawnSettings\."
        r"SpawnerData\(ModEntities\.(\w+)\.get\(\), UniformInt\.of\(([\w.]+), ([\w.]+)\)\), ([\w.]+)\)")
    spawns = [(tag_id(t), f"extrabiomes:{e.lower()}", number(lo), number(hi), number(w))
              for t, e, lo, hi, w in spawn_re.findall(src)]
    if len(spawns) != src.count(".singleSpawn("):
        fail(f"parsed {len(spawns)} of {src.count('.singleSpawn(')} spawn modifiers in {MODIFIERS.name}")

    feature_re = re.compile(
        r"new BiomeModifiers\.AddFeaturesBiomeModifier\(\s*(?:HolderSet\.direct\(\s*)?"
        r"biomes\.getOrThrow\(([\w.]+)\)\s*\)?,\s*HolderSet\.direct\((.*?)\),\s*GenerationStep", re.S)
    features = []
    for tag, body in feature_re.findall(src):
        for key in re.findall(r"\.(\w+?)(?:_PLACED)?(?:_KEY)?\)", body):
            if key != "getOrThrow":
                features.append((target_id(tag), key.lower()))
    if len(feature_re.findall(src)) != src.count("new BiomeModifiers.AddFeaturesBiomeModifier("):
        fail(f"couldn't parse every feature modifier in {MODIFIERS.name}")
    return spawns, features


def count_range(count):
    if isinstance(count, int):
        return count, count
    if count.get("type") == "minecraft:uniform":
        return count["min_inclusive"], count["max_inclusive"]
    fail(f"unknown spawn count format: {count}")


COOKING = {"smelting", "blasting", "smoking", "campfire_cooking"}


def ingredient_ids(data):
    todo = [data.get("key", {}), data.get("ingredients", []), data.get("ingredient", [])]
    while todo:
        value = todo.pop()
        if isinstance(value, str):
            yield value
        elif isinstance(value, dict):
            todo += value.values()
        else:
            todo += value


def load_recipes(lang):
    def name(ref):
        if ref.startswith("#"):
            return "Any " + ref.split(":", 1)[1].split("/")[-1].replace("_", " ").title()
        ns, path = ref.split(":", 1)
        for kind in ("item", "block"):
            found = lang.get(f"{kind}.{ns}.{path.replace('/', '.')}")
            if found:
                return re.sub("\u00a7.", "", found)
        if ns == "extrabiomes":
            print(f"warning: {ref} has no name in en_us.json", file=sys.stderr)
        return path.replace("_", " ").title()

    def ingredient(value):
        if isinstance(value, str):
            return name(value)
        if isinstance(value, list):
            return " or ".join(ingredient(v) for v in value)
        fail(f"unknown ingredient format: {value}")

    def first_id(value):
        return first_id(value[0]) if isinstance(value, list) else value

    recipes = []
    for root in DATA_ROOTS:
        for path in sorted(root.glob("*/recipe/**/*.json")):
            data = json.loads(path.read_text())
            kind = data["type"].removeprefix("minecraft:")
            result = data["result"]
            r = {"file": path.stem, "type": kind, "result": name(result["id"]),
                 "result_id": result["id"], "count": result.get("count", 1),
                 "ingredient_ids": sorted(set(ingredient_ids(data)))}
            if kind == "crafting_shaped":
                keys = {k: ingredient(v) for k, v in data["key"].items()}
                r["grid"] = [[None if c == " " else keys[c] for c in row] for row in data["pattern"]]
                r["grid_ids"] = [[None if c == " " else first_id(data["key"][c]) for c in row]
                                 for row in data["pattern"]]
            elif kind == "crafting_shapeless":
                r["ingredients"] = [ingredient(i) for i in data["ingredients"]]
                r["input_ids"] = [first_id(i) for i in data["ingredients"]]
            elif kind == "stonecutting":
                r["ingredients"] = [ingredient(data["ingredient"])]
                r["input_ids"] = [first_id(data["ingredient"])]
            elif kind in COOKING:
                r["ingredients"] = [ingredient(data["ingredient"])]
                r["input_ids"] = [first_id(data["ingredient"])]
                r["seconds"] = data["cookingtime"] / 20
                r["experience"] = data["experience"]
            else:
                fail(f"{path.name}: unsupported recipe type {kind!r}")
            recipes.append(r)
    return recipes


def main():
    lang = json.loads(LANG.read_text())
    release, beta = beta_info(lang)
    raw_tags, resolve = load_tags()
    added_spawns, added_features = modifier_additions()
    # The spawn category isn't in the modifier, it comes from the entity's registration.
    categories = {}
    entities = (COMMON / "main/java/net/winepicfin/extrabiomes/entity/ModEntities.java").read_text()
    for _, mob, *_ in added_spawns:
        name = mob.split(":")[1]
        m = re.search(rf'"{name}".{{0,300}}?MobCategory\.(\w+)', entities, re.S)
        if not m:
            fail(f"can't find the MobCategory for {mob}")
        categories[mob] = m.group(1).lower()

    biomes = {}
    biome_dir = COMMON / "generated/resources/data/extrabiomes/worldgen/biome"
    for path in sorted(biome_dir.glob("*.json")):
        data = json.loads(path.read_text())
        bid = f"extrabiomes:{path.stem}"
        spawns = defaultdict(list)
        baked = data["attributes"].get("minecraft:gameplay/natural_mob_spawns", {})
        for category, entries in baked.get("argument", {}).get("spawns_by_category", {}).items():
            for e in entries:
                lo, hi = count_range(e["count"])
                spawns[category].append({"id": e["type"], "min": lo, "max": hi, "weight": e["weight"]})
        for tag, mob, lo, hi, weight in added_spawns:
            if bid in resolve(tag):
                spawns[categories[mob]].append({"id": mob, "min": lo, "max": hi, "weight": weight})

        features = {f.split(":", 1)[1] for step in data["features"] for f in step
                    if f.startswith("extrabiomes:")}
        features |= {f for tag, f in added_features if bid == tag or bid in resolve(tag)}
        key = f"biome.extrabiomes.{path.stem}"
        if key not in lang:
            fail(f"{bid} has no name in en_us.json")
        biomes[path.stem] = {
            "id": bid, "name": lang[key], "beta": bid in beta,
            "temperature": data["temperature"], "downfall": data["downfall"],
            "precipitation": data["has_precipitation"],
            "colors": {**{k.removesuffix("_color"): v for k, v in data["effects"].items() if k.endswith("_color")},
                       **{k.split("/")[1].removesuffix("_color"): v for k, v in data["attributes"].items()
                          if k in ("minecraft:visual/sky_color", "minecraft:visual/fog_color")}},
            "spawns": dict(spawns), "features": sorted(features),
            "vanilla_features": sorted({f.removeprefix("minecraft:") for step in data["features"] for f in step
                                        if f.startswith("minecraft:")}),
            "vanilla_structures": vanilla_worldgen.structures_in(bid, raw_tags),
            "tags": sorted(t for t in raw_tags if bid in resolve(t)),
        }

    mobs = {s["id"] for b in biomes.values() for es in b["spawns"].values() for s in es}
    names = {}
    for mob in mobs:
        ns, name = mob.split(":")
        names[mob] = lang.get(f"entity.{ns}.{name}", name.replace("_", " ").title())
    recipes = load_recipes(lang)
    for r in recipes:
        r["beta"] = not beta.isdisjoint([r["result_id"], *r["ingredient_ids"]])
    groups = group_pages.build({"roots": DATA_ROOTS, "common": COMMON, "root": ROOT, "lang": lang,
                                "resolve": resolve, "fail": fail, "beta": beta}, recipes)
    OUT.parent.mkdir(parents=True, exist_ok=True)
    OUT.write_text(json.dumps({"biomes": biomes, "entity_names": names, "recipes": recipes, "groups": groups, "release": release}, indent=2, sort_keys=True))
    print(f"{len(biomes)} biomes, {len(recipes)} recipes -> {OUT.relative_to(ROOT)}")


if __name__ == "__main__":
    main()
