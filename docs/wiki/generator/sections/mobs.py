"""Mobs > category pages > one page per living entity, read from the mod's source, loot tables and spawns."""
import json
import re
import subprocess

import extract
import mob_models
import viewer
from site_model import Page

WIKI = extract.ROOT / "docs/wiki"
JAVA = extract.COMMON / "main/java/net/winepicfin/extrabiomes"

# MobCategory in ModEntities.java -> category page
CATEGORIES = {
    "CREATURE": ("Passive Mobs", "Mobs registered in the creature spawn category."),
    "MONSTER": ("Hostile Mobs", "Mobs registered in the monster spawn category."),
    "WATER_AMBIENT": ("Water Mobs", "Mobs registered in the water ambient spawn category, which they share with fish. "
                      "Piranhas are hostile, and jellyfish sting anyone who touches them."),
}

# Items that belong on a mob's page, besides its drops and spawn egg.
RELATED = {
    "puckoo": ["mossy_pebble", "pebble"],
    "worm": ["worm", "bait"],
    "treefrog": ["frogs_legs", "cooked_frogs_legs", "frog_helmet"],
    "jellyfish": ["jellyfishing_net_empty", "jellyfishing_net_full", "jellyfish_jam_bottle"],
    "piranha": ["piranha", "cooked_piranha", "bait", "worm"],
    "harpy": ["razor_feather", "diamond_razor_feather", "netherite_razor_feather"],
}

# Members of loader/vanilla tags that the mod references but doesn't list in its own data.
EXTERNAL_TAGS = {"c:is_mushroom": ["minecraft:mushroom_fields"]}

OVERWORLD = "minecraft:is_overworld"


def clean(name):
    return re.sub("\u00a7.", "", name)


def title_id(ref):
    return ref.split(":", 1)[1].replace("_", " ").title()


def registered():
    """[(id, MobCategory, width, height)] for every living entity the mod registers."""
    src = (JAVA / "entity/ModEntities.java").read_text()
    found = re.findall(r'ENTITIES\.register\("(\w+)",\s*\(\) -> EntityType\.Builder\.of\((\w+)::new, MobCategory\.(\w+)\)'
                       r"\.sized\(([\d.]+)f, ([\d.]+)f\)", src)
    return [(mob, cls, cat, float(w), float(h)) for mob, cls, cat, w, h in found if cat != "MISC"]


def constants(cls):
    path = JAVA / f"entity/custom/{cls}.java"
    if not path.exists():
        return {}
    return {k: float(v) for k, v in re.findall(r"(?:double|float|int) (\w+) = ([\d.]+)F?;", path.read_text())}


def attributes(cls):
    """Attributes given as a literal or a *Tuning constant in createAttributes(); anything computed is left out."""
    src = (JAVA / f"entity/custom/{cls}.java").read_text()
    out = {}
    for name, value in re.findall(r"\.add\(Attributes\.(\w+), ([\w.]+)\)", src):
        if re.fullmatch(r"[\d.]+", value):
            out[name] = float(value)
        elif m := re.fullmatch(r"(\w+Tuning)\.(\w+)", value):
            out[name] = constants(m[1])[m[2]]
    return out


def hp(value):
    return f"{value:g} ({value / 2:g} ♥)"


def stats(mob, cls, w, h):
    a = attributes(cls)
    rows = []
    if mob == "piranha":
        t = constants("PiranhaTuning")
        rows += [("Health", f"{t['HEALTH_AT_MIN_SCALE']:g}–{t['HEALTH_AT_MAX_SCALE']:g}, depending on size"),
                 ("Attack damage", f"{t['ATTACK_DAMAGE_AT_MIN_SCALE']:g}–{t['ATTACK_DAMAGE_AT_MAX_SCALE']:g}, depending on size")]
    else:
        if "MAX_HEALTH" in a:
            rows.append(("Health", hp(a["MAX_HEALTH"])))
        if "ATTACK_DAMAGE" in a:
            rows.append(("Attack damage", f"{a['ATTACK_DAMAGE']:g}"))
    if "ATTACK_KNOCKBACK" in a:
        rows.append(("Attack knockback", f"{a['ATTACK_KNOCKBACK']:g}"))
    if "KNOCKBACK_RESISTANCE" in a:
        rows.append(("Knockback resistance", f"{a['KNOCKBACK_RESISTANCE']:.0%}"))
    # Puckoos roll their own speed on spawn, and piranhas' value is on a swimming-specific scale.
    if "MOVEMENT_SPEED" in a and mob not in ("puckoo", "piranha"):
        rows.append(("Movement speed", f"{a['MOVEMENT_SPEED']:g}"))
    if "FLYING_SPEED" in a:
        rows.append(("Flying speed", f"{a['FLYING_SPEED']:g}"))
    if "FOLLOW_RANGE" in a:
        rows.append(("Follow range", f"{a['FOLLOW_RANGE']:g} blocks"))
    size = f"{w:g} wide × {h:g} tall (blocks)"
    rows.append(("Hitbox", size + (", at normal size" if mob == "piranha" else "")))
    return rows


def size(lo, hi):
    return str(lo) if lo == hi else f"{lo}–{hi}"


def spawns(ctx, mob, additions, resolve):
    mine = [a for a in additions if a[1] == f"extrabiomes:{mob}"]
    lines = ["## Spawning", ""]
    if not mine and not any(e["id"] == f"extrabiomes:{mob}" for b in ctx.data["biomes"].values()
                            for es in b["spawns"].values() for e in es):
        return lines + ["No natural biome spawns.", ""]

    modded = {}
    for b in ctx.data["biomes"].values():
        for es in b["spawns"].values():
            for e in es:
                if e["id"] == f"extrabiomes:{mob}":
                    modded.setdefault((size(e["min"], e["max"]), e["weight"]), []).append(b)

    def biome_link(b):
        return f"[{b['name']}]({ctx.link(b['name'])})" + (" `Beta`" if b["beta"] else "")

    lines += ["### ExtraBiomes biomes", ""]
    if not modded:
        lines += ["None.", ""]
    elif mine and all(a[0] == OVERWORLD for a in mine):
        (group, weight), found = next(iter(modded.items()))
        ids = {b["id"] for b in found}
        missing = [b for b in ctx.data["biomes"].values() if b["id"] not in ids]
        text = f"Every ExtraBiomes biome"
        if missing:
            text += " except " + ", ".join(biome_link(b) for b in missing)
        lines += [f"{text}. Group size {group}, weight {weight}.", ""]
    else:
        lines += ["| Biome | Group size | Weight |", "|---|---:|---:|"]
        rows = [(b, group, weight) for (group, weight), found in modded.items() for b in found]
        for b, group, weight in sorted(rows, key=lambda r: (r[0]["name"], r[2], r[1])):
            lines.append(f"| {biome_link(b)} | {group} | {weight} |")
        lines.append("")

    lines += ["### Vanilla biomes", ""]
    rows, everywhere = [], []
    for tag, _, lo, hi, weight in mine:
        if tag == OVERWORLD:
            everywhere.append(f"Every vanilla Overworld biome. Group size {size(lo, hi)}, weight {weight}.")
            continue
        biomes = resolve(tag) | set(EXTERNAL_TAGS.get(tag, ()))
        for ref in sorted(b for b in biomes if b.startswith("minecraft:")):
            rows.append(f"| {title_id(ref)} | {size(lo, hi)} | {weight} | `#{tag}` |")
    if everywhere:
        lines += everywhere + [""]
    if rows:
        lines += ["| Biome | Group size | Weight | Through tag |", "|---|---:|---:|---|"] + rows + [""]
    if not rows and not everywhere:
        lines += ["None.", ""]
    if any(a[0] not in (OVERWORLD,) for a in mine):
        lines += ["Spawns are assigned by biome tag, so biomes from other mods in the same tags get them too.", ""]
    return lines


def icon(ctx, ref, name):
    try:
        return ctx.icon(ref, name)
    except FileNotFoundError:  # no texture in content/vanilla/ yet; the name is in the next column anyway
        return ""


def drops(ctx, mob, item_name):
    path = extract.COMMON / f"generated/resources/data/extrabiomes/loot_table/entities/{mob}.json"
    lines = ["## Drops", ""]
    if not path.exists():
        return lines + ["Nothing. This mob has no loot table.", ""]
    lines += ["| | Item | Amount | Chance | Looting |", "|:---:|---|---:|---|---|"]
    notes = []
    for pool in json.loads(path.read_text())["pools"]:
        conditions = pool.get("conditions") or ([pool["condition"]] if "condition" in pool else [])
        rolls = pool.get("rolls", 1)
        total = sum(e.get("weight", 1) for e in pool["entries"])
        for entry in pool["entries"]:
            if entry["type"] != "minecraft:item":
                raise ValueError(f"{path.name}: unsupported loot entry {entry['type']}")
            amount, looting = "1", "–"
            mods = entry.get("functions") or entry.get("modifier") or []
            for f in [mods] if isinstance(mods, dict) else mods:
                kind = (f.get("type") or f.get("function"))
                c = f.get("count")
                value = size(f"{c['min']:g}", f"{c['max']:g}") if isinstance(c, dict) else f"{c:g}"
                if kind == "minecraft:set_count":
                    amount = value
                elif kind == "minecraft:enchanted_count_increase":
                    looting = f"+{value} per level"
            chance = "Always"
            if total > entry.get("weight", 1):
                chance = f"{entry.get('weight', 1) / total:.0%} of each roll"
            for c in conditions:
                if (c.get("type") or c.get("condition")) != "minecraft:random_chance_with_enchanted_bonus":
                    raise ValueError(f"{path.name}: unsupported loot condition {c}")
                first = c["enchanted_chance"]
                chance = (f"{c['unenchanted_chance']:.0%} ({first['base']:.0%} with Looting I, "
                          f"+{first['per_level_above_first']:.0%} per level above)")
            ref = entry["name"]
            lines.append(f"| {icon(ctx, ref, item_name(ref))} | {item_name(ref)} | {amount} | {chance} | {looting} |")
        if rolls != 1:
            notes.append(f"The table is rolled {rolls} times, and each roll picks one of the items above.")
    return lines + [""] + [x for n in dict.fromkeys(notes) for x in (n, "")]


def related(ctx, mob, item_name, lang):
    ids = list(RELATED.get(mob, []))
    if f"item.extrabiomes.{mob}_spawn_egg" in lang:
        ids.append(f"{mob}_spawn_egg")
    if not ids:
        return []
    lines = ["## Related items", "", "| | Item | ID |", "|:---:|---|---|"]
    for i in ids:
        ref = f"extrabiomes:{i}"
        lines.append(f"| {ctx.icon(ref, item_name(ref))} | {item_name(ref)} | `{ref}` |")
    craftable = {r["result_id"] for r in ctx.data["recipes"]}
    if any(f"extrabiomes:{i}" in craftable for i in ids):
        lines += ["", f"See [Recipes]({ctx.link('Recipes')}) for how to make them."]
    return lines + [""]


def released_names(release):
    rel = extract.LANG.relative_to(extract.ROOT).as_posix()
    return json.loads(subprocess.check_output(["git", "-C", str(extract.ROOT), "show", f"Java-v{release}:{rel}"]))


def pages(ctx):
    lang = json.loads(extract.LANG.read_text())
    old = released_names(ctx.data["release"])
    additions, _ = extract.modifier_additions()
    _, resolve = extract.load_tags()

    def item_name(ref):
        ns, path = ref.split(":", 1)
        for kind in ("item", "block"):
            if found := lang.get(f"{kind}.{ns}.{path}"):
                return clean(found)
        return title_id(ref)

    out, by_category = [], {}
    for mob, cls, category, w, h in registered():
        key = f"entity.extrabiomes.{mob}"
        name = clean(lang[key])
        parent = CATEGORIES[category][0]
        beta = key not in old
        rows = stats(mob, cls, w, h)
        lines = []
        if beta:
            lines += [f"> **Beta.** This mob isn't in a full release yet (the latest is {ctx.data['release']}) and may change.", ""]
        content = WIKI / f"content/mobs/{mob}.md"
        if content.exists():
            lines += [content.read_text().strip().replace("](Structures)", f"]({ctx.link('Structures')})"), ""]
        lines += mob_models.section(mob, name, ctx.out) + viewer.button(mob)
        lines += ["## Overview", "", "| | |", "|---|---|", f"| ID | `extrabiomes:{mob}` |",
                  f"| Category | [{parent}]({ctx.link(parent)}) |"]
        lines += [f"| {k} | {v} |" for k, v in rows] + [""]
        lines += spawns(ctx, mob, additions, resolve)
        lines += drops(ctx, mob, item_name)
        lines += related(ctx, mob, item_name, lang)
        lines += ["---", "_Java Edition. Stats, biomes, drops and weights are read from the mod's files._"]
        out.append(Page(name, "\n".join(lines), parent, beta=beta))
        by_category.setdefault(category, []).append((name, beta, dict(rows).get("Health", "–"), mob))

    viewer.build({mob: clean(lang[f"entity.extrabiomes.{mob}"]) for mob, *_ in registered()})
    intro = [f"ExtraBiomes adds {len(out)} mobs.", "", "| | Mob | Category | Health |", "|:---:|---|---|---|"]
    for order, (category, (title, blurb)) in enumerate(CATEGORIES.items()):
        mobs = sorted(by_category.pop(category, []))
        if not mobs:
            continue
        table = [blurb, "", "| | Mob | Health |", "|:---:|---|---|"]
        for name, beta, health, mob in mobs:
            egg = f"extrabiomes:{mob}_spawn_egg"
            icon = ctx.icon(egg, item_name(egg)) if f"item.extrabiomes.{mob}_spawn_egg" in lang else ""
            link = f"[{name}]({ctx.link(name)})" + (" `Beta`" if beta else "")
            table.append(f"| {icon} | {link} | {health} |")
            intro.append(f"| {icon} | {link} | [{title}]({ctx.link(title)}) | {health} |")
        out.append(Page(title, "\n".join(table), "Mobs", order=order))
    if by_category:
        raise ValueError(f"mobs.py has no page for MobCategory {', '.join(by_category)}")
    out.append(Page("Mobs", "\n".join(intro)))
    return out
