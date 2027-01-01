"""What a section module works with: Page, and the Context passed to pages(ctx)."""
import html
from dataclasses import dataclass

import icons


@dataclass
class Page:
    title: str            # unique across the wiki; also the URL
    body: str             # Markdown, without breadcrumbs or a list of child pages (both are added)
    parent: str | None = None   # title of the parent page; None for top level
    order: int = 0        # sort key among siblings, then title
    beta: bool = False


def slug(title):
    return title.replace(" ", "-").replace("&", "and")


_icons = {}
OUT = None


def icon(item_id, name):
    label = html.escape(name)
    if item_id.startswith("#"):
        return label
    if item_id not in _icons:
        directory = OUT / "images/icons"
        directory.mkdir(parents=True, exist_ok=True)
        _icons[item_id] = icons.write(item_id, directory)
    return f'<img src="images/icons/{_icons[item_id]}" width="48" alt="{label}" title="{label}">'


def slot(item_id, name):
    content = icon(item_id, name) if item_id else "&nbsp;"
    return f'<td align="center" width="80" height="64">{content}</td>'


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


class Context:
    def __init__(self, data, out, ext):
        global OUT
        self.data, self.out, self.ext = data, out, ext
        OUT = out

    def link(self, title):
        """href of another page, by its title."""
        return slug(title) + self.ext

    def icon(self, item_id, name):
        """<img> tag with the inventory icon for an item or block id."""
        return icon(item_id, name)

    def recipe(self, r):
        """Markdown lines for one recipe from data['recipes']."""
        return recipe(r)
