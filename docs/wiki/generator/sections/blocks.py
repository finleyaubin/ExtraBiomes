"""Blocks, Wood Types, and one page per config in content/groups/."""
import render_group
from site_model import Page

ASSETS = "https://github.com/user-attachments/assets/"


def index_table(ctx, groups):
    rows = ["<table>", "<tr><th></th><th>Page</th><th>Blocks</th><th>What's on it</th></tr>"]
    for g in groups:
        blocks = [b for s in g["sections"] for b in s["blocks"]]
        lead = next((b for b in blocks if b["id"].endswith("_planks")), blocks[0])
        badge = " <code>Beta</code>" if all(b["beta"] for b in blocks) else ""
        rows.append(f'<tr><td>{ctx.icon(lead["item"], lead["name"])}</td>'
                    f'<td><a href="{ctx.link(g["title"])}"><b>{g["title"]}</b></a>{badge}</td>'
                    f'<td align="right">{len(blocks)}</td><td>{g["blurb"]}</td></tr>')
    return rows + ["</table>"]


def pages(ctx):
    groups = sorted(ctx.data["groups"], key=lambda g: (g["order"], g["title"]))
    wood = [g for g in groups if g["parent"] == "Wood Types"]
    top = [g for g in groups if g["parent"] == "Blocks"]
    total = sum(len(s["blocks"]) for g in groups for s in g["sections"])
    wood_total = sum(len(s["blocks"]) for g in wood for s in g["sections"])

    body = [f"ExtraBiomes adds {total} blocks. Each page lists where its blocks generate, what they drop, "
            "whether they burn, their IDs and their recipes.", "",
            f'<img src="{ASSETS}37fc29bd-7bed-4c54-9e94-e18a149d5e5a" width="100%" alt="All of the blocks added by the mod">', "",
            f"The {len(wood)} wood sets ({wood_total} blocks) are under [Wood Types]({ctx.link('Wood Types')}). Everything else:", "",
            *index_table(ctx, top)]
    wood_body = ["Each wood type has logs, wood and stripped versions of both, planks, stairs, a slab, a fence and fence gate, "
                 "a door, a trapdoor, a button, a pressure plate, a sign, a hanging sign and a shelf. "
                 "All except Gilded Sky also have leaves and a sapling.", "",
                 f'<img src="{ASSETS}492dcf03-bcd9-41f8-870a-639d1bdf770c" width="100%" alt="Shelves made from the ExtraBiomes wood types">', "",
                 *index_table(ctx, wood)]

    out = [Page("Blocks", "\n".join(body)), Page("Wood Types", "\n".join(wood_body), "Blocks", order=1)]
    for g in groups:
        blocks = [b for s in g["sections"] for b in s["blocks"]]
        out.append(Page(g["title"], render_group.page(g, ctx), g["parent"], order=g["order"],
                        beta=all(b["beta"] for b in blocks)))
    return out
