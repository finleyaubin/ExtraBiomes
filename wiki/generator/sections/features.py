"""Features: worldgen that isn't a structure. Grouped and described in content/features.json."""
import json
import re
import sys
from fnmatch import fnmatchcase
from pathlib import Path

import loot
import structures
from site_model import Page

CONFIG = Path(__file__).resolve().parents[2] / "content/features.json"


def anchor(heading):
    return re.sub(r"[^\w\- ]", "", heading.lower()).replace(" ", "-")


def load():
    return json.loads(CONFIG.read_text())


def lookup():
    """feature id -> (page title, feature name)"""
    config = load()

    def find(fid):
        hits = [(c["page"], f["name"]) for c in config for f in c["features"]
                if any(fnmatchcase(fid, pattern) for pattern in f["ids"])]
        if len(hits) != 1:
            sys.exit(f"feature {fid!r} matches {len(hits)} entries in content/features.json; it needs exactly one")
        return hits[0]

    return find


def biome_lines(ctx, ids):
    """The list of features on a biome's page, linked to their descriptions."""
    find = lookup()
    found = sorted({find(fid) for fid in ids}, key=lambda hit: hit[1])
    return [f"- [{name}]({ctx.link(page)}#{anchor(name)})" for page, name in found]


def pages(ctx):
    find = lookup()
    biomes = {}
    for b in ctx.data["biomes"].values():
        for fid in b["features"]:
            biomes.setdefault(find(fid)[1], {})[b["name"]] = b
    total = len(ctx.data["biomes"])

    def found_in(name):
        here = sorted(biomes.get(name, {}))
        if not here:
            sys.exit(f"{name!r} in content/features.json doesn't generate in any biome")
        if len(here) == total:
            return f"**Generates in:** all [ExtraBiomes biomes]({ctx.link('Biomes')})"
        return "**Generates in:** " + ", ".join(
            f"[{n}]({ctx.link(n)})" + (" `Beta`" if biomes[name][n]["beta"] else "") for n in here)

    def linked(text):
        return re.sub(r"\(\{(.+?)\}\)", lambda m: f"({ctx.link(m[1])})", text)

    index = ["Trees, rocks, lakes and the other things ExtraBiomes scatters through its biomes. "
             f"Larger builds are under [Structures]({ctx.link('Structures')}).", "",
             "| Category | Features |", "|---|---|"]
    out = []
    for order, c in enumerate(load()):
        intro = c["intro"].replace("(Structures)", f"({ctx.link('Structures')})")
        lines = [intro, ""]
        for f in c["features"]:
            found = f"**Generates in:** {linked(f['found'])}" if "found" in f else found_in(f["name"])
            lines += [f"## {f['name']}", "", f["text"], "", found, ""]
            for table in f.get("loot", []):
                lines += loot.section(table)
            for render in structures.expand(f.get("renders", [])):
                lines += structures.section({"front": "south", **render}, ctx.out, "###")
        out.append(Page(c["page"], "\n".join(lines), "Features", order=order))
        links = ", ".join(f"[{f['name']}]({ctx.link(c['page'])}#{anchor(f['name'])})" for f in c["features"])
        index.append(f"| [{c['page']}]({ctx.link(c['page'])}) | {links} |")
    return [Page("Features", "\n".join(index)), *out]
