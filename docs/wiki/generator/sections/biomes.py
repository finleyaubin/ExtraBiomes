import re
import structures
import vanilla_worldgen as vanilla
from sections import features
from pathlib import Path
from site_model import Page

WIKI = Path(__file__).resolve().parents[2]


# cave page -> the ExtraBiomes biomes it generates under
CAVES_UNDER = {
    "Underground Glacier": ["glacier"],
    "Underground Netherlands": ["the_netherlands", "the_netherlands_mutated"],
    "Underground Lush Mesa": ["lush_mesa", "lush_mesa_bryce"],
    "Underground Mesa": ["cold_mesa", "cold_mesa_bryce", "cold_mesa_plateau"],
    "Underground Jungle": ["floating_jungle", "jungle_marsh", "jungle_pillars"],
    "Fungle Jungle Caves": ["fungle_jungle"],
}


def title(s):
    return s.replace("/", ": ").replace("_", " ").capitalize()


REGIONS = WIKI.parents[1] / "ExtraBiomes - Java/common/src/main/java/net/winepicfin/extrabiomes/worldgen/biomes"


def cave_biomes():
    """Biomes whose TerraBlender climate boxes are restricted to an underground depth."""
    found = set()
    for f in REGIONS.glob("ModOverworldRegion*.java"):
        boxes = re.findall(r"\.depth\((.*?)\)\n.*?builder\.add\(point, ModBiomes\.(\w+)\)", f.read_text(), re.S)
        found |= {name.lower() for depth, name in boxes if re.search(r"Depth\.(FLOOR|UNDERGROUND)$", depth.strip())}
    return found


def structure_pages(stem):
    if stem in ("the_netherlands", "the_netherlands_mutated", "moorlands"):
        return ["Windmill"]
    if stem in ("desert_bryce", "future_desert", "grand_oasis", "volcanic_moss_tundra"):
        return ["Desert Temples"]
    if stem == "tropical_island":
        return ["Pirate Village", "Pirate Cove"]
    return []


def grid(bullets, columns=4):
    """Markdown "- [name](url)" bullets as an HTML table, which doesn't render Markdown links."""
    cells = [f'<td><a href="{url}">{name}</a></td>'
             for name, url in (re.fullmatch(r"- \[(.+?)\]\((.+)\)", line).groups() for line in bullets)]
    cells += ["<td></td>"] * (-len(cells) % columns)
    return ["<table>", *(f"<tr>{''.join(cells[i:i + columns])}</tr>" for i in range(0, len(cells), columns)), "</table>"]


def page(stem, b, names, release, ctx):
    OUT = ctx.out
    content = WIKI / f"content/biomes/{stem}.md"
    notice = [f"> **Beta.** This biome isn't in a full release yet (the latest is {release}) and may change.", ""]
    under = [f"[{cave}]({ctx.link(cave)})" for cave, stems in CAVES_UNDER.items() if stem in stems]
    lines = [*(notice if b["beta"] else []), *([f"**Underground:** {', '.join(under)}", ""] if under else []), content.read_text().strip() if content.exists() else "_No description yet._", "",
             "## Overview", "", "| | |", "|---|---|",
             f"| ID | `{b['id']}` |",
             f"| Temperature | {b['temperature']:g} |",
             f"| Downfall | {b['downfall']:g} |",
             f"| Precipitation | {'Yes' if b['precipitation'] else 'No'} |"]
    lines += [f"| {title(k)} colour | `{v}` |" for k, v in sorted(b["colors"].items())]
    lines += ["", "## Mob spawns", ""]
    if not b["spawns"]:
        lines += ["No natural mob spawns.", ""]
    for category, entries in sorted(b["spawns"].items()):
        if not entries:
            continue
        total = sum(e["weight"] for e in entries)
        lines += [f"### {title(category)}", "", "| Mob | Group size | Weight | Share |", "|---|---:|---:|---:|"]
        for e in sorted(entries, key=lambda e: (-e["weight"], names[e["id"]])):
            size = str(e["min"]) if e["min"] == e["max"] else f"{e['min']}–{e['max']}"
            share = f"{e['weight'] / total:.1%}" if total else "–"
            mob = names[e["id"]]
            if e["id"].startswith("extrabiomes:"):
                mob = f"[{mob}]({ctx.link(mob)})"
            else:
                mob = f"[{mob}]({vanilla.url(mob.replace(' ', '_'))})"
            lines.append(f"| {mob} | {size} | {e['weight']} | {share} |")
        lines.append("")
    if b["features"]:
        lines += ["## ExtraBiomes features", ""] + grid(features.biome_lines(ctx, b["features"])) + [""]
    if b["vanilla_features"]:
        lines += ["## Vanilla features", ""] + grid(vanilla.links(vanilla.FEATURES, b["vanilla_features"], "feature")) + [""]
    if b["vanilla_structures"]:
        lines += ["## Vanilla structures", ""] + grid(vanilla.links(vanilla.STRUCTURES, b["vanilla_structures"], "structure")) + [""]
    found = structures.for_page(f"biome:{stem}")
    main = structure_pages(stem)
    if found or main:
        lines += ["## Structures", ""]
        if main:
            lines += [f"See {' and '.join(f'[{name}]({ctx.link(name)})' for name in main)}.", ""]
        for entry in found:
            lines += structures.section(entry, OUT, "###")
    if b["tags"]:
        lines += ["## Biome tags", ""] + [f"- {vanilla.tag_link(t)}" for t in b["tags"]] + [""]
    lines += ["---", "_Java Edition. Everything below the description is generated from the mod's files._", ""]
    return "\n".join(lines)


def table(ctx, biomes):
    lines = ["| Biome | Temperature | Downfall | Precipitation | ExtraBiomes mobs |", "|---|---:|---:|:---:|---|"]
    for b in sorted(biomes, key=lambda b: b["name"]):
        mobs = sorted({ctx.data["entity_names"][e["id"]] for v in b["spawns"].values() for e in v
                       if e["id"].startswith("extrabiomes:")})
        lines.append(f"| [{b['name']}]({ctx.link(b['name'])})" + (" `Beta`" if b["beta"] else "")
                     + f" | {b['temperature']:g} | {b['downfall']:g} | {'Yes' if b['precipitation'] else 'No'} | "
                     + (", ".join(f"[{m}]({ctx.link(m)})" for m in mobs) or "–") + " |")
    return "\n".join(lines)


def cave_form_pages(ctx):
    """Caves that belong to a surface biome, so they aren't cave biomes of their own."""
    def show(file, name):
        return structures.section({"file": f"examples/{file}", "name": name, "front": "south"}, ctx.out, "##")

    def feature(page, name):
        return f"[{name}]({ctx.link(page)}#{features.anchor(name)})"

    def screenshot(name, asset):
        return f"![{name}](https://github.com/user-attachments/assets/{asset})"

    def wiki_link(name):
        return f"[{name}]({vanilla.url(name.replace(' ', '_'))})"

    d = ctx.data["biomes"]
    caves = {
        "Underground Glacier": [
            screenshot("Glacial Caves", "bfa9304a-39a0-405d-9d6d-bd9327b3ee90"), "",
            f"Generates under the [Glacier]({ctx.link('Glacier')}). The ice carries on down through the caves, exposed water "
            "freezes and lava is lined with basalt. Lapis lazuli is more common down here. See "
            f"{feature('Ice and Snow', 'Glacier ice')}, {feature('Water and Lava', 'Glacier ponds and pools')}, "
            f"{feature('Water and Lava', 'Glacier lava')} and {feature('Caves and Ores', 'Glacier cave pillars')}.", "",
            screenshot("Lavafalls in a cave under a Glacier", "113f5a15-57cf-48d9-ab63-b409d2acc76a"), "",
            screenshot("A meltwater waterfall inside a Glacier", "7f8355f3-beba-4f78-9150-6da530f54578"), "",
            screenshot("Glacial caves at lava level", "1db2ae89-0cd4-4393-9578-3dab3a70295e"), "",
            *show("glacier_meltwater_pool", "Meltwater pool"), *show("glacier_lavafall", "Lavafall"),
            *show("glacier_snow_pillars", "Snow pillars"),
        ],
        "Underground Netherlands": [
            screenshot("The underground Netherlands", "a4561ef9-855a-46a8-99a9-25e2cab0d5ba"), "",
            f"A small Nether in the Overworld, under [The Netherlands]({ctx.link('The Netherlands')}) and "
            f"[{d['the_netherlands_mutated']['name']}]({ctx.link(d['the_netherlands_mutated']['name'])}). The ground is netherrack "
            f"down to bedrock. See {feature('Caves and Ores', 'Netherrack underground')} and "
            f"{feature('Caves and Ores', 'Netherrack ores')}.", "",
            *show("netherrack_underground", "Netherrack underground"),
        ],
        "Underground Lush Mesa": [
            screenshot("Underground Lush Mesa", "0d385186-07e8-42ee-981e-e0187426b8f0"), "",
            f"Generates under the [Lush Mesa]({ctx.link('Lush Mesa')}) and [{d['lush_mesa_bryce']['name']}]"
            f"({ctx.link(d['lush_mesa_bryce']['name'])}). It is like the [Underground Jungle]({ctx.link('Underground Jungle')}), "
            "but the caves are cut through banded terracotta instead of stone. See "
            f"{feature('Plants and Ground Cover', 'Jungle floor')}, {feature('Caves and Ores', 'Cave vines')} and "
            f"[Giant Mushrooms]({ctx.link('Giant Mushrooms')}).", "",
            *show("jungle_floor", "Jungle floor"), *show("cave_vines", "Cave vines"),
        ],
        "Underground Jungle": [
            screenshot("Underground Jungle", "52bbdd41-c808-4059-807d-8115e110ad3f"), "",
            f"Generates under the {wiki_link('Jungle')}, sparse jungle and bamboo jungle. Cave floors are grassed over "
            "and grow jungle trees, fallen logs, moss and bamboo, with vines hanging from the ceilings. "
            f"See {feature('Plants and Ground Cover', 'Jungle floor')} and {feature('Caves and Ores', 'Cave vines')}.", "",
            *show("jungle_floor", "Jungle floor"), *show("cave_vines", "Cave vines"),
        ],
        "Fungal Caves": [
            screenshot("Fungal Caves", "5657894a-a994-4334-abd4-82a3c58de211"), "",
            screenshot("Overhauled Mushroom Island", "4ffbaeaa-b181-47c4-a1d7-0c69a265989a"), "",
            f"Generates under mushroom islands ({wiki_link('Mushroom Fields')}). Patches of mycelium cover the cave floors, growing small "
            f"and huge mushrooms in all the mod's colours. See [Giant Mushrooms]({ctx.link('Giant Mushrooms')}).", "",
            *show("mycelium_floor", "Mycelium floor"),
        ],
        "Fungle Jungle Caves": [
            screenshot("Fungle Jungle Caves", "374323fc-91c8-43fd-b499-485341da61f6"), "",
            f"Generates under the [Fungle Jungle]({ctx.link('Fungle Jungle')}). Cave floors are grassed over with jungle trees "
            "and patches of mycelium, vines hang from the ceilings and giant mushrooms grow throughout. See "
            f"{feature('Plants and Ground Cover', 'Jungle floor')}, {feature('Caves and Ores', 'Cave vines')} and "
            f"[Giant Mushrooms]({ctx.link('Giant Mushrooms')}).", "",
            *show("jungle_floor", "Jungle floor"), *show("mycelium_floor", "Mycelium floor"),
            *show("cave_vines", "Cave vines"),
        ],
        "Underground Mesa": [
            screenshot("Underground Mesa", "519f15d9-3894-46d2-bd1f-01960e3caf8b"), "",
            f"Generates under {wiki_link('Badlands')}, eroded badlands and wooded badlands. The terracotta bands carry "
            "on down to bedrock instead of stopping near the surface, with these extra one-block layers:", "",
            "| Y level | Layer |", "|---:|---|",
            *[f"| {y} | {block} |" for y, block in [
                (-5, "Magenta terracotta"), (-8, "White glazed terracotta"), (-20, "Orange glazed terracotta"),
                (-24, "Light blue terracotta"), (-30, "Lime terracotta"), (-32, "Black glazed terracotta"),
                (-40, "Pink terracotta"), (-44, "Red glazed terracotta"), (-46, "Gray terracotta"),
                (-49, "Purple terracotta"), (-52, "Green terracotta"), (-56, "White glazed terracotta")]],
        ],
    }
    def surface_line(cave):
        if cave not in CAVES_UNDER:  # only under vanilla biomes, which have no wiki page
            return ""
        links = ", ".join(f"[{d[stem]['name']}]({ctx.link(d[stem]['name'])})" for stem in CAVES_UNDER[cave])
        return f"**Surface biomes:** {links}\n\n"

    return [Page(name, surface_line(name) + "\n".join(body), "Cave Biomes", order=1) for name, body in caves.items()]


def pages(ctx):
    d = ctx.data
    caves = cave_biomes()
    kinds = {"Surface Biomes": ("Biomes that generate at the surface of the Overworld.", []),
             "Cave Biomes": ("Biomes that only generate underground in the Overworld.", [])}
    out = []
    for stem, b in d["biomes"].items():
        kind = "Cave Biomes" if stem in caves else "Surface Biomes"
        kinds[kind][1].append(b)
        out.append(Page(b["name"], page(stem, b, d["entity_names"], d["release"], ctx), kind, beta=b["beta"]))
    index = [f"ExtraBiomes adds {len(d['biomes'])} biomes."]
    for order, (kind, (intro, biomes)) in enumerate(kinds.items()):
        t = table(ctx, biomes)
        out.append(Page(kind, f"{intro}\n\n{t}", "Biomes", order=order))
        index += ["", f"## [{kind}]({ctx.link(kind)})", "", intro, "", t]
    return [Page("Biomes", "\n".join(index)), *out, *cave_form_pages(ctx)]
