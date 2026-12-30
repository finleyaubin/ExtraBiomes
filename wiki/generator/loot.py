"""Loot tables as Markdown, and which tables a structure template uses.

Vanilla tables that ours reference are kept in content/vanilla/loot/, from misode/mcmeta at 26.4-data-json.
"""
import gzip
import html
import json
import re
import sys
from pathlib import Path

import site_model
from structures import NBT, ROOT, WIKI

DATA = NBT.parent / "loot_table"
VANILLA = WIKI / "content/vanilla/loot"
LANG = ROOT / "ExtraBiomes - Java/common/src"
VANILLA_ICONS = json.loads((WIKI / "content/vanilla/item-icons.json").read_text())
VANILLA_ICON_ROOT = "https://raw.githubusercontent.com/YozakuraStudios/MCBVanillaResourcePack/d3107c994d7acb0a26d32f09d163356ae7fe3a45/"
ICON_SIZE = 16
TITLES = {
    "extrabiomes:chests/pirate_village": "Village chest",
    "extrabiomes:chests/pirate_village_captain": "Captain's chest",
    "extrabiomes:chests/pirate_village_barrel": "Barrel",
    "minecraft:chests/desert_pyramid": "vanilla desert pyramid chest",
    "minecraft:chests/igloo_chest": "vanilla igloo chest",
    "minecraft:chests/jungle_temple": "Chest",
    "minecraft:chests/jungle_temple_dispenser": "Dispenser",
    "minecraft:chests/shipwreck_treasure": "Barrel",
    "minecraft:archaeology/desert_pyramid": "vanilla desert pyramid",
    "extrabiomes:chests/common_skycity": "Common chest",
    "extrabiomes:chests/rare_skycity": "Rare chest",
    "extrabiomes:chests/epic_skycity": "Epic chest",
}


def for_nbt(file):
    raw = (NBT / f"{file}.nbt").read_bytes()
    if raw[:2] == b"\x1f\x8b":
        raw = gzip.decompress(raw)
    found = re.findall(rb"(extrabiomes|minecraft):((?:chests|archaeology)/[a-z0-9_/]+)", raw)
    return sorted({f"{ns.decode()}:{path.decode()}" for ns, path in found})


def load(table):
    ns, path = table.split(":")
    if ns == "extrabiomes":
        f = DATA / f"{path}.json"
    else:
        f = VANILLA / (f"{path.split('/')[-1]}.json" if path.startswith("chests/") else f"{path.replace('/', '-')}.json")
    if not f.exists():
        sys.exit(f"no loot table file for {table} (expected {f})")
    return json.loads(f.read_text())


_lang = {}


def item_name(item):
    if not _lang:
        for p in LANG.glob("*/resources/assets/extrabiomes/lang/en_us.json"):
            _lang.update(json.loads(p.read_text()))
    ns, path = item.split(":")
    for kind in ("item", "block"):
        if f"{kind}.{ns}.{path}" in _lang:
            return re.sub("\u00a7.", "", _lang[f"{kind}.{ns}.{path}"])
    if path.startswith("music_disc_"):
        return f"Music Disc ({path[11:].replace('_', ' ')})"
    words = path.replace("_", " ").title()
    return re.sub(r"\b(Of|The)\b", lambda m: m[0].lower(), words)


def icon(item):
    label = html.escape(item_name(item))
    if item in VANILLA_ICONS:
        src = VANILLA_ICON_ROOT + VANILLA_ICONS[item]
    elif item.startswith("extrabiomes:") or item in ("minecraft:cactus", "minecraft:spectral_arrow"):  # the pack only has these as .tga or not at all
        site_model.icon(item, label)
        src = f"images/icons/{item.replace(':', '-')}.png"
    else:
        sys.exit(f"no icon for {item}: add it to content/vanilla/item-icons.json")
    return f'<img src="{src}" width="{ICON_SIZE}" alt="" title="{label}">'


def number(value):
    if isinstance(value, dict):
        lo, hi = int(value["min"]), int(value["max"])
        return str(lo) if lo == hi else f"{lo}–{hi}"
    return str(int(value))


def describe(entry):
    """(item, count) for one item entry. Only `modifier` is read: that's the key 26.x uses."""
    name, count, notes = item_name(entry["name"]), "1", []
    mods = entry.get("modifier", [])
    for m in mods if isinstance(mods, list) else [mods]:
        kind = m["type"].removeprefix("minecraft:")
        if kind == "set_count":
            count = number(m["count"])
        elif kind == "enchant_with_levels":
            notes.append(f"enchanted at level {number(m['levels'])}")
        elif kind == "enchant_randomly":
            options = m.get("options")
            if isinstance(options, str) and not options.startswith("#"):
                options = [options]
            if isinstance(options, list):
                notes.append(" or ".join(item_name(o) for o in options))
            else:
                notes.append("random enchantment")
        elif kind == "set_damage":
            notes.append("damaged")
        elif kind == "set_stew_effect":
            notes.append("random effect")
        elif kind == "set_potion":
            notes.append(item_name(m["id"]))
        elif kind == "exploration_map":
            notes.append("treasure map")
        elif kind in ("set_name", "set_instrument", "set_ominous_bottle_amplifier", "filtered"):
            pass
        else:
            sys.exit(f"loot entry {entry['name']}: unsupported modifier {kind!r}")
    return f"{icon(entry['name'])} {name}" + (f" ({'; '.join(notes)})" if notes else ""), count


def pools(table):
    """[(rolls, entries)], with pools that just call another table replaced by that table's pools."""
    out = []
    for pool in load(table).get("pools", []):
        entries = pool["entries"]
        if len(entries) == 1 and entries[0]["type"] == "minecraft:loot_table" and pool.get("rolls", 1) == 1:
            out += pools(entries[0]["value"])
        else:
            out.append((pool.get("rolls", 1), entries))
    return out


def rows(entries, share=1):
    total = sum(e.get("weight", 1) for e in entries)
    out = []
    for e in entries:
        p = share * e.get("weight", 1) / total
        kind = e["type"].removeprefix("minecraft:")
        if kind == "item":
            out.append((*describe(e), p))
        elif kind == "empty":
            out.append(("Nothing", "–", p))
        elif kind == "loot_table":
            inner = pools(e["value"])
            if len(inner) != 1 or inner[0][0] not in (1, 1.0):
                sys.exit(f"can't flatten weighted reference to {e['value']}")
            out += rows(inner[0][1], p)
        else:
            sys.exit(f"unsupported loot entry type {kind!r}")
    return out


def title(table):
    return TITLES.get(table) or ("Suspicious blocks (brushing)" if ":archaeology/" in table else "Chest")


def section(table, heading=None):
    """A collapsible block with one Markdown table per pool."""
    lines = ["<details>", f"<summary><b>Loot: {heading or title(table)}</b></summary>", ""]
    all_pools = pools(table)
    for i, (rolls, entries) in enumerate(all_pools, 1):
        n = number(rolls)
        label = f"{n} roll" + ("" if n == "1" else "s")
        if len(all_pools) > 1:
            label = f"Pool {i}, {label}"
        lines += [f"*{label}*", "", "| Item | Count | Chance per roll |", "|---|---:|---:|"]
        merged = {}
        for name, count, p in rows(entries):
            merged[name, count] = merged.get((name, count), 0) + p
        for (name, count), p in sorted(merged.items(), key=lambda kv: (-kv[1], kv[0])):
            lines.append(f"| {name} | {count} | {p:.1%} |")
        lines.append("")
    return lines + ["</details>", ""]


def sections(tables):
    return [line for t in tables for line in section(t)]
