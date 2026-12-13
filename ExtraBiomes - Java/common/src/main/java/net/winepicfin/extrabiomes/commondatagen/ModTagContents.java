package net.winepicfin.extrabiomes.commondatagen;

import java.util.Map;
import net.minecraft.tags.TagKey;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Registry;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.winepicfin.extrabiomes.block.ModBlocks;
import net.winepicfin.extrabiomes.item.ModItems;

import java.util.List;

/**
 * Single source of truth for which of our blocks/items belong in the shared vanilla and convention
 * tags (wooden_doors, saplings, stripped_logs, ...). Every loader's tag generator reads these lists
 * instead of keeping its own copy, so a block can't end up tagged on one loader and not another.
 * Keep this file identical across the version branches; see ModTagContentsTest.
 */
public final class ModTagContents {
    private ModTagContents() {
    }

    public static final List<RegistrySupplier<Block>> WOODEN_STAIRS = List.of(
            ModBlocks.MYSTIC_STAIRS, ModBlocks.SKY_STAIRS, ModBlocks.PALM_STAIRS, ModBlocks.LARCH_STAIRS, ModBlocks.GILDED_SKY_STAIRS);

    public static final List<RegistrySupplier<Block>> WOODEN_SLABS = List.of(
            ModBlocks.MYSTIC_SLAB, ModBlocks.SKY_SLAB, ModBlocks.PALM_SLAB, ModBlocks.LARCH_SLAB, ModBlocks.GILDED_SKY_SLAB);

    public static final List<RegistrySupplier<Block>> WOODEN_BUTTONS = List.of(
            ModBlocks.MYSTIC_BUTTON, ModBlocks.SKY_BUTTON, ModBlocks.PALM_BUTTON, ModBlocks.LARCH_BUTTON, ModBlocks.GILDED_SKY_BUTTON);

    public static final List<RegistrySupplier<Block>> WOODEN_PRESSURE_PLATES = List.of(
            ModBlocks.MYSTIC_PRESSURE_PLATE, ModBlocks.SKY_PRESSURE_PLATE, ModBlocks.PALM_PRESSURE_PLATE, ModBlocks.LARCH_PRESSURE_PLATE, ModBlocks.GILDED_SKY_PRESSURE_PLATE);

    public static final List<RegistrySupplier<Block>> WOODEN_DOORS = List.of(
            ModBlocks.MYSTIC_DOOR, ModBlocks.SKY_DOOR, ModBlocks.PALM_DOOR, ModBlocks.LARCH_DOOR, ModBlocks.GILDED_SKY_DOOR);

    public static final List<RegistrySupplier<Block>> WOODEN_TRAPDOORS = List.of(
            ModBlocks.MYSTIC_TRAPDOOR, ModBlocks.SKY_TRAPDOOR, ModBlocks.PALM_TRAPDOOR, ModBlocks.LARCH_TRAPDOOR, ModBlocks.GILDED_SKY_TRAPDOOR);

    /** Non-wooden stairs/slabs/walls (the wooden ones are added through the wooden_* tags). */
    public static final List<RegistrySupplier<Block>> STONE_STAIRS = List.of(
            ModBlocks.DENSE_CLOUD_STAIRS, ModBlocks.DENSE_CLOUD_BRICK_STAIRS,
            ModBlocks.BLACK_SANDSTONE_STAIRS, ModBlocks.SMOOTH_BLACK_SANDSTONE_STAIRS);

    public static final List<RegistrySupplier<Block>> STONE_SLABS = List.of(
            ModBlocks.DENSE_CLOUD_SLAB, ModBlocks.DENSE_CLOUD_BRICK_SLAB,
            ModBlocks.BLACK_SANDSTONE_SLAB, ModBlocks.CUT_BLACK_SANDSTONE_SLAB, ModBlocks.SMOOTH_BLACK_SANDSTONE_SLAB);

    public static final List<RegistrySupplier<Block>> WALLS = List.of(ModBlocks.BLACK_SANDSTONE_WALL);

    public static final List<RegistrySupplier<Block>> STANDING_SIGNS = List.of(
            ModBlocks.MYSTIC_SIGN, ModBlocks.SKY_SIGN, ModBlocks.PALM_SIGN, ModBlocks.LARCH_SIGN, ModBlocks.GILDED_SKY_SIGN);

    public static final List<RegistrySupplier<Block>> WALL_SIGNS = List.of(
            ModBlocks.MYSTIC_WALL_SIGN, ModBlocks.SKY_WALL_SIGN, ModBlocks.PALM_WALL_SIGN, ModBlocks.LARCH_WALL_SIGN, ModBlocks.GILDED_SKY_WALL_SIGN);

    public static final List<RegistrySupplier<Block>> CEILING_HANGING_SIGNS = List.of(
            ModBlocks.MYSTIC_HANGING_SIGN, ModBlocks.SKY_HANGING_SIGN, ModBlocks.PALM_HANGING_SIGN, ModBlocks.LARCH_HANGING_SIGN, ModBlocks.GILDED_SKY_HANGING_SIGN);

    public static final List<RegistrySupplier<Block>> WALL_HANGING_SIGNS = List.of(
            ModBlocks.MYSTIC_WALL_HANGING_SIGN, ModBlocks.SKY_WALL_HANGING_SIGN, ModBlocks.PALM_WALL_HANGING_SIGN, ModBlocks.LARCH_WALL_HANGING_SIGN, ModBlocks.GILDED_SKY_WALL_HANGING_SIGN);

    public static final List<RegistrySupplier<Item>> SIGN_ITEMS = List.of(
            ModItems.MYSTIC_SIGN, ModItems.SKY_SIGN, ModItems.PALM_SIGN, ModItems.LARCH_SIGN, ModItems.GILDED_SKY_SIGN);

    public static final List<RegistrySupplier<Item>> HANGING_SIGN_ITEMS = List.of(
            ModItems.MYSTIC_HANGING_SIGN, ModItems.SKY_HANGING_SIGN, ModItems.PALM_HANGING_SIGN, ModItems.LARCH_HANGING_SIGN, ModItems.GILDED_SKY_HANGING_SIGN);

    public static final List<RegistrySupplier<Block>> LEAVES = List.of(
            ModBlocks.MYSTIC_LEAVES, ModBlocks.SKY_LEAVES, ModBlocks.LARCH_LEAVES, ModBlocks.PALM_LEAVES);

    public static final List<RegistrySupplier<Block>> SAPLINGS = List.of(
            ModBlocks.MYSTIC_SAPLING, ModBlocks.SKY_SAPLING, ModBlocks.PALM_SAPLING, ModBlocks.LARCH_SAPLING);

    public static final List<RegistrySupplier<Block>> SAND = List.of(ModBlocks.BLACK_SAND);

    /** Logs with the bark stripped, for c:stripped_logs. */
    public static final List<RegistrySupplier<Block>> STRIPPED_LOGS = List.of(
            ModBlocks.STRIPPED_MYSTIC_LOG, ModBlocks.STRIPPED_SKY_LOG, ModBlocks.STRIPPED_PALM_LOG, ModBlocks.STRIPPED_LARCH_LOG, ModBlocks.STRIPPED_GILDED_SKY_LOG);

    /** The all-bark "wood" blocks with the bark stripped, for c:stripped_woods. */
    public static final List<RegistrySupplier<Block>> STRIPPED_WOODS = List.of(
            ModBlocks.STRIPPED_MYSTIC_WOOD, ModBlocks.STRIPPED_SKY_WOOD, ModBlocks.STRIPPED_PALM_WOOD, ModBlocks.STRIPPED_LARCH_WOOD, ModBlocks.STRIPPED_GILDED_SKY_WOOD);

    /** Nether ores, for c:ores. */
    public static final List<RegistrySupplier<Block>> ORES = List.of(
            ModBlocks.NETHER_COAL_ORE, ModBlocks.NETHER_COPPER_ORE, ModBlocks.NETHER_DIAMOND_ORE, ModBlocks.NETHER_EMERALD_ORE,
            ModBlocks.NETHER_IRON_ORE, ModBlocks.NETHER_LAPIS_ORE, ModBlocks.NETHER_REDSTONE_ORE);

    /** Giant mushroom cap and stem blocks, mined with an axe. */
    public static final List<RegistrySupplier<Block>> HUGE_MUSHROOM_BLOCKS = List.of(
            ModBlocks.BLACK_MUSHROOM_BLOCK, ModBlocks.BLUE_MUSHROOM_BLOCK, ModBlocks.CYAN_MUSHROOM_BLOCK,
            ModBlocks.GREEN_MUSHROOM_BLOCK, ModBlocks.ORANGE_MUSHROOM_BLOCK, ModBlocks.PURPLE_MUSHROOM_BLOCK,
            ModBlocks.WHITE_MUSHROOM_BLOCK, ModBlocks.YELLOW_MUSHROOM_BLOCK, ModBlocks.GLOW_MUSHROOM_BLOCK);

    /** Small mushrooms, for c:mushrooms. */
    public static final List<RegistrySupplier<Block>> MUSHROOMS = List.of(
            ModBlocks.BLACK_MUSHROOM, ModBlocks.BLUE_MUSHROOM, ModBlocks.CYAN_MUSHROOM,
            ModBlocks.GREEN_MUSHROOM, ModBlocks.ORANGE_MUSHROOM, ModBlocks.PURPLE_MUSHROOM,
            ModBlocks.WHITE_MUSHROOM, ModBlocks.YELLOW_MUSHROOM, ModBlocks.GLOW_MUSHROOM);

    /** Forge and NeoForge "forge:" block tags; item tags of the same path hold the matching items. */
    public static final Map<String, List<RegistrySupplier<Block>>> FORGE_BLOCK_TAGS = Map.ofEntries(
            Map.entry("ores/coal", List.of(ModBlocks.NETHER_COAL_ORE)),
            Map.entry("ores/copper", List.of(ModBlocks.NETHER_COPPER_ORE)),
            Map.entry("ores/diamond", List.of(ModBlocks.NETHER_DIAMOND_ORE)),
            Map.entry("ores/emerald", List.of(ModBlocks.NETHER_EMERALD_ORE)),
            Map.entry("ores/iron", List.of(ModBlocks.NETHER_IRON_ORE)),
            Map.entry("ores/lapis", List.of(ModBlocks.NETHER_LAPIS_ORE)),
            Map.entry("ores/redstone", List.of(ModBlocks.NETHER_REDSTONE_ORE)),
            Map.entry("ores_in_ground/netherrack", ORES),
            Map.entry("sand", SAND),
            Map.entry("sandstone", List.of(ModBlocks.BLACK_SANDSTONE, ModBlocks.CHISELED_BLACK_SANDSTONE,
                    ModBlocks.CUT_BLACK_SANDSTONE, ModBlocks.SMOOTH_BLACK_SANDSTONE)));

    /** Fabric "c:" block tags; item tags of the same path hold the matching items. */
    public static final Map<String, List<RegistrySupplier<Block>>> FABRIC_BLOCK_TAGS = Map.ofEntries(
            Map.entry("coal_ores", List.of(ModBlocks.NETHER_COAL_ORE)),
            Map.entry("copper_ores", List.of(ModBlocks.NETHER_COPPER_ORE)),
            Map.entry("diamond_ores", List.of(ModBlocks.NETHER_DIAMOND_ORE)),
            Map.entry("emerald_ores", List.of(ModBlocks.NETHER_EMERALD_ORE)),
            Map.entry("iron_ores", List.of(ModBlocks.NETHER_IRON_ORE)),
            Map.entry("lapis_ores", List.of(ModBlocks.NETHER_LAPIS_ORE)),
            Map.entry("redstone_ores", List.of(ModBlocks.NETHER_REDSTONE_ORE)),
            Map.entry("sandstone_blocks", List.of(ModBlocks.BLACK_SANDSTONE, ModBlocks.CHISELED_BLACK_SANDSTONE,
                    ModBlocks.CUT_BLACK_SANDSTONE, ModBlocks.SMOOTH_BLACK_SANDSTONE)),
            Map.entry("sandstone_slabs", List.of(ModBlocks.BLACK_SANDSTONE_SLAB, ModBlocks.CUT_BLACK_SANDSTONE_SLAB,
                    ModBlocks.SMOOTH_BLACK_SANDSTONE_SLAB)),
            Map.entry("sandstone_stairs", List.of(ModBlocks.BLACK_SANDSTONE_STAIRS, ModBlocks.SMOOTH_BLACK_SANDSTONE_STAIRS)));

    /** The food names Farmer's Delight's recipes read on Forge; it has none for cooked frog's legs. */
    public static final Map<String, List<RegistrySupplier<Item>>> FORGE_FOOD_TAGS = Map.of(
            "raw_meat", List.of(ModItems.FROGS_LEGS),
            "raw_fishes", List.of(ModItems.PIRANHA),
            "cooked_fishes", List.of(ModItems.COOKED_PIRANHA));

    public static final Map<String, List<RegistrySupplier<Item>>> FABRIC_FOOD_TAGS = Map.of(
            "foods/raw_meats", List.of(ModItems.FROGS_LEGS),
            "foods/cooked_meats", List.of(ModItems.COOKED_FROGS_LEGS),
            "foods/raw_fishes", List.of(ModItems.PIRANHA),
            "foods/cooked_fishes", List.of(ModItems.COOKED_PIRANHA));

    /** Vanilla item tags, by path under the minecraft namespace, that the mod's own items belong in. */
    public static final Map<String, List<RegistrySupplier<Item>>> VANILLA_ITEM_TAGS = Map.of(
            "fishes", List.of(ModItems.PIRANHA, ModItems.COOKED_PIRANHA));

    public static final Map<String, List<RegistrySupplier<Block>>> FARMERS_DELIGHT_BLOCK_TAGS = Map.of(
            "compost_activators", MUSHROOMS,
            "terrain", List.of(ModBlocks.GRASS_STONE));

    public static <T> TagKey<T> farmersDelightTag(ResourceKey<? extends Registry<T>> registry, String path) {
        return TagKey.create(registry, new ResourceLocation("farmersdelight", path));
    }

    public static <T> TagKey<T> conventionalTag(ResourceKey<? extends Registry<T>> registry, String namespace, String path) {
        return TagKey.create(registry, new ResourceLocation(namespace, path));
    }
}
