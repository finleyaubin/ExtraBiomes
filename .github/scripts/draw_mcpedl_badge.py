"""Redraws the MCPEDL badge from the Bedrock CurseForge one, whose download count includes MCPEDL's."""
import base64
import re
import sys
import urllib.request
from pathlib import Path

CURSEFORGE_BADGE = ("https://modfolio.creeperkatze.dev/curseforge/project/918166/downloads"
                    "?backgroundColor=241f31&color=5ccf61")
ICON = Path(__file__).parents[2] / "docs/images/badges/mcpedl-icon.png"


def draw_badge(curseforge_svg):
    data = base64.b64encode(ICON.read_bytes()).decode()
    icon = (f'<image x="6" y="6" width="18" height="18" style="image-rendering:pixelated" '
            f'href="data:image/png;base64,{data}"/>')
    badge, swapped = re.subn(r'<svg x="6" y="6".*?</svg>', icon, curseforge_svg, flags=re.DOTALL)
    if swapped != 1:
        sys.exit("CurseForge badge layout changed: its logo was not found")
    return badge


request = urllib.request.Request(CURSEFORGE_BADGE, headers={"User-Agent": "badge-updater"})
with urllib.request.urlopen(request) as response:
    Path(sys.argv[1]).write_text(draw_badge(response.read().decode()))
