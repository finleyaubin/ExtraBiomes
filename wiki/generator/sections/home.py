import shutil
from pathlib import Path
from site_model import Page


def pages(ctx):
    note = Path(__file__).resolve().parents[2] / "content/home.md"
    text = note.read_text()
    if ctx.ext:  # local preview: links between pages need .md
        import re
        text = re.sub(r"\]\((Biomes|Structures|Features|Blocks|Items|Mobs|Recipes|Versions|Changelog)\)", r"](\1.md)", text)
    logo = Path(__file__).resolve().parents[3] / "ExtraBiomes - Bedrock/packs/RP/pack_icon.png"
    (ctx.out / "images").mkdir(exist_ok=True)
    shutil.copyfile(logo, ctx.out / "images/logo.png")
    img = '<p align="center"><img src="images/logo.png" width="360" alt="ExtraBiomes logo"></p>'
    return [Page("Home", text.replace("\n", f"\n\n{img}\n", 1))]
