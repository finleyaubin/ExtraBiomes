"""Turn the witch_hat bones placed on each Bedrock mob model into the Java edition's hat shapes and copy their textures across.

Usage:
    python tools/build_java_witch_hats.py

Rerun after moving a hat in Blockbench or editing a hat texture. The Bedrock pack stays the source of truth.
"""
import os
import shutil

from build_witch_hats import MOBS, RP, VANILLA_PARTS, mob_bones
from geo2java import fnum, frad

TEXTURES = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "ExtraBiomes - Java", "common", "src",
                        "main", "resources", "assets", "extrabiomes", "textures", "entity", "witch_hats")
OUTPUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "ExtraBiomes - Java", "common", "src", "main",
                      "java", "net", "winepicfin", "extrabiomes", "entity", "client", "WitchHatShapes.java")


def box(cube, pivot):
    # The box keeps vanilla's size so its UVs match the texture; the deformation gives it the Bedrock size.
    part = VANILLA_PARTS[cube["uv"][1]]
    size = [s + 2 * cube.get("inflate", 0) for s in cube["size"]]
    centre = [o + s / 2 - p for o, s, p in zip(cube["origin"], cube["size"], pivot)]
    centre[1] = -centre[1]
    corner = [c - v / 2 for c, v in zip(centre, part)]
    grow = [(s - v) / 2 for s, v in zip(size, part)]
    u, v = cube["uv"]
    return (f".texOffs({u}, {v}).addBox({', '.join(map(fnum, [*corner, *part]))},\n"
            f"                        new CubeDeformation({', '.join(map(fnum, grow))}))")


def pose(bone, parent):
    (x, y, z), (px, py, pz) = bone["pivot"], parent["pivot"]
    offset = ", ".join(map(fnum, [x - px, py - y, z - pz]))
    rotation = bone.get("rotation")
    if not rotation:
        return f"PartPose.offset({offset})"
    return f"PartPose.offsetAndRotation({offset}, {', '.join(map(frad, rotation))})"


def method_name(mob):
    first, *rest = mob.split("_")
    return first + "".join(word.capitalize() for word in rest)


def shape(mob):
    bones = mob_bones(mob)
    hats = sorted(name for name in bones if name.startswith("witch_hat"))
    lines = [f"    static LayerDefinition {method_name(mob)}() {{",
             "        MeshDefinition mesh = new MeshDefinition();",
             "        PartDefinition part = mesh.getRoot();"]
    for name in hats:
        bone = bones[name]
        cubes = "".join(box(cube, bone["pivot"]) for cube in bone["cubes"])
        lines.append(f'        part = part.addOrReplaceChild("{name}", CubeListBuilder.create()\n'
                     f"                        {cubes},\n"
                     f"                {pose(bone, bones[bone['parent']])});")
    lines += ["        return LayerDefinition.create(mesh, TEXTURE_WIDTH, TEXTURE_HEIGHT);", "    }"]
    return "\n".join(lines)


def main():
    header = """package net.winepicfin.extrabiomes.entity.client;
// Generated from the Bedrock mob models by tools/build_java_witch_hats.py

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

final class WitchHatShapes {
    private static final int TEXTURE_WIDTH = 64;
    private static final int TEXTURE_HEIGHT = 128;

    private WitchHatShapes() {
    }

"""
    with open(OUTPUT, "w", encoding="utf-8", newline="\n") as f:
        f.write(header + "\n\n".join(map(shape, MOBS)) + "\n}\n")
    os.makedirs(TEXTURES, exist_ok=True)
    for mob in MOBS:
        shutil.copyfile(os.path.join(RP, "textures", "entity", "witch_hats", f"{mob}.png"),
                        os.path.join(TEXTURES, f"{mob}.png"))


if __name__ == "__main__":
    main()
