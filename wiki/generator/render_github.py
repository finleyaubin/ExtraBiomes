#!/usr/bin/env python3
"""Render wiki/build/data.json + wiki/content/ as GitHub Wiki pages in wiki/build/github/.

--local adds .md to links, so they're clickable in an editor's Markdown preview.
"""
import html
import json
import shutil
import sys
from pathlib import Path

import icons
import render_group

WIKI = Path(__file__).resolve().parents[1]
OUT = WIKI / "build/github"
EXT = ".md" if "--local" in sys.argv else ""


def slug(name):
    return name.replace(" ", "-")


def link(b):
    return f"[{b['name']}]({slug(b['name'])}{EXT})"


def title(s):
    return s.replace("/", ": ").replace("_", " ").capitalize()


def page(stem, b, names):
    content = WIKI / f"content/biomes/{stem}.md"
    lines = [content.read_text().strip() if content.exists() else "_No description yet._", "",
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
            lines.append(f"| {names[e['id']]} | {size} | {e['weight']} | {share} |")
        lines.append("")
    if b["features"]:
        lines += ["## ExtraBiomes features", ""] + [f"- {title(f)}" for f in b["features"]] + [""]
    if b["tags"]:
        lines += ["## Biome tags", ""] + [f"- `#{t}`" for t in b["tags"]] + [""]
    lines += ["---", "_Java Edition. Everything below the description is generated from the mod's files._", ""]
    return "\n".join(lines)


RECIPE_PAGES = {
    "Crafting Recipes": ["crafting_shaped", "crafting_shapeless"],
    "Cooking Recipes": ["smelting", "blasting", "smoking", "campfire_cooking"],
    "Stonecutting Recipes": ["stonecutting"],
}


_icons = {}


def icon(item_id, name):
    label = html.escape(name)
    if item_id.startswith("#"):
        return label
    if item_id not in _icons:
        directory = OUT / "images/icons"
        directory.mkdir(parents=True, exist_ok=True)
        _icons[item_id] = icons.write(item_id, directory)
    return f'<img src="images/icons/{_icons[item_id]}" width="48" height="48" alt="{label}" title="{label}">'


def slot(item_id, name):
    content = icon(item_id, name) if item_id else "&nbsp;"
    return f'<td align="center" width="64" height="64">{content}</td>'


def recipe(r):
    output = icon(r["result_id"], r["result"]) + (f" <b>×{r['count']}</b>" if r["count"] > 1 else "")
    if r["type"] == "crafting_shaped":
        width = max(map(len, r["grid"]))
        rows = []
        for names, ids in zip(r["grid"], r["grid_ids"]):
            pad = [None] * (width - len(ids))
            rows.append("".join(slot(i, n) for i, n in zip(ids + pad, names + pad)))
        used = [n for row in r["grid"] for n in row if n]
    else:
        rows = ["".join(slot(i, n) for i, n in zip(r["input_ids"], r["ingredients"]))]
        width, used = len(r["ingredients"]), r["ingredients"]
    span = f' rowspan="{len(rows)}"'
    rows[0] += f'<td align="center" width="40"{span}>→</td><td align="center" width="100"{span}>{output}</td>'
    caption = " + ".join(f"{used.count(n)}× {n}" for n in dict.fromkeys(used))
    if r["type"] == "crafting_shapeless":
        caption = "Shapeless: " + caption
    elif r["type"] == "stonecutting":
        caption = "Stonecutter: " + caption
    elif r["type"] != "crafting_shaped":
        station = {"smelting": "Furnace", "blasting": "Blast furnace",
                   "smoking": "Smoker", "campfire_cooking": "Campfire"}[r["type"]]
        caption = f"{station}: {r['ingredients'][0]} ({r['seconds']:g}s, {r['experience']:g} XP)"
    return ["<table>", *(f"<tr>{row}</tr>" for row in rows), "</table>", "",
            f"<sub>{html.escape(caption)}</sub>", ""]


def recipe_page(recipes):
    by_result = {}
    for r in sorted(recipes, key=lambda r: (r["result"], r["file"])):
        by_result.setdefault(r["result"], []).append(r)
    lines = [f"{len(recipes)} recipes. Generated from the mod's files (Java Edition).", ""]
    for result, group in by_result.items():
        lines += [f"## {result}", ""]
        for r in group:
            lines += recipe(r)
    return "\n".join(lines)


def main():
    data = json.loads((WIKI / "build/data.json").read_text())
    shutil.rmtree(OUT, ignore_errors=True)
    OUT.mkdir(parents=True)
    biomes = sorted(data["biomes"].items(), key=lambda kv: kv[1]["name"])
    for stem, b in biomes:
        (OUT / f"{slug(b['name'])}.md").write_text(page(stem, b, data["entity_names"]))
    index = "\n".join(f"- {link(b)}" for _, b in biomes)
    recipe_links = []
    for name, types in RECIPE_PAGES.items():
        subset = [r for r in data["recipes"] if r["type"] in types]
        (OUT / f"{slug(name)}.md").write_text(recipe_page(subset))
        recipe_links.append(f"- [{name}]({slug(name)}{EXT})")
    recipe_index = "\n".join(recipe_links)
    group_links = []
    for group in data["groups"]:
        (OUT / f"{slug(group['title'])}.md").write_text(render_group.page(group, OUT, EXT, recipe))
        group_links.append(f"- [{group['title']}]({slug(group['title'])}{EXT})")
    group_index = "\n".join(group_links)
    home = WIKI / "content/home.md"
    note = home.read_text() + "\n" if home.exists() else ""
    (OUT / "Home.md").write_text(f"# ExtraBiomes Wiki\n\n{note}## Blocks\n\n{group_index}\n\n## Recipes\n\n{recipe_index}\n\n## Biomes\n\n{index}\n")
    (OUT / "_Sidebar.md").write_text(f"**[Home](Home{EXT})**\n\n**Blocks**\n\n{group_index}\n\n**Recipes**\n\n{recipe_index}\n\n**Biomes**\n\n{index}\n")
    print(f"{len(biomes) + 2 + len(RECIPE_PAGES) + len(data["groups"])} pages -> {OUT}")


if __name__ == "__main__":
    main()
