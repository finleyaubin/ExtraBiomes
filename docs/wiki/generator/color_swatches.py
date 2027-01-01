"""Put a small colour square in front of every hex colour code."""
import re

import png

HEX = re.compile(r"(`?)(?<![\w/&#-])(#[0-9a-fA-F]{6})(?![\w-])\1")
MARKUP = re.compile(r"(<[^>]+>|!?\[[^\]]*\]\([^)]*\)|^#+ [^\n]*)", re.M)
SIZE = 12


def swatch(hex_code, folder):
    rgb = tuple(int(hex_code[i:i + 2], 16) for i in (1, 3, 5))
    rows = [[(*rgb, 255) if 0 < x < SIZE - 1 and 0 < y < SIZE - 1 else (90, 90, 90, 255) for x in range(SIZE)] for y in range(SIZE)]
    name = f"{hex_code[1:].lower()}.png"
    png.write(rows, folder / name)
    return f'<img src="images/colors/{name}" width="{SIZE}" height="{SIZE}" alt="">'


def apply(out):
    folder = out / "images/colors"
    folder.mkdir(parents=True, exist_ok=True)

    def add(chunk):
        return HEX.sub(lambda m: f"{swatch(m[2], folder)} {m[0]}", chunk)

    for f in out.glob("*.md"):
        parts = MARKUP.split(f.read_text())
        f.write_text("".join(p if i % 2 else add(p) for i, p in enumerate(parts)))
