"""GitHub Wiki rendering for block pages.

Two styles, chosen per page in content/groups/*.json:
  infobox  an infobox and recipes for each block (Mushrooms)
  table    one table per section, then every recipe on the page printed once (wood sets)
"""
import html
from pathlib import Path

import blockmodels
import icons
import png
import structures

ROOT = Path(__file__).resolve().parents[2]
SCALE = 8
# Blocks with no texture of their own, pictured from their block model with this vanilla texture.
MODELLED = {"extrabiomes:pebble_block": "minecraft:stone", "extrabiomes:mossy_pebble_block": "minecraft:mossy_cobblestone"}


def anchor(text):
    return text.lower().replace(" ", "-")


def image(block, ctx):
    name = block["id"].split(":")[1] + ".png"
    (ctx.out / "images").mkdir(exist_ok=True)
    if block["id"] in MODELLED:
        elements, _ = blockmodels.model(blockmodels.applied_models(block["id"], {"size": "3"})[0]["model"])
        boxes = [(*e["from"], *e["to"]) for e in elements]
        texture = icons.texture(MODELLED[block["id"]])
        png.write(icons.isometric(boxes, texture, texture), ctx.out / "images" / name)
        png.upscale(ctx.out / "images" / name, ctx.out / "images" / name, 3)
    elif block["texture"]:
        png.upscale(ROOT / block["texture"], ctx.out / "images" / name, SCALE)
    else:
        ctx.icon(block["item"], block["name"])  # writes the icon file
        icon = ctx.out / "images/icons" / (block["item"].replace(":", "-") + ".png")
        png.upscale(icon, ctx.out / "images" / name, 3)
    return f'<img src="images/{name}" width="128" alt="{html.escape(block["name"])}">'


def small_icon(block, ctx):
    try:
        return ctx.icon(block["item"], block["name"])
    except ValueError:
        # icons.py can't draw this item model; show the block's own texture.
        if not block["texture"]:
            raise
        image(block, ctx)
        name = block["id"].split(":")[1] + ".png"
        label = html.escape(block["name"])
        return f'<img src="images/{name}" width="48" alt="{label}" title="{label}">'


def biome_link(b, ctx):
    if b["id"].startswith("extrabiomes:"):
        return f'<a href="{ctx.link(b["name"])}">{b["name"]}</a>'
    return f'<a href="https://minecraft.wiki/w/{b["name"].replace(" ", "_")}">{b["name"]}</a>'


def found_in(block, ctx):
    found = []
    for where, label in [("surface", "Surface"), ("caves", "Caves")]:
        biomes = block["found_in"][where]
        ours = [b for b in biomes if b["id"].startswith("extrabiomes:")]
        # "Every biome" tolerates one straggler: a newly added biome shouldn't turn this into a 30-line list.
        if len(ours) >= block["biome_total"]:
            rest = [biome_link(b, ctx) for b in biomes if b not in ours]
            found.append(f"<i>{label}:</i><br>" + "<br>".join(["Under every ExtraBiomes biome" if where == "caves" else "Every ExtraBiomes biome"] + rest))
        elif len(biomes) > 8:
            found.append(f"<details><summary><i>{label}:</i> {len(biomes)} biomes</summary>" + "<br>".join(biome_link(b, ctx) for b in biomes) + "</details>")
        elif biomes:
            found.append(f"<i>{label}:</i><br>" + "<br>".join(biome_link(b, ctx) for b in biomes))
    if block["structures"]:
        found.append("<i>Structures:</i><br>" + "<br>".join(block["structures"]))
    return "<br><br>".join(found)


def infobox(block, ctx):
    badge = " <code>Beta</code>" if block["beta"] else ""
    rows = [f'<tr><th colspan="2">{block["name"]}{badge}</th></tr>',
            f'<tr><td colspan="2" align="center">{image(block, ctx)}</td></tr>']
    facts = [("Found in", found_in(block, ctx) or "Doesn't generate naturally"),
             ("Drops", "<br>".join(block["drops"]) or "Nothing"),
             ("Light level", block["light"] or "None"),
             ("Flammable", block["flammable"]),
             ("ID", f'<code>{block["id"]}</code>')]
    rows += [f'<tr><td><b>{k}</b></td><td>{v}</td></tr>' for k, v in facts]
    return ['<table align="right" width="300">', *rows, "</table>", ""]


def photos(group):
    out = []
    for p in group["photos"]:
        out += [f'<img src="{p["url"]}" width="100%" alt="{html.escape(p["alt"])}">', ""]
    return out


def contents(titles):
    return ["**Contents:** " + " · ".join(f"[{t}](#{anchor(t)})" for t in titles), ""]


def infobox_page(group, ctx):
    lines = [group["intro"], "", *photos(group), *contents(s["title"] for s in group["sections"])]
    for s in group["sections"]:
        lines += [f"## {s['title']}", ""]
        for block in s["blocks"]:
            lines += infobox(block, ctx)
            lines += [f"### {block['name']}" if block is not s["blocks"][0] else "", ""]
            for heading, key in [("Crafting", "made_by"), ("Used in", "used_in")]:
                if block[key]:
                    lines += [f"#### {heading}", ""]
                    for r in block[key]:
                        lines += [f"*{r['result']}*", ""] + ctx.recipe(r)
            if not block["made_by"] and not block["used_in"]:
                lines += ["Not used in any ExtraBiomes recipes.", ""]
            lines += ['<br clear="all">', ""]
            for entry in structures.for_page(f"group:{block['id']}"):
                lines += structures.section(entry, ctx.out, "####")
    return "\n".join(lines)


def block_table(blocks, ctx):
    light = any(b["light"] for b in blocks)
    head = ["", "Block", "Found in", "Drops", "Flammable"] + (["Light"] if light else [])
    rows = ["<table>", "<tr>" + "".join(f"<th>{h}</th>" for h in head) + "</tr>"]
    for b in blocks:
        badge = " <code>Beta</code>" if b["beta"] else ""
        cells = [small_icon(b, ctx),
                 f'<b>{b["name"]}</b>{badge}<br><sub><code>{b["id"]}</code></sub>',
                 found_in(b, ctx) or "—",
                 "<br>".join(b["drops"]) or "Nothing",
                 b["flammable"]] + ([b["light"] or "—"] if light else [])
        rows.append("<tr>" + "".join(f"<td>{c}</td>" for c in cells) + "</tr>")
    return rows + ["</table>", ""]


def recipe_list(recipes, ctx):
    """One entry per result: the main recipe, with any other ways to make it folded away."""
    by_result = {}
    for r in recipes:
        by_result.setdefault(r["result_id"], []).append(r)
    lines = []
    for same in by_result.values():
        same.sort(key=lambda r: (r["type"] == "stonecutting", r["file"]))
        first, *rest = same
        badge = " `Beta`" if first.get("beta") else ""
        lines += [f"#### {first['result']}{badge}", ""] + ctx.recipe(first)
        if rest:
            ways = "1 other way" if len(rest) == 1 else f"{len(rest)} other ways"
            lines += ["<details>", f"<summary>{ways} to make {html.escape(first['result'])}</summary>", ""]
            for r in rest:
                lines += ctx.recipe(r)
            lines += ["</details>", ""]
    return lines


def table_page(group, ctx):
    blocks = [b for s in group["sections"] for b in s["blocks"]]
    own = {i for b in blocks for i in (b["id"], b["item"])}
    making, using = {}, {}
    for b in blocks:
        for r in b["made_by"]:
            making[r["file"]] = r
    for b in blocks:
        for r in b["used_in"]:
            if r["result_id"] not in own:
                using[r["file"]] = r
    titles = [s["title"] for s in group["sections"]]
    titles += ["Crafting"] if making else []
    titles += ["Other recipes using these blocks"] if using else []
    lines = [group["intro"], "", *photos(group), *contents(titles),
             "A dash under *Found in* means the block doesn't generate naturally.", ""]
    for s in group["sections"]:
        lines += [f"## {s['title']}", ""] + block_table(s["blocks"], ctx)
    if making:
        lines += ["## Crafting", ""] + recipe_list(making.values(), ctx)
        without = [b["name"] for b in blocks if not b["made_by"] and b["id"].split(":")[1].endswith("_sign")]
        if without:
            lines += [f"ExtraBiomes has no crafting recipe for the {', '.join(without)}.", ""]
    if using:
        lines += ["## Other recipes using these blocks", ""] + recipe_list(using.values(), ctx)
    return "\n".join(lines)


def page(group, ctx):
    return (table_page if group["style"] == "table" else infobox_page)(group, ctx)
