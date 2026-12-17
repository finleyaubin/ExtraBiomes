from pathlib import Path
from site_model import Page


def pages(ctx):
    note = Path(__file__).resolve().parents[2] / "content/home.md"
    text = note.read_text()
    if ctx.ext:  # local preview: links between pages need .md
        import re
        text = re.sub(r"\]\((Biomes|Structures|Features|Blocks|Items|Mobs|Recipes|Versions|Changelog)\)", r"](\1.md)", text)
    return [Page("Home", text)]
