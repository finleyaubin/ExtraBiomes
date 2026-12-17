"""GitHub Wiki rendering for group pages."""
import html
from pathlib import Path

import png

ROOT = Path(__file__).resolve().parents[2]
SCALE = 8


def anchor(text):
    return text.lower().replace(" ", "-")


def image(block, out):
    if not block["texture"]:
        return ""
    name = block["id"].split(":")[1] + ".png"
    (out / "images").mkdir(exist_ok=True)
    png.upscale(ROOT / block["texture"], out / "images" / name, SCALE)
    return f'<img src="images/{name}" width="128" alt="{html.escape(block["name"])}">'


def biome_link(b, ext):
    if b["id"].startswith("extrabiomes:"):
        return f'<a href="{b["name"].replace(" ", "-")}{ext}">{b["name"]}</a>'
    return f'<a href="https://minecraft.wiki/w/{b["name"].replace(" ", "_")}">{b["name"]}</a>'


def infobox(block, out, ext):
    rows = [f'<tr><th colspan="2">{block["name"]}</th></tr>']
    img = image(block, out)
    if img:
        rows.append(f'<tr><td colspan="2" align="center">{img}</td></tr>')
    found = []
    for where, label in [("surface", "Surface"), ("caves", "Caves")]:
        biomes = block["found_in"][where]
        ours = [b for b in biomes if b["id"].startswith("extrabiomes:")]
        if len(ours) == block["biome_total"]:
            rest = [biome_link(b, ext) for b in biomes if b not in ours]
            found.append(f"<i>{label}:</i><br>" + "<br>".join(["Under every ExtraBiomes biome" if where == "caves" else "Every ExtraBiomes biome"] + rest))
        elif biomes:
            found.append(f"<i>{label}:</i><br>" + "<br>".join(biome_link(b, ext) for b in biomes))
    found = "<br><br>".join(found) or "Doesn't generate naturally"
    facts = [("Found in", found), ("Drops", "<br>".join(block["drops"]) or "Nothing"),
             ("Light level", block["light"] or "None"),
             ("Flammable", "Yes" if block["flammable"] else "No"),
             ("ID", f'<code>{block["id"]}</code>')]
    rows += [f'<tr><td><b>{k}</b></td><td>{v}</td></tr>' for k, v in facts]
    return ['<table align="right" width="300">', *rows, "</table>", ""]


def page(group, out, ext, render_recipe):
    lines = [group["intro"], "", "**Contents:** " +
             " · ".join(f"[{s['title']}](#{anchor(s['title'])})" for s in group["sections"]), ""]
    for s in group["sections"]:
        lines += [f"## {s['title']}", ""]
        for block in s["blocks"]:
            lines += infobox(block, out, ext)
            lines += [f"### {block['name']}" if block is not s["blocks"][0] else "", ""]
            for heading, key in [("Crafting", "made_by"), ("Used in", "used_in")]:
                if block[key]:
                    lines += [f"#### {heading}", ""]
                    for r in block[key]:
                        lines += [f"*{r['result']}*", ""] + render_recipe(r)
            if not block["made_by"] and not block["used_in"]:
                lines += ["Not used in any ExtraBiomes recipes.", ""]
            lines += ['<br clear="all">', ""]
    return "\n".join(lines)
