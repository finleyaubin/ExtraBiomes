"""Items that aren't just the item form of a block (those belong to the Blocks section)."""
import json
import re
from collections import defaultdict

import extract
from site_model import Page

SRC = extract.COMMON / "main/java/net/winepicfin/extrabiomes"
NS = "extrabiomes:"

# Page title -> item names (without namespace), in display order. None collects everything left over.
PAGES = {
    "Food": ["frogs_legs", "cooked_frogs_legs", "piranha", "cooked_piranha", "jellyfish_jam_bottle"],
    "Tools and Armour": ["frog_helmet", "razor_feather", "diamond_razor_feather", "netherite_razor_feather",
                         "bait", "jellyfishing_net_empty", "jellyfishing_net_full"],
    "Boats": [f"{wood}{chest}_boat" for wood in ("mystic", "palm", "sky", "gilded_sky", "larch")
              for chest in ("", "_chest")],
    "Spawn Eggs": [],
    "Other Items": None,
}
INTROS = {
    "Food": "Food and drink added by ExtraBiomes. Nutrition is in hunger points (2 points = one drumstick on the hunger bar).",
    "Tools and Armour": "Equipment, throwable weapons and utility items added by ExtraBiomes.",
    "Boats": "A boat and a chest boat for each of the mod's boat-capable wood types. They don't stack.",
    "Spawn Eggs": "Spawn eggs for ExtraBiomes mobs. They have no recipe and are available from the Creative inventory.",
    "Other Items": "Everything else.",
}


def shot(asset, alt):
    return [f'<img src="https://github.com/user-attachments/assets/{asset}" width="100%" alt="{alt}">', ""]


SCREENSHOTS = {
    "Boats": shot("6d8ada43-6cb1-4c52-86c6-676fe73b51a5", "ExtraBiomes boats in game"),
    "Spawn Eggs": shot("4fdd19cd-5ef6-4c2e-8634-d5ee4591d886", "ExtraBiomes spawn eggs"),
}
ITEM_SCREENSHOTS = {
    "worm": shot("85f679bc-4291-4e40-ae0d-84da57de3a6a", "A worm farm built around composters"),
}

LOOT_NAMES = {
    "chests/common_skycity": "Sky City chests (common)",
    "chests/rare_skycity": "Sky City chests (rare)",
    "chests/epic_skycity": "Sky City chests (epic)",
    "chests/desert_temple_volcanic_moss_tundra": "Desert temple chests in Volcanic Moss Tundra",
    "archaeology/desert_temple_volcanic_moss_tundra": "Archaeology at desert temples in Volcanic Moss Tundra",
}


def loot_sources(ctx, lang):
    """item id -> Markdown bullets, from every loot table that names it directly."""
    out = defaultdict(list)
    seen = set()
    for root in extract.DATA_ROOTS:
        base = root / "extrabiomes/loot_table"
        for path in sorted(base.rglob("*.json")):
            key = path.relative_to(base).with_suffix("").as_posix()
            if key in seen:
                continue
            seen.add(key)
            table = json.loads(path.read_text())
            kind, _, stem = key.partition("/")
            if kind == "entities":
                mob = lang[f"entity.extrabiomes.{stem}"]
                for pool in table["pools"]:
                    entries = pool["entries"]
                    total = sum(e.get("weight", 1) for e in entries)
                    for e in entries:
                        if not e.get("name", "").startswith(NS):
                            continue
                        out[e["name"]].append(f"Dropped by [{mob}]({ctx.link(mob)}): {drop(pool, e, total)}")
            elif kind == "blocks":
                for name in sorted(set(re.findall(r'"name": *"(extrabiomes:\w+)"', path.read_text()))):
                    block = lang.get(f"block.extrabiomes.{stem}")
                    if block and name != NS + stem:
                        out[name].append(f"Dropped when breaking {block}")
            else:
                for name in sorted(set(re.findall(r'"name": *"(extrabiomes:\w+)"', path.read_text()))):
                    label = LOOT_NAMES.get(key, f"Loot table `{NS}{key}`")
                    out[name].append(label)
    return out


def drop(pool, entry, total):
    mods = entry.get("modifier", [])
    mods = mods if isinstance(mods, list) else [mods]
    count, looting = "1", None
    for m in mods:
        c = m.get("count")
        if m["type"] == "minecraft:set_count":
            count = f"{c['min']:g}–{c['max']:g}" if isinstance(c, dict) else f"{c:g}"
        elif m["type"] == "minecraft:enchanted_count_increase" and m["enchantment"] == "minecraft:looting":
            looting = c["max"]
    text = count
    rolls = pool.get("rolls", 1)
    if len(entry_list := pool["entries"]) > 1:
        text += f" ({rolls:g} rolls, each with a {entry.get('weight', 1)} in {total} chance of this item)"
    if looting:
        text += f", plus up to {looting:g} per level of Looting"
    return text


def stats():
    """item name -> table rows, parsed from the Java source."""
    out = defaultdict(list)
    foods = (SRC / "item/ModFoods.java").read_text()
    food_values = {k: (int(n), float(s)) for k, n, s in re.findall(
        r"FoodProperties (\w+) = new FoodProperties\.Builder\(\)\.nutrition\((\d+)\)\.saturationModifier\(([\d.]+)f\)", foods)}
    items = (SRC / "item/ModItems.java").read_text()
    for line in items.splitlines():
        reg = re.search(r'ITEMS\.register\("(\w+)"', line)
        if not reg:
            continue
        name = reg[1]
        if (m := re.search(r"\.food\(ModFoods\.(\w+)", line)) and m[1] in food_values:
            n, s = food_values[m[1]]
            out[name] += [("Nutrition", str(n)), ("Saturation", f"{n * s * 2:.1f}")]
        if m := re.search(r"\.stacksTo\((\d+)\)", line):
            out[name].append(("Stack size", m[1]))
        if name.endswith("_spawn_egg"):
            continue
    m = re.search(r"JUMP_BOOST, (\d+), (\d+)\), ([\d.]+)F", foods)
    if m:
        out["frogs_legs"].append(("Effect", f"{float(m[3]):.0%} chance of Jump Boost {roman(int(m[2]) + 1)} for {int(m[1]) // 20} seconds"))
    if "RemoveStatusEffectsConsumeEffect(MobEffects.POISON)" in foods:
        out["jellyfish_jam_bottle"].append(("Effect", "Removes Poison"))

    projectiles = SRC / "entity/custom/projectile"
    for name, cls in [("razor_feather", "RazorFeather"), ("diamond_razor_feather", "DiamondRazorFeather"),
                      ("netherite_razor_feather", "NetheriteRazorFeather")]:
        m = re.search(r"float getDamage\(\) \{\s*return ([\d.]+)F", (projectiles / f"{cls}ProjectileEntity.java").read_text())
        if m:
            out[name].append(("Damage when thrown", f"{float(m[1]):g} ({float(m[1]) / 2:g} hearts)"))
    m = re.search(r"damageSources\(\)\.thrown\(this, this\.getOwner\(\)\), ([\d.]+)F", (projectiles / "PebbleProjectileEntity.java").read_text())
    if m:
        for name in ("pebble", "mossy_pebble"):
            out[name].append(("Damage when thrown", f"{float(m[1]):g} ({float(m[1]) / 2:g} hearts)"))
    m = re.search(r"int MAX_HEALTH = (\d+);", (projectiles / "BaitProjectileEntity.java").read_text())
    if m and "durability(BaitProjectileEntity.MAX_HEALTH)" in items:
        out["bait"].append(("Durability", m[1]))
    m = re.search(r"ArmorType\.HELMET, (\d+)", (SRC / "item/ModItemMaterials.java").read_text())
    if m:
        out["frog_helmet"].append(("Armour points", m[1]))
        out["frog_helmet"].append(("Repaired with", "Frogs Legs"))
    return out


def roman(n):
    return ["", "I", "II", "III", "IV", "V"][n]


def notes(ctx, lang):
    """Behaviour that isn't in any data file, written up from the item and entity classes."""
    def mob(key):
        t = lang[f"entity.extrabiomes.{key}"]
        return f"[{t}]({ctx.link(t)})"

    jelly, worm, puckoo = mob("jellyfish"), mob("worm"), mob("puckoo")
    razor = "Right-click to throw it. A feather thrown by a player drops as an item where it lands or hits, so it can be picked up again."
    pebble = "Hold right-click and release to throw it. Sneak and right-click a block to place it on the ground."
    return {
        "frogs_legs": {"use": ["Eat it.", "Repairs the Frog Helmet."]},
        "cooked_frogs_legs": {"use": ["Eat it."]},
        "piranha": {"use": ["Eat it."]},
        "cooked_piranha": {"use": ["Eat it."]},
        "jellyfish_jam_bottle": {"get": [f"Right-click a {jelly} with a glass bottle. The jellyfish has a cooldown between bottles."],
                                 "use": ["Drink it. You get the glass bottle back."]},
        "frog_helmet": {"use": ["Wearing it gives a player Water Breathing II and Jump Boost II.",
                                "It can also be worn by wolves, which get the same two effects."]},
        "razor_feather": {"use": [razor]},
        "diamond_razor_feather": {"use": [razor]},
        "netherite_razor_feather": {"use": [razor, "The item is fire resistant."]},
        "bait": {"use": [f"Right-click to throw it. Once it lands (or settles on the surface of water) it acts as a decoy for {mob('piranha')}s, losing durability as it's bitten or hit.",
                         "Sneak and right-click a landed bait with an empty hand to pick it back up with its remaining durability."]},
        "jellyfishing_net_empty": {"get": [f"Emptying a full net gives you this back."],
                                   "use": [f"Right-click a {jelly} to catch it."]},
        "jellyfishing_net_full": {"get": [f"Right-click a {jelly} with an empty Jellyfishing Net."],
                                  "use": ["Right-click a block to release the jellyfish. You get the empty net back."]},
        "worm": {"get": [f"Sneak and right-click a {worm} to pick it up. A custom name is kept."],
                 "use": ["Right-click a block to place the worm back into the world, or the top of a composter to put it inside.",
                         "Two worms inside a composter that has compost in it will breed, using one level of compost per new worm."]},
        "pebble": {"get": [f"A {puckoo} eating a mossy pebble pile drops one for each stage it eats."], "use": [pebble]},
        "mossy_pebble": {"use": [pebble]},
        "bucket_of_goo": {"get": ["Use an empty bucket on goo, which generates in [Mystic Forest](%s)." % ctx.link("Mystic Forest")]},
    }


def item_section(ctx, item_id, name, beta, info, sources):
    short = item_id.removeprefix(NS)
    lines = [f"## {name}", ""]
    if beta:
        lines += [f"> **Beta.** This item isn't in a full release yet (the latest is {ctx.data['release']}) and may change.", ""]
    lines += [ctx.icon(item_id, name), "", "| | |", "|---|---|", f"| ID | `{item_id}` |"]
    lines += [f"| {k} | {v} |" for k, v in info["stats"]] + [""]
    recipes = sorted((r for r in ctx.data["recipes"] if r["result_id"] == item_id), key=lambda r: r["file"])
    get = info["notes"].get("get", []) + sources.get(item_id, [])
    if get or recipes:
        lines += ["### How to get it", ""]
        if get:
            lines += [f"- {g}" for g in get] + [""]
        for r in recipes:
            lines += ctx.recipe(r)
    uses = list(info["notes"].get("use", []))
    made = {}
    for r in ctx.data["recipes"]:
        if item_id in r["ingredient_ids"]:
            made[r["result_id"]] = r["result"]
    if uses or made:
        lines += ["### Used for", ""]
        if uses:
            lines += [f"- {u}" for u in uses] + [""]
        if made:
            lines += ["Crafting or smelting:", ""]
            lines += [f"- {ctx.icon(i, n)} {n}" for i, n in sorted(made.items(), key=lambda x: x[1])] + [""]
    return lines + ITEM_SCREENSHOTS.get(short, [])


def anchor(name):
    return re.sub(r"[^\w\- ]", "", name.lower()).replace(" ", "-")


def pages(ctx):
    lang = json.loads(extract.LANG.read_text())
    _, beta = extract.beta_info(lang)
    names = {}
    for key, value in lang.items():
        m = re.fullmatch(r"item\.extrabiomes\.(\w+)", key)
        if m and f"block.extrabiomes.{m[1]}" not in lang:
            names[m[1]] = re.sub("\u00a7.", "", value)

    members = {t: [n for n in (ids or []) if n in names] for t, ids in PAGES.items()}
    members["Spawn Eggs"] = sorted((n for n in names if n.endswith("_spawn_egg")), key=names.get)
    assigned = {n for ns in members.values() for n in ns}
    members["Other Items"] = [n for n in names if n not in assigned]

    sources, stat_rows, text = loot_sources(ctx, lang), stats(), notes(ctx, lang)
    out, overview = [], []
    for order, (title, items) in enumerate(members.items()):
        if not items:
            continue
        lines = [INTROS[title], "", *SCREENSHOTS.get(title, [])]
        if title == "Spawn Eggs":
            lines += ["| | Item | Mob | ID |", "|:---:|---|---|---|"]
            for n in items:
                mob = lang[f"entity.extrabiomes.{n.removesuffix('_spawn_egg')}"]
                tag = " `Beta`" if NS + n in beta else ""
                lines.append(f"| {ctx.icon(NS + n, names[n])} | {names[n]}{tag} | [{mob}]({ctx.link(mob)}) | `{NS}{n}` |")
        else:
            lines += ["| | Item | ID |", "|:---:|---|---|"]
            for n in items:
                tag = " `Beta`" if NS + n in beta else ""
                lines.append(f"| {ctx.icon(NS + n, names[n])} | [{names[n]}](#{anchor(names[n])}){tag} | `{NS}{n}` |")
            lines.append("")
            for n in items:
                info = {"stats": stat_rows.get(n, []), "notes": text.get(n, {})}
                lines += item_section(ctx, NS + n, names[n], NS + n in beta, info, sources)
        out.append(Page(title, "\n".join(lines), "Items", order=order, beta=all(NS + n in beta for n in items)))
        icons = " ".join(ctx.icon(NS + n, names[n]) for n in items)
        overview += [f"### [{title}]({ctx.link(title)})", "", icons, ""]
    intro = [f"The {len(names)} items added by ExtraBiomes. Items that are simply the inventory form of a block are listed under [Blocks]({ctx.link('Blocks')}).", ""]
    return [Page("Items", "\n".join(intro + overview))] + out
