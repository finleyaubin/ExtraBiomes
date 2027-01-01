"""Convert Java Edition structure .nbt back to Bedrock .mcstructure.

Usage:
    python tools/java2mc.py <input.nbt> <output.mcstructure>

The inverse of mc2java.py, for backporting structures authored on the Java side.
Deliberately narrow: it maps only the block families the ported structures actually
use and raises on anything it doesn't know, so an unmapped block is a loud failure
rather than a silent hole in the structure.
"""
import json
import sys

import nbt_edit
from block_map import DYE_COLORS
from mcstructure import TAG_FLOAT, TAG_SHORT, TAG_STRING, Tag, T_byte, T_comp, T_int, T_list, T_str, save, TAG_COMPOUND, TAG_INT

BLOCK_VERSION = 18168865

AXIS_BLOCK_FACE = {"y": "up", "x": "east", "z": "north"}
STAIR_FACING_WEIRDO = {"east": 0, "west": 1, "south": 2, "north": 3}
FACING_DIRECTION = {"down": 0, "up": 1, "north": 2, "south": 3, "west": 4, "east": 5}
HORIZONTAL_DIRECTION = {"south": 0, "west": 1, "north": 2, "east": 3}
STAIR_NAMES = {"minecraft:cobblestone_stairs": "minecraft:stone_stairs"}
CONTAINER_BLOCK_ENTITIES = {"minecraft:chest": "Chest", "minecraft:dispenser": "Dispenser", "minecraft:barrel": "Barrel",
                            "minecraft:blast_furnace": "BlastFurnace", "minecraft:brewing_stand": "BrewingStand"}
WALL_CONNECTION = {"none": "none", "low": "short", "tall": "tall"}
# Inverse of block_map._ROT_TOP - the jigsaw `rotation` a vertical front encodes.
ROT_TOP = {"north": 0, "east": 1, "south": 2, "west": 3}
BANNER_PATTERNS = {"minecraft:skull": "sku"}
CLOCKWISE = {"north": "east", "east": "south", "south": "west", "west": "north"}
# The pack's hand-built door, trapdoor and stair geometry is mirrored east/west against Java (see block_map._EW_SWAP).
MIRRORED = {"north": "north", "south": "south", "east": "west", "west": "east"}

PILLARS = {"extrabiomes:gilded_sky_log", "extrabiomes:stripped_gilded_sky_log", "extrabiomes:stripped_gilded_sky_wood",
           "extrabiomes:sky_log", "extrabiomes:sky_wood", "extrabiomes:stripped_sky_log"}

CUSTOM_STAIRS = {"extrabiomes:dense_cloud_brick_stairs", "extrabiomes:dense_cloud_stairs",
                 "extrabiomes:gilded_sky_stairs", "extrabiomes:sky_stairs",
                 "extrabiomes:palm_stairs"}
# Inverse of block_map.STAIR_CORNER; a Java *_left shape is the *_right shape one quarter turn counter-clockwise.
# In game the east/west outer_right corners (directions 5 and 6) render swapped relative to block_map.STAIR_CORNER.
STAIR_CORNER_DIRECTION = {("south", "outer_right"): 4, ("east", "outer_right"): 6, ("west", "outer_right"): 5,
                          ("north", "outer_right"): 7, ("south", "inner_right"): 8, ("east", "inner_right"): 9,
                          ("north", "inner_right"): 10, ("west", "inner_right"): 11}
COUNTER_CLOCKWISE = {"north": "west", "west": "south", "south": "east", "east": "north"}
FLOWER_POT_PLANTS = {
    "minecraft:potted_cornflower": ("minecraft:red_flower", {"flower_type": "cornflower"}),
    "minecraft:potted_blue_orchid": ("minecraft:red_flower", {"flower_type": "orchid"}),
    "minecraft:potted_torchflower": ("minecraft:torchflower", {}),
    "minecraft:potted_bamboo": ("minecraft:bamboo", {}),
    "minecraft:potted_cactus": ("minecraft:cactus", {}),
    "minecraft:potted_fern": ("minecraft:fern", {}),
    "minecraft:potted_red_tulip": ("minecraft:red_tulip", {}),
}

# Blocks whose id and (empty) state set are identical on both editions.
PLAIN = {"extrabiomes:dense_cloud", "extrabiomes:dense_cloud_brick", "minecraft:air",
         "extrabiomes:gilded_sky_planks", "minecraft:blue_ice",
         "minecraft:polished_tuff", "minecraft:chiseled_tuff", "minecraft:redstone_block",
         "minecraft:gold_block", "minecraft:white_concrete",
         "minecraft:amethyst_block", "minecraft:calcite", "minecraft:tuff", "minecraft:tuff_bricks",
         "minecraft:andesite", "minecraft:azalea", "minecraft:flowering_azalea", "minecraft:bamboo_mosaic",
         "minecraft:bamboo_planks", "minecraft:birch_planks", "minecraft:dark_oak_planks", "minecraft:jungle_planks",
         "minecraft:mangrove_planks", "minecraft:oak_planks", "minecraft:spruce_planks", "minecraft:warped_planks",
         "minecraft:black_wool", "minecraft:blue_wool", "minecraft:light_gray_wool", "minecraft:red_wool",
         "minecraft:white_wool", "minecraft:white_carpet", "minecraft:bookshelf", "minecraft:cartography_table",
         "minecraft:coarse_dirt", "minecraft:crafting_table", "minecraft:dirt", "minecraft:grass_block",
         "minecraft:granite", "minecraft:gravel", "minecraft:gray_terracotta", "minecraft:moss_block",
         "minecraft:moss_carpet", "minecraft:mud", "minecraft:mud_bricks", "minecraft:packed_mud",
         "minecraft:polished_blackstone", "minecraft:raw_gold_block", "minecraft:sand", "minecraft:smooth_sandstone",
         "minecraft:stone", "minecraft:stone_bricks", "minecraft:fern", "extrabiomes:palm_planks"}


def _bool(v):
    return 1 if v == "true" else 0


def map_block(name, props):
    """Return (bedrock_name, states dict of Tag) or raise for an unmapped block."""
    if name in PLAIN:
        return name, {}

    if name.startswith("extrabiomes:"):
        palm = _map_palm(name, props)
        if palm:
            return palm

    if name in PILLARS:
        face = AXIS_BLOCK_FACE[props.get("axis", "y")]
        return name, {"minecraft:block_face": T_str(face)}

    if name.endswith("_leaves") and name.startswith("extrabiomes:"):
        # Bedrock's leaf states are this pack's own; `placed` keeps the leaves from
        # decaying the way every other hand-placed sky-city leaf block does.
        return name, {"extrabiomes:decay": T_byte(0),
                      "extrabiomes:persist": T_byte(_bool(props.get("persistent", "false"))),
                      "extrabiomes:placed": T_byte(1)}

    if name in ("minecraft:cobblestone", "minecraft:mossy_cobblestone"):
        return name, {}

    if name == "minecraft:chiseled_stone_bricks":
        return "minecraft:stonebrick", {"stone_brick_type": T_str("chiseled")}

    # The vanilla jungle temple's parts (floating_jungle/islet_temple). Redstone, tripwire, hook, lever and
    # repeater directions are a best-effort mapping that has not been loaded in Bedrock yet.
    if name == "minecraft:chest":
        return name, {"minecraft:cardinal_direction": T_str(props.get("facing", "north"))}

    if name == "minecraft:dispenser":
        return name, {"facing_direction": T_int(FACING_DIRECTION[props["facing"]]),
                      "triggered_bit": T_byte(_bool(props.get("triggered", "false")))}

    if name == "minecraft:sticky_piston":
        return name, {"facing_direction": T_int(FACING_DIRECTION[props["facing"]])}

    if name == "minecraft:tripwire":
        return "minecraft:trip_wire", {"attached_bit": T_byte(_bool(props.get("attached", "false"))),
                                       "disarmed_bit": T_byte(_bool(props.get("disarmed", "false"))),
                                       "powered_bit": T_byte(_bool(props.get("powered", "false"))),
                                       "suspended_bit": T_byte(0)}

    if name == "minecraft:tripwire_hook":
        return name, {"attached_bit": T_byte(_bool(props.get("attached", "false"))),
                      "powered_bit": T_byte(_bool(props.get("powered", "false"))),
                      "direction": T_int(HORIZONTAL_DIRECTION[props["facing"]])}

    if name == "minecraft:redstone_wire":
        return name, {"redstone_signal": T_int(int(props.get("power", "0")))}

    if name == "minecraft:lever":
        axis = "north_south" if props["facing"] in ("north", "south") else "east_west"
        mount = {"floor": "up_" + axis, "ceiling": "down_" + axis}
        return name, {"lever_direction": T_str(mount.get(props["face"], props["facing"])),
                      "open_bit": T_byte(_bool(props.get("powered", "false")))}

    if name == "minecraft:repeater":
        return "minecraft:unpowered_repeater", {"direction": T_int(HORIZONTAL_DIRECTION[props["facing"]]),
                                                "repeater_delay": T_int(int(props.get("delay", "1")) - 1)}

    if name == "minecraft:vine":
        bits = sum(bit for side, bit in (("south", 1), ("west", 2), ("north", 4), ("east", 8)) if props.get(side) == "true")
        return name, {"vine_direction_bits": T_int(bits)}

    if name in CUSTOM_STAIRS:
        facing, shape = props["facing"], props["shape"]
        if shape == "straight":
            direction = 0
        else:
            kind, side = shape.split("_")
            if side == "left":
                facing = COUNTER_CLOCKWISE[facing]
            direction = STAIR_CORNER_DIRECTION[(facing, kind + "_right")]
        top = props.get("half") == "top"
        return name, {"extrabiomes:direction": T_int(direction),
                      "extrabiomes:is_upside_down": T_byte(1 if top else 0),
                      "minecraft:cardinal_direction": T_str(props["facing"]),
                      "minecraft:vertical_half": T_str("top" if top else "bottom")}

    if name.endswith("_stairs"):
        return STAIR_NAMES.get(name, name), {"weirdo_direction": T_int(STAIR_FACING_WEIRDO[props["facing"]]),
                      "upside_down_bit": T_byte(1 if props.get("half") == "top" else 0),
                      "minecraft:corner": T_str(props.get("shape", "straight").replace("straight", "none"))}

    if name.endswith("_wall"):
        states = {"wall_post_bit": T_byte(_bool(props.get("up", "false")))}
        for side in ("north", "south", "east", "west"):
            states["wall_connection_type_" + side] = T_str(WALL_CONNECTION[props.get(side, "none")])
        return name, states

    if name.endswith("_button"):
        face = props.get("face", "wall")
        direction = {"floor": "up", "ceiling": "down"}.get(face) or props["facing"]
        return name, {"facing_direction": T_int(FACING_DIRECTION[direction]),
                      "button_pressed_bit": T_byte(_bool(props.get("powered", "false")))}

    if name == "minecraft:lantern":
        return name, {"hanging": T_byte(_bool(props.get("hanging", "false")))}

    if name == "minecraft:flowing_water":
        return name, {"liquid_depth": T_int(int(props.get("level", "0")))}

    if name == "minecraft:water":
        return name, {"liquid_depth": T_int(int(props.get("level", "0")))}

    vanilla = _map_vanilla_decoration(name, props)
    if vanilla:
        return vanilla

    if name == "minecraft:amethyst_cluster":
        return name, {"minecraft:block_face": T_str(props["facing"])}

    if name == "minecraft:magma_block":
        return "minecraft:magma", {}

    if name == "extrabiomes:sky_fence":
        return name, {"extrabiomes:" + side: T_byte(_bool(props.get(side, "false")))
                      for side in ("north", "south", "east", "west")}

    if name == "minecraft:lectern":
        return name, {"minecraft:cardinal_direction": T_str(props["facing"]),
                      "powered_bit": T_byte(_bool(props.get("powered", "false")))}

    if name in FLOWER_POT_PLANTS:
        return "minecraft:flower_pot", {"update_bit": T_byte(0)}

    if name == "minecraft:jigsaw":
        front, top = props["orientation"].rsplit("_", 1)
        rotation = 0 if front in ("north", "south", "east", "west") else ROT_TOP[top]
        return name, {"facing_direction": T_int(FACING_DIRECTION[front]), "rotation": T_int(rotation)}

    raise ValueError("unmapped block: %s %s" % (name, props))


def _connections(prefix, props):
    return {prefix + side: T_byte(_bool(props.get(side, "false"))) for side in ("north", "south", "east", "west")}


def _open(props):
    return T_byte(_bool(props.get("open", "false")))


def _map_palm(name, props):
    block = name.split(":", 1)[1]
    if block in ("palm_log", "stripped_palm_log"):
        return name, {"minecraft:block_face": T_str(AXIS_BLOCK_FACE[props.get("axis", "y")])}
    if block == "palm_fence":
        # Until on_placed is set the block draws its inventory preview.
        return name, {"extrabiomes:on_placed": T_byte(1), **_connections("extrabiomes:", props)}
    facing = MIRRORED.get(props.get("facing", "north"))
    if block == "palm_slab":
        half = props.get("type", "bottom")
        return name, {"extrabiomes:is_double": T_byte(half == "double"),
                      "minecraft:vertical_half": T_str("top" if half == "top" else "bottom")}
    if block == "palm_trapdoor":
        return name, {"extrabiomes:is_open": _open(props), "minecraft:cardinal_direction": T_str(facing),
                      "minecraft:vertical_half": T_str(props.get("half", "bottom"))}
    if block == "palm_door":
        part = "top" if props["half"] == "upper" else "bottom"
        flipped = "_flipped" if props.get("hinge") == "right" else ""
        return "extrabiomes:palm_door_%s%s" % (part, flipped), {
            "extrabiomes:is_open": _open(props), "minecraft:cardinal_direction": T_str(facing)}
    # The Bedrock pack has no palm button.
    if block == "palm_button":
        face = props.get("face", "wall")
        toward = {"floor": "up", "ceiling": "down"}.get(face) or props["facing"]
        return "minecraft:jungle_button", {"facing_direction": T_int(FACING_DIRECTION[toward]),
                                           "button_pressed_bit": T_byte(0)}
    return None


def _map_vanilla_decoration(name, props):
    block = name.split(":", 1)[1]
    facing = props.get("facing", "north")
    if block.endswith("_log") or block.endswith("_wood") or block in ("hay_block", "muddy_mangrove_roots"):
        return name, {"pillar_axis": T_str(props.get("axis", "y"))}
    if block.endswith("_slab"):
        half = props.get("type", "bottom")
        if half == "double":
            return name[:-len("_slab")] + "_double_slab", {"minecraft:vertical_half": T_str("bottom")}
        return name, {"minecraft:vertical_half": T_str(half)}
    if block.endswith("_trapdoor"):
        # Bedrock never added the wood name to its oak trapdoor and door.
        return "minecraft:trapdoor" if block == "oak_trapdoor" else name, {"direction": T_int(STAIR_FACING_WEIRDO[facing]), "open_bit": _open(props),
                      "upside_down_bit": T_byte(props.get("half") == "top")}
    if block.endswith("_door"):
        return "minecraft:wooden_door" if block == "oak_door" else name, {"minecraft:cardinal_direction": T_str(CLOCKWISE[facing]), "open_bit": _open(props),
                      "door_hinge_bit": T_byte(props.get("hinge") == "right"),
                      "upper_block_bit": T_byte(props.get("half") == "upper")}
    if block.endswith("_fence_gate"):
        return name, {"minecraft:cardinal_direction": T_str(facing), "open_bit": _open(props),
                      "in_wall_bit": T_byte(_bool(props.get("in_wall", "false")))}
    if block.endswith("_fence") or block.endswith("_glass_pane") or block in ("glass_pane", "iron_bars"):
        return (name, _connections("minecraft:connection_", props)) if not name.startswith("extrabiomes:") else None
    if block.endswith("_coral"):
        return name, {}
    if block.endswith("_coral_fan"):
        return name, {"coral_fan_direction": T_int(0)}
    if block == "jungle_leaves":
        return name, {"persistent_bit": T_byte(_bool(props.get("persistent", "false"))), "update_bit": T_byte(0)}
    if block.endswith("_bed"):
        return "minecraft:bed", {"direction": T_int(HORIZONTAL_DIRECTION[facing]),
                                 "head_piece_bit": T_byte(props["part"] == "head"),
                                 "occupied_bit": T_byte(_bool(props.get("occupied", "false")))}
    if block.endswith("_wall_banner"):
        return "minecraft:wall_banner", {"facing_direction": T_int(FACING_DIRECTION[facing])}
    if block.endswith("_wall_head"):
        return "minecraft:piglin_head", {"facing_direction": T_int(FACING_DIRECTION[facing])}
    if block == "skeleton_skull":
        return name, {"facing_direction": T_int(FACING_DIRECTION["up"])}
    if block == "candle" or block.endswith("_candle"):
        return name, {"candles": T_int(int(props.get("candles", "1")) - 1), "lit": T_byte(_bool(props.get("lit", "false")))}
    simple = {
        "barrel": lambda: {"facing_direction": T_int(FACING_DIRECTION[facing]), "open_bit": _open(props)},
        "ladder": lambda: {"facing_direction": T_int(FACING_DIRECTION[facing])},
        "lightning_rod": lambda: {"facing_direction": T_int(FACING_DIRECTION[facing]),
                                  "powered_bit": T_byte(_bool(props.get("powered", "false")))},
        "decorated_pot": lambda: {"direction": T_int(HORIZONTAL_DIRECTION[facing])},
        "composter": lambda: {"composter_fill_level": T_int(int(props.get("level", "0")))},
        "tnt": lambda: {"explode_bit": T_byte(0)},
        "pumpkin": lambda: {"minecraft:cardinal_direction": T_str("south")},
        "soul_lantern": lambda: {"hanging": T_byte(_bool(props.get("hanging", "false")))},
        "light_weighted_pressure_plate": lambda: {"redstone_signal": T_int(0)},
        "spruce_pressure_plate": lambda: {"redstone_signal": T_int(0)},
        "sea_pickle": lambda: {"cluster_count": T_int(int(props.get("pickles", "1")) - 1),
                               "dead_bit": T_byte(props.get("waterlogged") != "true")},
        "brewing_stand": lambda: {"brewing_stand_slot_%s_bit" % slot: T_byte(_bool(props.get("has_bottle_%d" % i, "false")))
                                  for i, slot in enumerate("abc")},
        "pointed_dripstone": lambda: {"dripstone_thickness": T_str(props["thickness"].replace("tip_merge", "merge")),
                                      "hanging": T_byte(props["vertical_direction"] == "down")},
    }
    if block in simple:
        return name, simple[block]()
    if block == "iron_chain":
        return name, {"pillar_axis": T_str(props.get("axis", "y"))}
    if block == "cobweb":
        return "minecraft:web", {}
    if block == "melon":
        return "minecraft:melon_block", {}
    if block == "seagrass":
        return name, {"sea_grass_type": T_str("default")}
    if block == "leaf_litter":
        return name, {"growth": T_int(int(props.get("segment_amount", "1")) - 1),
                      "minecraft:cardinal_direction": T_str(facing)}
    if block == "redstone_torch":
        lit = "redstone_torch" if props.get("lit", "true") == "true" else "unlit_redstone_torch"
        return "minecraft:" + lit, {"torch_facing_direction": T_str("top")}
    if block == "campfire":
        return name, {"minecraft:cardinal_direction": T_str(facing),
                      "extinguished": T_byte(props.get("lit") != "true")}
    if block == "blast_furnace":
        lit = "lit_blast_furnace" if props.get("lit") == "true" else "blast_furnace"
        return "minecraft:" + lit, {"minecraft:cardinal_direction": T_str(facing)}
    if block == "water_cauldron":
        return "minecraft:cauldron", {"cauldron_liquid": T_str("water"), "fill_level": T_int(2 * int(props["level"]))}
    if block in ("cave_vines", "cave_vines_plant"):
        head = block == "cave_vines"
        suffix = ("_head" if head else "_body") + "_with_berries" if props.get("berries") == "true" else ""
        return "minecraft:cave_vines" + suffix, {"growing_plant_age": T_int(int(props.get("age", "0")))}
    return None


def _jigsaw_entity(nbt, x, y, z):
    final_state = nbt.get("final_state", "minecraft:air")
    return T_comp({"block_entity_data": T_comp({
        "final_state": T_str(final_state.split(":", 1)[1] if final_state.startswith("minecraft:") else final_state),
        "id": T_str("JigsawBlock"),
        "isMovable": T_byte(1),
        "joint": T_str(nbt.get("joint", "rollable")),
        "name": T_str(nbt.get("name", "minecraft:empty")),
        "placement_priority": T_int(int(nbt.get("placement_priority", 0))),
        "selection_priority": T_int(int(nbt.get("selection_priority", 0))),
        "target": T_str(nbt.get("target", "minecraft:empty")),
        "target_pool": T_str(nbt.get("pool", "minecraft:empty")),
        "x": T_int(x), "y": T_int(y), "z": T_int(z),
    })})


def _container_entity(nbt):
    entity = {"id": T_str(CONTAINER_BLOCK_ENTITIES[nbt["id"]]), "isMovable": T_byte(1)}
    if "LootTable" in nbt:
        entity["LootTable"] = T_str("loot_tables/" + nbt["LootTable"].split(":", 1)[1] + ".json")
    return T_comp({"block_entity_data": T_comp(entity)})


def _lectern_entity(nbt):
    book = nbt["Book"]["components"]["minecraft:written_book_content"]
    pages = [json.loads(page["raw"]) for page in book["pages"]]
    written_book = {
        "Count": T_byte(1), "Damage": Tag(TAG_SHORT, 0), "Name": T_str("minecraft:written_book"), "WasPickedUp": T_byte(0),
        "tag": T_comp({
            "author": T_str(book["author"]), "generation": T_int(0), "title": T_str(book["title"]["raw"]),
            "pages": T_list([T_comp({"photoname": T_str(""), "text": T_str(text)}) for text in pages], TAG_COMPOUND),
        }),
    }
    return T_comp({"block_entity_data": T_comp({
        "book": T_comp(written_book), "hasBook": T_byte(1), "id": T_str("Lectern"), "isMovable": T_byte(1),
        "page": T_int(nbt.get("Page", 0)), "totalPages": T_int(len(pages)),
    })})


def _flower_pot_entity(java_name):
    plant, states = FLOWER_POT_PLANTS[java_name]
    return T_comp({"block_entity_data": T_comp({
        "PlantBlock": T_comp({"name": T_str(plant), "states": T_comp({k: T_str(v) for k, v in states.items()}),
                              "version": T_int(BLOCK_VERSION)}),
        "id": T_str("FlowerPot"), "isMovable": T_byte(1),
    })})


def _colored_entity(java_name, nbt):
    block = java_name.split(":", 1)[1]
    if block.endswith("_bed"):
        return T_comp({"block_entity_data": T_comp({
            "id": T_str("Bed"), "isMovable": T_byte(1), "color": T_byte(DYE_COLORS.index(block[:-len("_bed")]))})})
    ominous = "minecraft:item_name" in nbt.get("components", {})
    entity = {"id": T_str("Banner"), "isMovable": T_byte(1), "Base": T_int(_banner_color(block[:-len("_wall_banner")])),
              "Type": T_int(1 if ominous else 0)}
    # Type 1 is drawn as the ominous banner without listing its patterns.
    if not ominous:
        entity["Patterns"] = T_list([T_comp({"Color": T_int(_banner_color(p["color"])),
                                             "Pattern": T_str(BANNER_PATTERNS[p["pattern"]])})
                                     for p in nbt.get("patterns", [])], TAG_COMPOUND)
    return T_comp({"block_entity_data": T_comp(entity)})


def _banner_color(dye):
    # Bedrock counts banner colours from black.
    return 15 - DYE_COLORS.index(dye)


def _structure_entity(entity):
    identifier = entity["nbt"]["id"]
    position = [Tag(TAG_FLOAT, value) for value in entity["pos"]]
    definitions = ["+" + identifier]
    saved = {"identifier": T_str(identifier), "Pos": T_list(position, TAG_FLOAT),
             "Rotation": T_list([Tag(TAG_FLOAT, 0.0), Tag(TAG_FLOAT, 0.0)], TAG_FLOAT),
             "Persistent": T_byte(1)}
    # A mob loaded from a structure never runs its spawn event, which is what arms a pillager.
    if identifier == "minecraft:pillager":
        definitions.append("+minecraft:ranged_attack")
        saved["Mainhand"] = T_list([_held_item("minecraft:crossbow")], TAG_COMPOUND)
    saved["definitions"] = T_list([T_str(d) for d in definitions], TAG_STRING)
    return T_comp(saved)


def _held_item(name):
    return T_comp({"Name": T_str(name), "Count": T_byte(1), "Damage": Tag(TAG_SHORT, 0), "WasPickedUp": T_byte(0)})


def _py(tag):
    if tag.type == nbt_edit.TAG_COMPOUND:
        return {k: _py(t) for k, t in tag.value}
    if tag.type == nbt_edit.TAG_LIST:
        return [_py(t) for t in tag.value[1]]
    return tag.value


def load(src):
    return _py(nbt_edit.load(src)[1])


def convert(src):
    return convert_structure(load(src))


def convert_structure(d):
    sx, sy, sz = d["size"]

    palette = []
    index_of = {}

    def palette_id(java_name, props):
        bedrock_name, states = map_block(java_name, props)
        key = (bedrock_name, tuple(sorted((k, t.value) for k, t in states.items())))
        if key not in index_of:
            index_of[key] = len(palette)
            palette.append(T_comp({"name": T_str(bedrock_name),
                                   "states": T_comp(states),
                                   "version": T_int(BLOCK_VERSION)}))
        return index_of[key]

    # Minecraft 26 renamed the palette keys.
    java_palette = [(e["id"], e.get("properties", {})) if "id" in e else (e["Name"], e.get("Properties", {}))
                    for e in d["palette"]]

    layer0 = [-1] * (sx * sy * sz)
    position_data = {}
    waterlogged = []
    for blk in d["blocks"]:
        x, y, z = blk["pos"]
        flat = (x * sy + y) * sz + z
        java_name, props = java_palette[blk["state"]]
        layer0[flat] = palette_id(java_name, props)
        # Bedrock keeps a waterlogged block's water in the second layer.
        if props.get("waterlogged") == "true" or java_name == "minecraft:seagrass":
            waterlogged.append(flat)
        if java_name == "minecraft:jigsaw":
            position_data[str(flat)] = _jigsaw_entity(blk["nbt"], x, y, z)
        elif java_name == "minecraft:lectern" and "nbt" in blk:
            position_data[str(flat)] = _lectern_entity(blk["nbt"])
        elif java_name in FLOWER_POT_PLANTS:
            position_data[str(flat)] = _flower_pot_entity(java_name)
        elif java_name in CONTAINER_BLOCK_ENTITIES and "nbt" in blk:
            position_data[str(flat)] = _container_entity(blk["nbt"])
        elif java_name.endswith("_wall_banner") or java_name.endswith("_bed"):
            position_data[str(flat)] = _colored_entity(java_name, blk.get("nbt", {}))

    layer1 = [-1] * (sx * sy * sz)
    for flat in waterlogged:
        layer1[flat] = palette_id("minecraft:water", {})

    return T_comp({
        "format_version": T_int(1),
        "size": T_list([T_int(sx), T_int(sy), T_int(sz)], TAG_INT),
        "structure": T_comp({
            "block_indices": T_list([
                T_list([T_int(i) for i in layer0], TAG_INT),
                T_list([T_int(i) for i in layer1], TAG_INT),
            ], 9),
            # Bedrock has no cushion entity.
            "entities": T_list([_structure_entity(e) for e in d.get("entities", [])
                                if e["nbt"]["id"] != "minecraft:cushion"], TAG_COMPOUND),
            "palette": T_comp({"default": T_comp({
                "block_palette": T_list(palette, TAG_COMPOUND),
                "block_position_data": T_comp(position_data),
            })}),
        }),
        "structure_world_origin": T_list([T_int(0), T_int(0), T_int(0)], TAG_INT),
    })


if __name__ == "__main__":
    save(sys.argv[2], convert(sys.argv[1]))
