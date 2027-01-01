"""Split the witch_hat bones placed on each Bedrock mob model into a hat geometry laid out like vanilla's witch texture.

Usage:
    python tools/build_witch_hats.py

Rerun after moving a hat in Blockbench. The mob models stay the source of truth; their render controllers hide the hats.
"""
import glob
import json
import os

from bedrock_features import write_json

RP = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "ExtraBiomes - Bedrock", "packs", "RP")
MOBS = ["giant_tortoise", "harpy", "hoppleshroom", "jellyfish", "piranha", "puckoo", "treefrog", "worm"]
# Where each part of vanilla's witch hat sits in its texture -> the part's unscaled size, which its UVs follow.
VANILLA_PARTS = {64: (10, 2, 10), 76: (7, 4, 7), 87: (4, 4, 4), 95: (1, 2, 1)}


def mob_bones(mob):
    with open(os.path.join(RP, "models", "entity", f"{mob}.geo.json"), encoding="utf-8-sig") as f:
        data = json.load(f)
    geometries = data.get("minecraft:geometry") or [v for k, v in data.items() if k.startswith("geometry")]
    return {bone["name"]: bone for bone in geometries[0]["bones"]}


def box_uv(u, v, width, height, depth):
    def face(x, y, w, h):
        return {"uv": [x, y], "uv_size": [w, h]}
    return {"north": face(u + depth, v + depth, width, height),
            "south": face(u + 2 * depth + width, v + depth, width, height),
            "east": face(u, v + depth, depth, height),
            "west": face(u + depth + width, v + depth, depth, height),
            "up": face(u + depth + width, v + depth, -width, -depth),
            "down": face(u + depth + 2 * width, v, -width, depth)}


def textured(cube):
    u, v = cube["uv"]
    converted = {**cube, "uv": box_uv(u, v, *VANILLA_PARTS[v])}
    # Scaling in Blockbench can leave a cube that only has a size because of its inflate.
    if min(cube["size"]) < 0:
        inflate = converted.pop("inflate")
        converted["origin"] = [round(c - inflate, 5) for c in cube["origin"]]
        converted["size"] = [round(c + 2 * inflate, 5) for c in cube["size"]]
    return converted


def hat_bones(bones):
    hats = [bone for name, bone in bones.items() if name.startswith("witch_hat")]
    assert hats, "no witch_hat bone"
    # The parents come along empty so the mob's animations move the hat with it.
    ancestors = []
    parent = hats[0].get("parent")
    while parent:
        ancestors.insert(0, {k: v for k, v in bones[parent].items() if k not in ("cubes", "locators")})
        parent = bones[parent].get("parent")
    return ancestors + [{**bone, "cubes": [textured(c) for c in bone["cubes"]]} for bone in hats]


def main():
    for mob in MOBS:
        write_json(os.path.join(RP, "models", "entity", "witch_hats"), f"{mob}.geo", {
            "format_version": "1.12.0",
            "minecraft:geometry": [{
                "description": {"identifier": f"geometry.witch_hat.{mob}", "texture_width": 64, "texture_height": 128,
                                "visible_bounds_width": 6, "visible_bounds_height": 6,
                                "visible_bounds_offset": [0, 1, 0]},
                "bones": hat_bones(mob_bones(mob))}]})


if __name__ == "__main__":
    main()
