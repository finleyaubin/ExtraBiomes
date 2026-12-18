import shutil
from pathlib import Path
from site_model import Page


def pages(ctx):
    note = Path(__file__).resolve().parents[2] / "content/home.md"
    text = note.read_text()
    if ctx.ext:  # local preview: links between pages need .md
        import re
        text = re.sub(r"\]\((Biomes|Structures|Features|Blocks|Items|Mobs|Recipes|Versions|Changelog)\)", r"](\1.md)", text)
    logo = Path(__file__).resolve().parents[3] / "tools/wiki_title.png"
    (ctx.out / "images").mkdir(exist_ok=True)
    shutil.copyfile(logo, ctx.out / "images/title.png")
    img = '<p align="center"><img src="images/title.png" width="600" alt="ExtraBiomes Wiki"></p>'
    return [Page("Home", text.replace("\n", f"\n\n{img}\n", 1))]
