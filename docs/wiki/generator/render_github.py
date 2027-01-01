#!/usr/bin/env python3
"""Build the GitHub Wiki from wiki/build/data.json, wiki/content/ and the modules in sections/.

Each module in sections/ defines pages(ctx) and returns a list of site.Page. It can also define
page_notes(ctx), returning {page title: [Markdown line]}, to put callouts at the top of any page. This file knows nothing
about any particular section: it assembles the hierarchy, sidebar and breadcrumbs, and checks links.

  --local          add .md to links, for an editor's Markdown preview
  WIKI_OUT=<dir>   build somewhere other than wiki/build/github
  WIKI_SKIP_STRUCTURES=1   don't render structure images (much faster)
"""
import importlib
import json
import os
import pkgutil
import re
import shutil
import sys
from pathlib import Path

import color_swatches
import history
import item_links
import sections
import site_model
from site_model import Context, slug

WIKI = Path(__file__).resolve().parents[1]
OUT = Path(os.environ.get("WIKI_OUT") or WIKI / "build/github").resolve()
EXT = ".md" if "--local" in sys.argv else ""
TOP = ["Home", "Biomes", "Structures", "Features", "Blocks", "Items", "Mobs", "Recipes", "Versions", "Changelog"]


def main():
    data = json.loads((WIKI / "build/data.json").read_text())
    if OUT.exists():
        if any(OUT.iterdir()) and not (OUT / "_Sidebar.md").exists() and not (OUT / "images").exists():
            sys.exit(f"{OUT} isn't empty and doesn't look like a previous build; refusing to clear it")
        shutil.rmtree(OUT)
    OUT.mkdir(parents=True)
    ctx = Context(data, OUT, EXT)
    pages, notes = {}, {}
    for mod in sorted(m.name for m in pkgutil.iter_modules(sections.__path__)):
        module = importlib.import_module(f"sections.{mod}")
        for title, lines in getattr(module, "page_notes", lambda _: {})(ctx).items():
            notes.setdefault(title, []).extend(lines)
        for p in module.pages(ctx):
            key = slug(p.title).lower()
            if key in pages:
                sys.exit(f"two pages are called {p.title!r}")
            pages[key] = p
    if not os.environ.get("WIKI_SKIP_STRUCTURES"):
        import structures
        unused = {p.relative_to(structures.NBT).with_suffix("").as_posix() for p in structures.NBT.rglob("*.nbt")}
        weathered_in_game = {f"stone_pillars/stone_pillar_{n}" for n in (1, 2, 3)}
        unused -= structures.shown | weathered_in_game | {"empty", "block_grid_void", "sky_city_edit_void", "sky_city/sky_door_open", "sky_city/sky_door_close"}
        for name in sorted(unused):
            print(f"  warning: {name}.nbt isn't rendered on any page")
    by_title = {p.title: p for p in pages.values()}
    for title in notes.keys() - by_title.keys():
        sys.exit(f"there's a note for {title!r}, which isn't a page")
    children = {}
    for p in pages.values():
        if p.parent is not None and p.parent not in by_title:
            sys.exit(f"{p.title!r} has parent {p.parent!r}, which isn't a page")
        children.setdefault(p.parent, []).append(p)
    for kids in children.values():
        kids.sort(key=lambda p: (TOP.index(p.title) if p.title in TOP else p.order, p.title))

    def link(p):
        return f"[{p.title}]({ctx.link(p.title)})" + (" `Beta`" if p.beta else "")

    for p in pages.values():
        trail, q = [], p
        while q.parent:
            q = by_title[q.parent]
            trail.insert(0, f"[{q.title}]({ctx.link(q.title)})")
        out = [" › ".join(trail + [p.title]), ""] if trail else []
        for note in notes.get(p.title, []):
            out += [f"> {note}", ""]
        out.append(p.body.strip())
        kids = children.get(p.title, [])
        if kids:
            out += ["", "## In this section", ""] + [f"- {link(k)}" for k in kids]
        (OUT / f"{slug(p.title)}.md").write_text("\n".join(out) + "\n")

    def tree(p, depth):
        kids = children.get(p.title, [])
        if not kids:
            return [f"{'  ' * depth}- {link(p)}"]
        out = [f"{'  ' * depth}- {link(p)}"]
        for k in kids:
            out += tree(k, depth + 1)
        return out

    side = []
    for p in children.get(None, []):
        kids = children.get(p.title, [])
        if kids:
            side += ["<details>", f"<summary><b>{p.title}</b></summary>", "", f"- [Overview]({ctx.link(p.title)})"]
            for k in kids:
                side += tree(k, 0)
            side += ["", "</details>", ""]
        else:
            side += [f"**{link(p)}**", ""]
    (OUT / "_Sidebar.md").write_text("\n".join(side))

    history.apply(ctx, OUT)
    item_links.apply(ctx, OUT)
    color_swatches.apply(OUT)

    broken = []
    for f in OUT.glob("*.md"):
        s = f.read_text()
        for t in re.findall(r"\]\(([^)\s]+)\)", s) + re.findall(r'(?:href|src)="([^"]+)"', s):
            if t.startswith(("http", "#", "mailto:")):
                continue
            t = t.split("#")[0]
            target = OUT / t if t.startswith("images/") else OUT / (t if EXT else f"{t}.md")
            if not target.exists():
                broken.append(f"  {f.name} -> {t}")
    print(f"{len(pages)} pages -> {OUT}")
    if broken:
        sys.exit(f"{len(broken)} broken links:\n" + "\n".join(broken[:40]))


if __name__ == "__main__":
    main()
