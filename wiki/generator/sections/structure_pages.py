"""Structures index, Sky City (with sub-pages), Desert Temples, Windmill, Pirate Village and Pirate Cove."""
import json
import re

import structures
from site_model import Page

COMMON = structures.ROOT / "ExtraBiomes - Java/common/src/main"
DATA = COMMON / "resources/data/extrabiomes"
WINDMILL_JAVA = COMMON / "java/net/winepicfin/extrabiomes/worldgen/structure/windmill/WindmillStructures.java"


def load(kind, name):
    return json.loads((DATA / f"worldgen/{kind}/{name}.json").read_text())


def spread(spacing, separation):
    return f"one attempt per {spacing}×{spacing} chunks, at least {separation} chunks apart"


def placement(name):
    p = load("structure_set", name)["placement"]
    return spread(p["spacing"], p["separation"])


def shot(alt, asset):
    return [f'<img width="100%" alt="{alt}" src="https://github.com/user-attachments/assets/{asset}">', ""]


def renders(ctx, page, shots=None):
    lines = []
    for entry in structures.for_page(page):
        lines += structures.section(entry, ctx.out, "##")
        for alt, asset in (shots or {}).get(entry["file"], []):
            lines += shot(alt, asset)
    return lines


def biome_link(ctx, stem):
    name = ctx.data["biomes"][stem]["name"]
    return f"[{name}]({ctx.link(name)})"


def sky_city(ctx):
    s = load("structure", "sky_city")
    tag = json.loads((DATA / "tags/worldgen/biome/has_structure/sky_city.json").read_text())
    groups = " and ".join(f"`{v}`" for v in tag["values"])
    ours = [biome_link(ctx, stem) for stem, b in ctx.data["biomes"].items()
            if "extrabiomes:has_structure/sky_city" in b["tags"]]
    body = ["A city of buildings on cloud islands, joined by paths.", "",
            *shot("Sky City", "ca1ea023-df90-4280-ab1e-0c569a10a671"),
            "## Where it generates", "", "| | |", "|---|---|",
            f"| Biomes | Any biome in {groups}" + (f", which includes {', '.join(ours)}" if ours else "") + " |",
            f"| Height | Starts at Y {s['start_height']['absolute']} |",
            f"| Frequency | {placement('sky_city').capitalize()} |", "",
            "## From below", "", *shot("Sky City seen from below", "2e125206-e1d3-4f3c-93d6-d423428bd9dd")]
    condenser = {"sky_city/buildings/cloud_condenser":
                 [("The Cloud Condenser in game", "92845848-ad37-4cf1-a0c6-96de3db49604")]}
    return [
        Page("Sky City", "\n".join(body), "Structures", order=1),
        Page("Sky City Buildings", "\n".join(["The five buildings that generate in a [Sky City](" + ctx.link("Sky City") + ").", "",
                                              *renders(ctx, "sky_city_buildings", condenser)]), "Sky City", order=1),
        Page("Sky City Islands and Paths", "\n".join([
            "The islands, paths and decorations that make up a [Sky City](" + ctx.link("Sky City") + ").", "",
            *renders(ctx, "sky_city_islands")]), "Sky City", order=2),
        Page("Sky City Clouds", "\n".join([
            "The cloud formations that a [Sky City](" + ctx.link("Sky City") + ") is built on and surrounded by.", "",
            *renders(ctx, "sky_city_clouds")]), "Sky City", order=3),
    ]


def desert_temples(ctx):
    temples = {
        "desert_bryce": "5e96d710-0b3a-4993-b621-9a269adce460",
        "future_desert": "0c5d120c-84ec-4dcb-9421-c8631486a003",
        "grand_oasis": "fde6b914-ce63-4ed8-8359-86c3fe0a6aa0",
        "volcanic_moss_tundra": "d89b432f-4e2d-4917-b81f-e28501427d54",
    }
    body = ["Four variants of the desert temple, each generating in its own biome.", "",
            "## Where they generate", "", "| Temple | Biome | Frequency |", "|---|---|---|"]
    shots = {}
    for entry in structures.for_page("desert_temples"):
        stem = entry["file"].split("/")[1]
        s = load("structure", f"desert_temple_{stem}")
        body.append(f"| {entry['name']} | {biome_link(ctx, s['biomes'].split(':')[1])} | {placement('desert_temple_' + stem).capitalize()} |")
        shots[entry["file"]] = [(f"The {entry['name']} in game", temples[stem])]
    body += ["", *renders(ctx, "desert_temples", shots)]
    return [Page("Desert Temples", "\n".join(body), "Structures", order=2)]


def windmill(ctx):
    src = WINDMILL_JAVA.read_text()
    spreads = {k: spread(a, b) for k, a, b in re.findall(
        r"WINDMILL_(\w+)_KEY\),\s*windmillPlacement\((\d+), (\d+),", src)}
    body = ["A windmill. If the Create mod is installed, a variant with a working Create windmill generates instead.", "",
            *renders(ctx, "windmill"),
            "## Where it generates", "", "| Biome | Frequency |", "|---|---|"]
    for stem, key in [("the_netherlands", "NETHERLANDS"), ("the_netherlands_mutated", "NETHERLANDS"), ("moorlands", "PLAINS")]:
        body.append(f"| {biome_link(ctx, stem)} | {spreads[key].capitalize()} |")
    body += ["", "Windmills keep their distance from villages."]
    return [Page("Windmill", "\n".join(body), "Structures", order=3)]


def pirate_village(ctx):
    biome = biome_link(ctx, "tropical_island")
    body = [f"A shanty settlement of pillagers on the shore of the {biome}. Huts, a tavern, a market, a lookout tower, "
            "the captain's house and a wrecked ship are joined to a central plaza by boardwalks, and no two villages have quite the same layout.", "",
            "## Where it generates", "", "| | |", "|---|---|",
            f"| Biome | {biome}, on low ground by the water |",
            f"| Frequency | {placement('pirate_village').capitalize()} |", "",
            "## Inhabitants", "",
            "About ten pillagers live here and never despawn. One of them is a captain, who lives in the captain's house. "
            "More pillagers spawn over time, as they do at a pillager outpost. There are no villagers, but there is a parrot or two in a cage.", "",
            "## Loot", "",
            "Most buildings have a chest with food, arrows and a few valuables. The captain's own chest is better, and usually holds a buried treasure map.", "",
            *renders(ctx, "pirate_village")]
    return [Page("Pirate Village", "\n".join(body), "Structures", order=4)]


def pirate_cove(ctx):
    biome = biome_link(ctx, "tropical_island")
    body = [f"A giant sea cave in a rocky headland on the shore of the {biome}. Its mouth opens onto the sea, so seawater fills it, "
            "and a [shipwreck](https://minecraft.wiki/w/Shipwreck) lies in the middle under a hole in the roof.", "",
            "## Where it generates", "", "| | |", "|---|---|",
            f"| Biome | {biome}, where the land meets open water |",
            f"| Frequency | Shares its sites with the [Pirate Village]({ctx.link('Pirate Village')}): {placement('pirate_village')}, each with at most one of the two |", "",
            "## Inside", "",
            "Waterfalls run down the walls into the pool, and stalactites, vines and glow berries hang from the roof. "
            "A hoard of gold, amethyst and candles lies on the beach along one wall. The shipwreck always has at least part of its mast.", "",
            "## Loot", "",
            "The hoard has the same chests and barrels as a pirate village, including a captain's chest. "
            "The shipwreck has the three chests of any vanilla shipwreck: supplies, treasure and a map.", "",
            *renders(ctx, "pirate_cove")]
    return [Page("Pirate Cove", "\n".join(body), "Structures", order=5)]


def pages(ctx):
    def row(title, what, where):
        return f"| [{title}]({ctx.link(title)}) | {what} | {where} |"
    body = ["Structures added by ExtraBiomes. Smaller features that belong to one biome, such as palm trees "
            f"and ice spikes, are shown on that biome's page under [Biomes]({ctx.link('Biomes')}).", "",
            "| Structure | What it is | Generates in |", "|---|---|---|",
            row("Sky City", "Buildings on cloud islands, high in the sky", "Mountain and hill biomes"),
            row("Desert Temples", "Four biome-specific temples",
                "Desert Bryce, Future Desert, Grand Oasis, Volcanic Moss Tundra"),
            row("Windmill", "A windmill, with a moving version when Create is installed",
                "The Netherlands, The Netherlands Mutated, Moorlands"),
            row("Pirate Village", "A shanty settlement of pillagers, with a wrecked ship", "Tropical Island"),
            row("Pirate Cove", "A giant sea cave with a shipwreck and a hoard of gold", "Tropical Island")]
    return [Page("Structures", "\n".join(body)), *sky_city(ctx), *desert_temples(ctx), *windmill(ctx), *pirate_village(ctx), *pirate_cove(ctx)]
