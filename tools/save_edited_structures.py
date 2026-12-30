"""Write structures edited by hand in a superflat world back to their templates.

Usage:
    python tools/save_edited_structures.py WORLD_DIR [OUT_DIR]

Every SAVE-mode structure block in the overworld names a template, marks where it stands and rests on the ground. Blocks built up to GROWTH
outside its outline are included. OUT_DIR defaults to the mod's own structure folder. Close the world first.
"""
import json
import re
import struct
import sys
import zlib
from collections import Counter
from pathlib import Path

import nbt_edit as nbt
from nbt_edit import TAG_COMPOUND, TAG_DOUBLE, TAG_INT, TAG_LIST, TAG_STRING, Tag

STRUCTURES = Path(__file__).resolve().parents[1] / "ExtraBiomes - Java/common/src/main/resources/data/extrabiomes/structure"
# Dumped from the game (26.4.1): worlds leave out the properties of a block in its default state.
DEFAULT_STATES = json.loads((Path(__file__).parent / "block_default_states.json").read_text())
GROWTH = (5, 20, 5)
AIR = "minecraft:air"
TERRAIN = {"minecraft:grass_block", "minecraft:dirt", "minecraft:bedrock"}
NOT_SAVED = {"minecraft:item", "minecraft:experience_orb", "minecraft:arrow"}
OWN_TO_THE_WORLD = {"UUID", "Pos", "Motion"}
RESIDENT_REACH = 1.5
FACING = {"north": (2, -1), "south": (2, 1), "west": (0, -1), "east": (0, 1)}


def fields(tag):
    return dict(tag.value)


def plain(tag):
    if tag.type == TAG_COMPOUND:
        return {k: plain(v) for k, v in tag.value}
    return [plain(v) for v in tag.value[1]] if tag.type == TAG_LIST else tag.value


def block_state(entry):
    entry = plain(entry)
    if isinstance(entry, dict) and "" in entry:  # how a list holds a string among compounds
        entry = entry[""]
    if isinstance(entry, str):
        return entry, ()
    return entry["id"], tuple(sorted(entry.get("properties", {}).items()))


def with_defaults(state):
    name, properties = state
    return name, tuple(sorted({**DEFAULT_STATES[name], **dict(properties)}.items()))


def region_chunks(folder):
    for path in sorted(folder.glob("r.*.mca")):
        data = path.read_bytes()
        for slot in range(1024 if data else 0):
            sector = struct.unpack_from(">I", data, 4 * slot)[0] >> 8
            if not sector:
                continue
            length, compression = struct.unpack_from(">IB", data, sector * 4096)
            if compression != 2:
                sys.exit(f"{path}: chunk compression {compression} isn't supported")
            raw = zlib.decompress(data[sector * 4096 + 5:sector * 4096 + 4 + length])
            name_length = struct.unpack_from(">H", raw, 1)[0]
            yield fields(nbt.read_tag(raw, 3 + name_length, TAG_COMPOUND)[0])


def read_world(world):
    """({pos: state}, {pos: block entity tag}, [entity tag])"""
    overworld = Path(world) / "dimensions/minecraft/overworld"
    blocks, block_entities, entities = {}, {}, []
    for chunk in region_chunks(overworld / "region"):
        cx, cz = chunk["xPos"].value * 16, chunk["zPos"].value * 16
        for tag in chunk["block_entities"].value[1]:
            f = fields(tag)
            block_entities[f["x"].value, f["y"].value, f["z"].value] = tag
        for section in map(fields, chunk["sections"].value[1]):
            if "block_states" not in section:
                continue
            states = fields(section["block_states"])
            palette = [block_state(p) for p in states["palette"].value[1]]
            if palette == [(AIR, ())]:
                continue
            bits = max(4, (len(palette) - 1).bit_length())
            per_long = 64 // bits
            for i in range(4096):
                index = 0
                if "data" in states:
                    index = (states["data"].value[i // per_long] & (2 ** 64 - 1)) >> (i % per_long * bits) & ((1 << bits) - 1)
                blocks[cx + (i & 15), section["Y"].value * 16 + (i >> 8), cz + (i >> 4 & 15)] = palette[index]
    for chunk in region_chunks(overworld / "entities"):
        entities += chunk["Entities"].value[1]
    return blocks, block_entities, entities


def list_of(kind, values):
    return Tag(TAG_LIST, (kind, [Tag(kind, v) for v in values]))


def shifted(position, offset):
    return tuple(a + b for a, b in zip(position, offset))


def is_blank(value):
    return isinstance(value, (dict, list)) and not any(value)


def saved_block_entity(world_tag, original):
    """The template's own data where nothing was edited: opening a chest in the world would otherwise replace its loot table with loot."""
    data = [(k, v) for k, v in world_tag.value if k not in ("x", "y", "z", "keepPacked") and not is_blank(plain(v))]
    if original:
        now, before = plain(Tag(TAG_COMPOUND, data)), plain(original)
        if now["id"] == before["id"] and ("LootTable" in before or all(now.get(k) == v for k, v in before.items())):
            return original
    return Tag(TAG_COMPOUND, data) if len(data) > 1 else None


class Template:
    def __init__(self, path):
        self.root = nbt.load(path)[1]
        self.fields = fields(self.root)
        states = [block_state(p) for p in self.fields["palette"].value[1]]
        self.size = tuple(plain(self.fields["size"]))
        self.blocks, self.block_entities = {}, {}
        for block in map(fields, self.fields["blocks"].value[1]):
            position = tuple(plain(block["pos"]))
            self.blocks[position] = states[block["state"].value]
            if "nbt" in block:
                self.block_entities[position] = block["nbt"]
        self.entities = [fields(e) for e in self.fields["entities"].value[1]]


def edited_blocks(original, origin, ground, world):
    blocks = {}
    reach = [range(-g if axis != 1 else 0, s + g) for axis, (s, g) in enumerate(zip(original.size, GROWTH))]
    for x in reach[0]:
        for y in reach[1]:
            for z in reach[2]:
                before = original.blocks.get((x, y, z))
                now = with_defaults(world.get(shifted((x, y, z), origin), (AIR, ())))
                if before and now == with_defaults(before):
                    now = before
                natural_ground = now != before and now[0] in TERRAIN and origin[1] + y < ground
                empty_surroundings = before is None and now[0] == AIR
                if not natural_ground and not empty_surroundings and now[0] != "minecraft:structure_block":
                    blocks[x, y, z] = now
    return blocks


def edited_entities(original, origin, world_entities, low, high):
    """Residents still at their post keep the template's data; the rest were moved, added or removed by hand."""
    unmatched, kept = list(original.entities), []
    for tag in world_entities:
        data = plain(tag)
        position = tuple(p - o for p, o in zip(data["Pos"], origin))
        dying = data.get("Health") == 0
        if dying or data["id"] in NOT_SAVED or not all(lo <= p < hi + 1 for lo, p, hi in zip(low, position, high)):
            continue
        same_kind = [e for e in original.entities if plain(e["nbt"])["id"] == data["id"]]
        at_post = [e for e in unmatched if e in same_kind and max(abs(a - b) for a, b in zip(plain(e["pos"]), position)) < RESIDENT_REACH]
        if at_post:
            unmatched.remove(at_post[0])
            kept.append((tuple(plain(at_post[0]["pos"])), at_post[0]["nbt"]))
        else:
            newcomer = Tag(TAG_COMPOUND, [(k, v) for k, v in tag.value if k not in OWN_TO_THE_WORLD])
            ordinary = min([e["nbt"] for e in same_kind] or [newcomer], key=lambda e: len(e.value))
            kept.append((position, ordinary))
            print(f"  new {data['id']} at {tuple(round(p, 1) for p in position)}")
    for entity in unmatched:
        print(f"  removed {plain(entity['nbt'])['id']} from {plain(entity['pos'])}")
    return kept


def jigsaws(block_entities):
    return Counter(json.dumps(data, sort_keys=True) for tag in block_entities if (data := plain(tag))["id"] == "minecraft:jigsaw")


def parsed_state(text):
    block, properties = re.fullmatch(r"([^\[]+)(?:\[(.*)\])?", text).groups()
    return block, tuple(sorted(tuple(p.split("=")) for p in properties.split(","))) if properties else ()


def move_joints_to_outer_face(name, size, blocks, data, low, high):
    """The game never places a piece that reaches past the jigsaw joining it to its path."""
    for position, tag in list(data.items()):
        jigsaw = plain(tag)
        if jigsaw["id"] != "minecraft:jigsaw":
            continue
        axis, step = FACING[dict(blocks[position][1])["orientation"].split("_")[0]]
        old_face, new_face = (size[axis] - 1, high[axis]) if step > 0 else (0, low[axis])
        if position[axis] != old_face or old_face == new_face:
            continue
        joint = blocks[position]
        for along in range(old_face, new_face + step, step):
            cell = position[:axis] + (along,) + position[axis + 1:]
            if along != old_face and blocks.get(cell, (AIR,))[0] != AIR:
                sys.exit(f"{name}: {blocks[cell][0]} at {cell} is in the way of the path")
            blocks[cell] = parsed_state(jigsaw["final_state"])
        blocks[cell] = joint
        data[cell] = data.pop(position)
        print(f"  joint moved from {position} to {cell}")


def save_template(name, original, origin, ground, world, out):
    blocks, block_entities, entities = world
    edited = edited_blocks(original, origin, ground, blocks)
    solid = [p for p, state in edited.items() if state[0] != AIR]
    low = tuple(min(0, min(p[axis] for p in solid)) for axis in range(3))
    high = tuple(max(original.size[axis] - 1, max(p[axis] for p in solid)) for axis in range(3))
    edited = {p: s for p, s in edited.items() if s[0] != AIR or p in original.blocks}

    data = {p: saved for p in edited if (tag := block_entities.get(shifted(p, origin)))
            and (saved := saved_block_entity(tag, original.block_entities.get(p)))}
    if jigsaws(data.values()) != jigsaws(original.block_entities.values()):
        sys.exit(f"{name}: its jigsaw blocks were changed or removed, so it would no longer join the village")
    for p, state in edited.items():
        if state[0] in ("minecraft:chest", "minecraft:barrel") and (p not in data or "LootTable" not in plain(data[p])):
            print(f"  {state[0]} without a loot table at {p}")

    move_joints_to_outer_face(name, original.size, edited, data, low, high)

    palette = {}
    to_origin = tuple(-v for v in low)
    order = sorted(edited, key=lambda p: (p in data, p[1], p[0], p[2]))
    block_tags = []
    for p in order:
        entry = [("pos", list_of(TAG_INT, shifted(p, to_origin))), ("state", Tag(TAG_INT, palette.setdefault(edited[p], len(palette))))]
        block_tags.append(Tag(TAG_COMPOUND, entry + ([("nbt", data[p])] if p in data else [])))
    entity_tags = [Tag(TAG_COMPOUND, [("pos", list_of(TAG_DOUBLE, shifted(p, to_origin))),
                                      ("blockPos", list_of(TAG_INT, [int(v // 1) for v in shifted(p, to_origin)])), ("nbt", tag)])
                   for p, tag in edited_entities(original, origin, entities, low, high)]
    replaced = {
        "size": list_of(TAG_INT, [hi - lo + 1 for lo, hi in zip(low, high)]),
        "palette": Tag(TAG_LIST, (TAG_COMPOUND, [Tag(TAG_COMPOUND, [("id", Tag(TAG_STRING, block))] + (
            [("properties", Tag(TAG_COMPOUND, [(k, Tag(TAG_STRING, v)) for k, v in properties]))] if properties else []))
            for block, properties in palette])),
        "blocks": Tag(TAG_LIST, (TAG_COMPOUND, block_tags)),
        "entities": Tag(TAG_LIST, (TAG_COMPOUND, entity_tags)),
    }
    path = out / f"{name}.nbt"
    path.parent.mkdir(parents=True, exist_ok=True)
    nbt.save(path, "", Tag(TAG_COMPOUND, [(k, replaced.get(k, v)) for k, v in original.root.value]))
    changed = sum(edited.get(p) != original.blocks.get(p) for p in edited.keys() | original.blocks.keys())
    print(f"{name}: {changed} blocks changed" + (f", size {original.size} -> {tuple(plain(replaced['size']))}" if any(low) or high != tuple(s - 1 for s in original.size) else ""))


def main(world, out=STRUCTURES):
    contents = read_world(world)
    originals = {}
    for position, tag in contents[1].items():
        data = plain(tag)
        if data["id"] == "minecraft:structure_block" and data["mode"] == "SAVE":
            name = re.fullmatch(r"extrabiomes:(.+)", data["name"])[1]
            if name in originals:
                sys.exit(f"two structure blocks save to {name}")
            original = Template(STRUCTURES / f"{name}.nbt")
            if original.size != (data["sizeX"], data["sizeY"], data["sizeZ"]):
                sys.exit(f"{name} has changed size since this world was made, so its edits are already saved or no longer line up")
            originals[name] = original, shifted(position, (data["posX"], data["posY"], data["posZ"])), position[1]
    if not originals:
        sys.exit(f"no structure blocks in save mode found in {world}")
    for name, (original, origin, ground) in sorted(originals.items(), key=lambda item: item[0]):
        save_template(name, original, origin, ground, contents, Path(out))
    print(f"{len(originals)} structures saved to {out}")


if __name__ == "__main__":
    main(*sys.argv[1:])
