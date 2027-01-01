"""Animated textures: a tall PNG of frames plus a .mcmeta saying how long each one shows."""
import json

import png

TICK_MS = 50


class Flipbook:
    def __init__(self, frames, ticks):
        self.frames, self.ticks = frames, ticks
        self.cycle = sum(ticks)

    def at(self, tick):
        tick %= self.cycle
        for rows, duration in zip(self.frames, self.ticks):
            if tick < duration:
                return rows
            tick -= duration

    def starts(self):
        return [sum(self.ticks[:i]) for i in range(len(self.ticks))]

    def map(self, change):
        return Flipbook([change(rows) for rows in self.frames], self.ticks)


def load(path):
    """Plain rows for a still texture, a Flipbook for an animated one."""
    rows = png.read(path)
    meta = path.parent / (path.name + ".mcmeta")
    if not meta.exists():
        return rows
    animation = json.loads(meta.read_text()).get("animation")
    if animation is None:
        return rows
    width = animation.get("width", len(rows[0]))
    height = animation.get("height", width)
    default = animation.get("frametime", 1)
    steps = animation.get("frames") or range(len(rows) // height)
    steps = [s if isinstance(s, dict) else {"index": s} for s in steps]
    frames = [[row[:width] for row in rows[s["index"] * height:(s["index"] + 1) * height]] for s in steps]
    return Flipbook(frames, [s.get("time", default) for s in steps])
