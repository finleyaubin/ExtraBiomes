"""Link every item, block and biome mention: to its section of this wiki if it has one, otherwise to minecraft.wiki."""
import html
import re

import vanilla_worldgen
from site_model import slug

ITEM_PAGES = ["Food", "Tools and Armour", "Other Items", "Boats", "Spawn Eggs"]
ICON = re.compile(r'<img src="(?:images/icons/minecraft-|https://raw\.githubusercontent\.com/YozakuraStudios)[^>]*?title="([^"]+)"[^>]*>')
ANY_ICON = re.compile(r'<img src="(?:images/icons/|https://raw\.githubusercontent\.com/YozakuraStudios)[^>]*?title="([^"]+)"[^>]*>')
PROTECTED = re.compile(r"""(
      <a\b.*?</a> | <summary>.*?</summary> | <th\b.*?</th> | <[^>]+>
    | !?\[[^\]]*\]\([^)]*\) | `[^`]*` | ^\#+\ [^\n]*
)""", re.X | re.M | re.S)
# A one-word name is only an item mention when it stands alone, as in a table cell or a recipe.
BEFORE_ITEM = re.compile(r"(^|\||×|:|\+)\s*$")
AFTER_ITEM = re.compile(r"^\s*($|\||\(|\+)")


def anchor(heading):
    return re.sub(r"[^\w\- ]", "", heading.lower()).replace(" ", "-")


def targets(ctx, out):
    def headings(title):
        return re.findall(r"^#{2,3} (.+?)(?: `Beta`)?$", (out / f"{slug(title)}.md").read_text(), re.M)

    found = vanilla_worldgen.biomes()
    for biome in ctx.data["biomes"].values():
        found[biome["name"]] = ctx.link(biome["name"])
    for f in out.glob("*.md"):
        for name in ICON.findall(f.read_text()):
            name = html.unescape(name)
            found[name] = "https://minecraft.wiki/w/" + re.sub(r" \(.*\)$", "", name).replace(" ", "_")
    for group in ctx.data["groups"]:
        sections = set(headings(group["title"]))
        for section in group["sections"]:
            for block in section["blocks"]:
                heading = next((h for h in (block["name"], section["title"]) if h in sections), None)
                found[block["name"]] = ctx.link(group["title"]) + (f"#{anchor(heading)}" if heading else "")
    for page in ITEM_PAGES:
        for name in headings(page):
            found[name] = f"{ctx.link(page)}#{anchor(name)}"
    return found


def link_page(text, own_page, links, names):
    def tag(href, body):
        return f'<a href="{href}">{body}</a>'

    def link_icons(chunk):
        parts = re.split(r"(<a\b.*?</a>)", chunk, flags=re.S)
        return "".join(p if p.startswith("<a") else
                       ANY_ICON.sub(lambda m: tag(links[html.unescape(m[1])], m[0]) if html.unescape(m[1]) in links else m[0], p)
                       for p in parts)

    def link_text(chunk):
        def replace(m):
            name = m[1]
            href = links[name]
            if href == own_page:
                return m[0]
            if " " not in name:
                line_before = re.split(r"\n", chunk[:m.start()])[-1]
                line_after = chunk[m.end():].split("\n")[0]
                if not (BEFORE_ITEM.search(line_before) and AFTER_ITEM.search(line_after)):
                    return m[0]
            return tag(href, m[0])
        return names.sub(replace, chunk)

    pieces = PROTECTED.split(link_icons(text))
    return "".join(p if i % 2 else link_text(p) for i, p in enumerate(pieces))


def apply(ctx, out):
    links = targets(ctx, out)
    names = re.compile(r"(?<![\w-])(" + "|".join(map(re.escape, sorted(links, key=len, reverse=True))) + r")s?(?![\w-])")
    for f in out.glob("*.md"):
        if f.name != "_Sidebar.md":
            own = ctx.link(f.stem)
            f.write_text(link_page(f.read_text(), own, links, names))
