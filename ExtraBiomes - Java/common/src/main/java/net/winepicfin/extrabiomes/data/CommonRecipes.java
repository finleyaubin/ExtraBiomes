package net.winepicfin.extrabiomes.data;

import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.core.Registry;
import net.minecraft.data.recipes.*;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCookingSerializer;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.winepicfin.extrabiomes.ExtraBiomes;
import net.winepicfin.extrabiomes.block.ModBlocks;
import net.winepicfin.extrabiomes.item.ModItems;

import java.util.List;
import java.util.function.Consumer;

// Lives in ...data because forge/ owns ...datagen, and Forge's ModLauncher rejects split packages at boot.
public final class CommonRecipes {

    private CommonRecipes() {
    }

    // Vanilla's equivalents are private in 1.19.2.
    private static String getHasName(ItemLike item) {
        return "has_" + getItemName(item);
    }

    private static String getItemName(ItemLike item) {
        return Registry.ITEM.getKey(item.asItem()).getPath();
    }

    private static InventoryChangeTrigger.TriggerInstance has(ItemLike item) {
        return InventoryChangeTrigger.TriggerInstance.hasItems(item);
    }

    public static final List<ItemLike> DIAMOND_SMELTABLES = List.of(ModBlocks.NETHER_DIAMOND_ORE.get());
    public static final List<ItemLike> FROG_SMELTABLES = List.of(ModItems.FROGS_LEGS.get());
    public static final List<ItemLike> PIRANHA_SMELTABLES = List.of(ModItems.PIRANHA.get());

    public static void build(Consumer<FinishedRecipe> pWriter) {
        ShapedRecipeBuilder.shaped(ModItems.BAIT.get())
                .pattern("###")
                .pattern("###")
                .pattern("###")
                .define('#', ModItems.WORM.get())
                .unlockedBy(getHasName(ModItems.WORM.get()), has(ModItems.WORM.get()))
                .save(pWriter);
        ShapedRecipeBuilder.shaped(ModItems.FROG_HELMET.get())
                .pattern("#+#")
                .pattern("# #")
                .pattern("/ /")
                .define('#', Items.LIME_WOOL)
                .define('+', Items.TURTLE_HELMET)
                .define('/', ModItems.FROGS_LEGS.get())
                .unlockedBy(getHasName(ModItems.FROGS_LEGS.get()), has(ModItems.FROGS_LEGS.get()))
                .save(pWriter);
        ShapedRecipeBuilder.shaped(ModItems.JELLYFISHING_NET_EMPTY.get())
                .pattern("  A")
                .pattern(" # ")
                .pattern("#  ")
                .define('#', Items.STICK)
                .define('A', Items.STRING)
                .unlockedBy(getHasName(Items.STRING), has(Items.STRING))
                .save(pWriter);
        oreBlasting(pWriter, DIAMOND_SMELTABLES, Items.DIAMOND, 0.25f, 100, "diamond", Boolean.TRUE);
        oreBlasting(pWriter, List.of(ModBlocks.NETHER_COAL_ORE.get()), Items.COAL, 0.1f, 100, "coal", Boolean.TRUE);
        oreBlasting(pWriter, List.of(ModBlocks.NETHER_COPPER_ORE.get()), Items.COPPER_INGOT, 0.7f, 100, "copper_ingot", Boolean.TRUE);
        oreBlasting(pWriter, List.of(ModBlocks.NETHER_EMERALD_ORE.get()), Items.EMERALD, 1.0f, 100, "emerald", Boolean.TRUE);
        oreBlasting(pWriter, List.of(ModBlocks.NETHER_IRON_ORE.get()), Items.IRON_INGOT, 0.7f, 100, "iron_ingot", Boolean.TRUE);
        oreBlasting(pWriter, List.of(ModBlocks.NETHER_LAPIS_ORE.get()), Items.LAPIS_LAZULI, 0.2f, 100, "lapis_lazuli", Boolean.TRUE);
        oreBlasting(pWriter, List.of(ModBlocks.NETHER_REDSTONE_ORE.get()), Items.REDSTONE, 0.7f, 100, "redstone", Boolean.TRUE);
        foodCooking(pWriter, FROG_SMELTABLES, ModItems.COOKED_FROGS_LEGS.get(), 0.25f, 100, "cooked_frogs_legs", Boolean.TRUE);
        foodCooking(pWriter, PIRANHA_SMELTABLES, ModItems.COOKED_PIRANHA.get(), 0.25f, 100, "cooked_piranha", Boolean.TRUE);
        pebbleRecipes(pWriter);
        razorFeatherRecipes(pWriter);
        stickPileRecipes(pWriter);
        woodRecipes(pWriter, ModBlocks.MYSTIC_PLANKS.get(), ModBlocks.MYSTIC_LOG.get(), ModBlocks.MYSTIC_WOOD.get(), ModBlocks.STRIPPED_MYSTIC_LOG.get(), ModBlocks.STRIPPED_MYSTIC_WOOD.get(), ModBlocks.MYSTIC_STAIRS.get(), ModBlocks.MYSTIC_SLAB.get(), ModBlocks.MYSTIC_BUTTON.get(), ModBlocks.MYSTIC_PRESSURE_PLATE.get(), ModBlocks.MYSTIC_FENCE_GATE.get(), ModBlocks.MYSTIC_FENCE.get(), ModBlocks.MYSTIC_DOOR.get(), ModBlocks.MYSTIC_TRAPDOOR.get(),ModBlocks.MYSTIC_SIGN.get());
        woodRecipes(pWriter, ModBlocks.PALM_PLANKS.get(), ModBlocks.PALM_LOG.get(), ModBlocks.PALM_WOOD.get(), ModBlocks.STRIPPED_PALM_LOG.get(), ModBlocks.STRIPPED_PALM_WOOD.get(), ModBlocks.PALM_STAIRS.get(), ModBlocks.PALM_SLAB.get(), ModBlocks.PALM_BUTTON.get(), ModBlocks.PALM_PRESSURE_PLATE.get(), ModBlocks.PALM_FENCE_GATE.get(), ModBlocks.PALM_FENCE.get(), ModBlocks.PALM_DOOR.get(), ModBlocks.PALM_TRAPDOOR.get(), ModBlocks.PALM_SIGN.get());
        woodRecipes(pWriter, ModBlocks.SKY_PLANKS.get(), ModBlocks.SKY_LOG.get(), ModBlocks.SKY_WOOD.get(), ModBlocks.STRIPPED_SKY_LOG.get(), ModBlocks.STRIPPED_SKY_WOOD.get(), ModBlocks.SKY_STAIRS.get(), ModBlocks.SKY_SLAB.get(), ModBlocks.SKY_BUTTON.get(), ModBlocks.SKY_PRESSURE_PLATE.get(), ModBlocks.SKY_FENCE_GATE.get(), ModBlocks.SKY_FENCE.get(), ModBlocks.SKY_DOOR.get(), ModBlocks.SKY_TRAPDOOR.get(),ModBlocks.SKY_SIGN.get());
        woodRecipes(pWriter, ModBlocks.LARCH_PLANKS.get(), ModBlocks.LARCH_LOG.get(), ModBlocks.LARCH_WOOD.get(), ModBlocks.STRIPPED_LARCH_LOG.get(), ModBlocks.STRIPPED_LARCH_WOOD.get(), ModBlocks.LARCH_STAIRS.get(), ModBlocks.LARCH_SLAB.get(), ModBlocks.LARCH_BUTTON.get(), ModBlocks.LARCH_PRESSURE_PLATE.get(), ModBlocks.LARCH_FENCE_GATE.get(), ModBlocks.LARCH_FENCE.get(), ModBlocks.LARCH_DOOR.get(), ModBlocks.LARCH_TRAPDOOR.get(),ModBlocks.LARCH_SIGN.get());
        planks(pWriter, List.of(ModBlocks.GILDED_SKY_LOG.get(), ModBlocks.GILDED_SKY_WOOD.get(), ModBlocks.STRIPPED_GILDED_SKY_LOG.get(), ModBlocks.STRIPPED_GILDED_SKY_WOOD.get()), ModBlocks.GILDED_SKY_PLANKS.get());
        boatRecipes(pWriter, ModBlocks.MYSTIC_PLANKS.get(), ModItems.MYSTIC_BOAT.get(), ModItems.MYSTIC_CHEST_BOAT.get());
        boatRecipes(pWriter, ModBlocks.PALM_PLANKS.get(), ModItems.PALM_BOAT.get(), ModItems.PALM_CHEST_BOAT.get());
        boatRecipes(pWriter, ModBlocks.SKY_PLANKS.get(), ModItems.SKY_BOAT.get(), ModItems.SKY_CHEST_BOAT.get());
        boatRecipes(pWriter, ModBlocks.GILDED_SKY_PLANKS.get(), ModItems.GILDED_SKY_BOAT.get(), ModItems.GILDED_SKY_CHEST_BOAT.get());
        boatRecipes(pWriter, ModBlocks.LARCH_PLANKS.get(), ModItems.LARCH_BOAT.get(), ModItems.LARCH_CHEST_BOAT.get());
        brick(pWriter, ModBlocks.DENSE_CLOUD.get(), ModBlocks.DENSE_CLOUD_BRICK.get());
        stair(pWriter, ModBlocks.DENSE_CLOUD.get(), ModBlocks.DENSE_CLOUD_STAIRS.get());
        slab(pWriter, ModBlocks.DENSE_CLOUD.get(), ModBlocks.DENSE_CLOUD_SLAB.get());
        stair(pWriter, ModBlocks.DENSE_CLOUD_BRICK.get(), ModBlocks.DENSE_CLOUD_BRICK_STAIRS.get());
        slab(pWriter, ModBlocks.DENSE_CLOUD_BRICK.get(), ModBlocks.DENSE_CLOUD_BRICK_SLAB.get());
        grassStoneRecipe(pWriter);
        blackSandRecipes(pWriter);
        gildRecipes(pWriter,
                List.of(
                        ModBlocks.SKY_PLANKS.get(),
                        ModBlocks.SKY_LOG.get(),
                        ModBlocks.SKY_WOOD.get(),
                        ModBlocks.SKY_STAIRS.get(),
                        ModBlocks.SKY_SLAB.get(),
                        ModBlocks.SKY_BUTTON.get(),
                        ModBlocks.SKY_PRESSURE_PLATE.get(),
                        ModBlocks.SKY_FENCE_GATE.get(),
                        ModBlocks.SKY_FENCE.get(),
                        ModBlocks.SKY_DOOR.get(),
                        ModBlocks.SKY_TRAPDOOR.get(),
                        ModBlocks.SKY_SIGN.get()
                ), List.of(
                        ModBlocks.GILDED_SKY_PLANKS.get(),
                        ModBlocks.GILDED_SKY_LOG.get(),
                        ModBlocks.GILDED_SKY_WOOD.get(),
                        ModBlocks.GILDED_SKY_STAIRS.get(),
                        ModBlocks.GILDED_SKY_SLAB.get(),
                        ModBlocks.GILDED_SKY_BUTTON.get(),
                        ModBlocks.GILDED_SKY_PRESSURE_PLATE.get(),
                        ModBlocks.GILDED_SKY_FENCE_GATE.get(),
                        ModBlocks.GILDED_SKY_FENCE.get(),
                        ModBlocks.GILDED_SKY_DOOR.get(),
                        ModBlocks.GILDED_SKY_TRAPDOOR.get(),
                        ModBlocks.GILDED_SKY_SIGN.get()
                ));
    }

    protected static void oreBlasting(Consumer<FinishedRecipe> recipeOutput, List<ItemLike> ingredients, ItemLike result, float experience, int cookingTime, String group, Boolean createSmelting) {
        modOreCooking(recipeOutput, RecipeSerializer.BLASTING_RECIPE, ingredients, result, experience, cookingTime, group, "_from_blasting");
        if (createSmelting) {
            modOreCooking(recipeOutput, RecipeSerializer.SMELTING_RECIPE, ingredients, result, experience, cookingTime * 2, group, "_from_smelting");
        }
    }

    protected static void foodCooking(Consumer<FinishedRecipe> recipeOutput, List<ItemLike> ingredients, ItemLike result, float experience, int cookingTime, String group, Boolean campfireAndSmoker) {
        modOreCooking(recipeOutput, RecipeSerializer.SMELTING_RECIPE, ingredients, result, experience, cookingTime, group, "_from_cooking");
        if (campfireAndSmoker) {
            campfireCooking(recipeOutput, "campfire_cooking", 600, ingredients, result, experience);
            smokingCooking(recipeOutput, "smoking", 100, ingredients, result, experience);
        }
    }

    protected static void modOreCooking(Consumer<FinishedRecipe> recipeOutput, SimpleCookingSerializer<?> recipeSerializer, List<ItemLike> ingredients, ItemLike result, float experience, int cookingTime, String group, String recipeSuffix) {
        for (ItemLike itemlike : ingredients) {
            SimpleCookingRecipeBuilder.cooking(Ingredient.of(itemlike), result, experience, cookingTime, recipeSerializer).group(group).unlockedBy(getHasName(itemlike), has(itemlike))
                    .save(recipeOutput, ExtraBiomes.MOD_ID + ":" + getItemName(result) + recipeSuffix + "_" + getItemName(itemlike));
        }
    }

    // The save id must carry the "extrabiomes:" namespace explicitly - an unqualified id is parsed as "minecraft:<id>" by RecipeBuilder.save(Consumer, String), silently writing recipes under data/minecraft/recipes/ instead.
    private static void campfireCooking(Consumer<FinishedRecipe> recipeOutput, String cookingType, int cookingTime, List<ItemLike> ingredient, ItemLike output, float experience) {
        for (ItemLike itemlike : ingredient) {
            SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(itemlike), output, experience, cookingTime).unlockedBy(getHasName(itemlike), has(itemlike)).save(recipeOutput, ExtraBiomes.MOD_ID + ":" + getItemName(output) + "_from_" + cookingType);
        }
    }

    private static void smokingCooking(Consumer<FinishedRecipe> recipeOutput, String cookingType, int cookingTime, List<ItemLike> ingredient, ItemLike output, float experience) {
        for (ItemLike itemlike : ingredient) {
            SimpleCookingRecipeBuilder.smoking(Ingredient.of(itemlike), output, experience, cookingTime).unlockedBy(getHasName(itemlike), has(itemlike)).save(recipeOutput, ExtraBiomes.MOD_ID + ":" + getItemName(output) + "_from_" + cookingType);
        }
    }

    private static void gildRecipes(Consumer<FinishedRecipe> recipeOutput, List<Block> nonGilded, List<Block> gilded) {
        int recipeNum = 0;
        for (Block currentNonGilded : nonGilded) {
            gild(recipeOutput, currentNonGilded, gilded.get(recipeNum++));
        }
    }

    private static void woodRecipes(Consumer<FinishedRecipe> recipeOutput, Block plank, Block log, Block wood, Block strippedLog, Block strippedWood, Block stairs, Block slab, Block button, Block pressurePlate, Block fenceGate, Block fence, Block door, Block trapDoor, Block sign) {
        List<ItemLike> woods = List.of(log, strippedLog, wood, strippedWood);
        planks(recipeOutput, woods, plank);
        wood(recipeOutput, log, wood);
        wood(recipeOutput, strippedLog, strippedWood);
        stair(recipeOutput, plank, stairs);
        slab(recipeOutput, plank, slab);
        fence(recipeOutput, plank, fence);
        fenceGate(recipeOutput, plank, fenceGate);
        door(recipeOutput, plank, door);
        trapDoor(recipeOutput, plank, trapDoor);
        pressurePlate(recipeOutput, plank, pressurePlate);
        sign(recipeOutput,plank, sign);
        oneToOne(recipeOutput, plank, button);

    }

    // Matches vanilla's own oak_boat/oak_chest_boat recipes: 5 planks shaped into a boat, then a chest onto a boat shapeless.
    private static void boatRecipes(Consumer<FinishedRecipe> recipeOutput, Block plank, Item boat, Item chestBoat) {
        ShapedRecipeBuilder.shaped(boat)
                .pattern("& &")
                .pattern("&&&")
                .define('&', plank)
                .group("boat")
                .unlockedBy(getHasName(plank), has(plank))
                .save(recipeOutput);
        ShapelessRecipeBuilder.shapeless(chestBoat)
                .requires(Items.CHEST)
                .requires(boat)
                .group("chest_boat")
                .unlockedBy(getHasName(boat), has(boat))
                .save(recipeOutput);
    }

    private static void planks(Consumer<FinishedRecipe> recipeOutput, List<ItemLike> ingredients, Block output) {
        for (ItemLike itemlike : ingredients) {
            ShapelessRecipeBuilder.shapeless(output, 4)
                    .requires(itemlike)
                    .unlockedBy(getHasName(itemlike), has(itemlike))
                    .save(recipeOutput, ExtraBiomes.MOD_ID + ":" + getItemName(output) + "_from_" + getItemName(itemlike));
        }
    }

    private static void wood(Consumer<FinishedRecipe> recipeOutput, Block ingredient, Block output) {
        ShapedRecipeBuilder.shaped(output, 3)
                .pattern("&&")
                .pattern("&&")
                .define('&', ingredient)
                .unlockedBy(getHasName(ingredient), has(ingredient))
                .save(recipeOutput, ExtraBiomes.MOD_ID + ":" + getItemName(output) + "_from_" + getItemName(ingredient));
    }

    private static void stair(Consumer<FinishedRecipe> recipeOutput, Block ingredient, Block output) {
        ShapedRecipeBuilder.shaped(output, 4)
                .pattern("&  ")
                .pattern("&& ")
                .pattern("&&&")
                .define('&', ingredient)
                .unlockedBy(getHasName(ingredient), has(ingredient))
                .save(recipeOutput, ExtraBiomes.MOD_ID + ":" + getItemName(output) + "_from_" + getItemName(ingredient));
    }

    private static void slab(Consumer<FinishedRecipe> recipeOutput, Block ingredient, Block output) {
        ShapedRecipeBuilder.shaped(output, 6)
                .pattern("&&&")
                .define('&', ingredient)
                .unlockedBy(getHasName(ingredient), has(ingredient))
                .save(recipeOutput, ExtraBiomes.MOD_ID + ":" + getItemName(output) + "_from_" + getItemName(ingredient));
    }

    private static void fence(Consumer<FinishedRecipe> recipeOutput, Block ingredient, Block output) {
        ShapedRecipeBuilder.shaped(output, 3)
                .pattern("&$&")
                .pattern("&$&")
                .define('&', ingredient)
                .define('$', Items.STICK)
                .unlockedBy(getHasName(ingredient), has(ingredient))
                .save(recipeOutput, ExtraBiomes.MOD_ID + ":" + getItemName(output) + "_from_" + getItemName(ingredient));
    }

    private static void fenceGate(Consumer<FinishedRecipe> recipeOutput, Block ingredient, Block output) {
        ShapedRecipeBuilder.shaped(output, 3)
                .pattern("$&$")
                .pattern("$&$")
                .define('&', ingredient)
                .define('$', Items.STICK)
                .unlockedBy(getHasName(ingredient), has(ingredient))
                .save(recipeOutput, ExtraBiomes.MOD_ID + ":" + getItemName(output) + "_from_" + getItemName(ingredient));
    }

    private static void door(Consumer<FinishedRecipe> recipeOutput, Block ingredient, Block output) {
        ShapedRecipeBuilder.shaped(output, 3)
                .pattern("&&")
                .pattern("&&")
                .pattern("&&")
                .define('&', ingredient)
                .unlockedBy(getHasName(ingredient), has(ingredient))
                .save(recipeOutput, ExtraBiomes.MOD_ID + ":" + getItemName(output) + "_from_" + getItemName(ingredient));
    }

    private static void trapDoor(Consumer<FinishedRecipe> recipeOutput, Block ingredient, Block output) {
        ShapedRecipeBuilder.shaped(output, 2)
                .pattern("&&&")
                .pattern("&&&")
                .define('&', ingredient)
                .unlockedBy(getHasName(ingredient), has(ingredient))
                .save(recipeOutput, ExtraBiomes.MOD_ID + ":" + getItemName(output) + "_from_" + getItemName(ingredient));
    }

    private static void pressurePlate(Consumer<FinishedRecipe> recipeOutput, Block ingredient, Block output) {
        ShapedRecipeBuilder.shaped(output, 2)
                .pattern("&&")
                .define('&', ingredient)
                .unlockedBy(getHasName(ingredient), has(ingredient))
                .save(recipeOutput, ExtraBiomes.MOD_ID + ":" + getItemName(output) + "_from_" + getItemName(ingredient));
    }
    private static void sign(Consumer<FinishedRecipe> recipeOutput, Block ingredient, Block output) {
        ShapedRecipeBuilder.shaped(output, 3)
                .pattern("&&&")
                .pattern("&&&")
                .pattern(" $ ")
                .define('&', ingredient)
                .define('$', Items.STICK)
                .unlockedBy(getHasName(ingredient), has(ingredient))
                .save(recipeOutput, ExtraBiomes.MOD_ID + ":" + getItemName(output) + "_from_" + getItemName(ingredient));
    }

    private static void oneToOne(Consumer<FinishedRecipe> recipeOutput, Block ingredient, Block output) {
        ShapelessRecipeBuilder.shapeless(output, 1)
                .requires(ingredient)
                .unlockedBy(getHasName(ingredient), has(ingredient))
                .save(recipeOutput, ExtraBiomes.MOD_ID + ":" + getItemName(output) + "_from_" + getItemName(ingredient));
    }

    private static void brick(Consumer<FinishedRecipe> recipeOutput, Block ingredient, Block output) {
        ShapedRecipeBuilder.shaped(output)
                .pattern("&&")
                .pattern("&&")
                .define('&', ingredient)
                .unlockedBy(getHasName(ingredient), has(ingredient))
                .save(recipeOutput);
    }

    private static void grassStoneRecipe(Consumer<FinishedRecipe> recipeOutput) {
        // Not from Bedrock (no equivalent recipe there) - added per playtest request.
        ShapedRecipeBuilder.shaped(ModBlocks.GRASS_STONE.get())
                .pattern("#")
                .pattern("S")
                .define('#', Items.GRASS)
                .define('S', Items.STONE)
                .unlockedBy(getHasName(Items.STONE), has(Items.STONE))
                .save(recipeOutput);
    }

    private static void blackSandRecipes(Consumer<FinishedRecipe> recipeOutput) {
        // Not from Bedrock (no equivalent recipe there) - added per playtest request, using vanilla's own "8 around a dye" bulk-dyeing shape.
        ShapedRecipeBuilder.shaped(ModBlocks.BLACK_SAND.get(), 8)
                .pattern("###")
                .pattern("#$#")
                .pattern("###")
                .define('#', Items.SAND)
                .define('$', Items.BLACK_DYE)
                .unlockedBy(getHasName(Items.SAND), has(Items.SAND))
                .save(recipeOutput, ExtraBiomes.MOD_ID + ":black_sand_from_dye");

        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ModBlocks.BLACK_SAND.get()), Items.GLASS, 0.1F, 200)
                .unlockedBy(getHasName(ModBlocks.BLACK_SAND.get()), has(ModBlocks.BLACK_SAND.get()))
                .save(recipeOutput, ExtraBiomes.MOD_ID + ":glass_from_black_sand");
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ModBlocks.BLACK_SANDSTONE.get()), ModBlocks.SMOOTH_BLACK_SANDSTONE.get(), 0.1F, 200)
                .unlockedBy(getHasName(ModBlocks.BLACK_SANDSTONE.get()), has(ModBlocks.BLACK_SANDSTONE.get()))
                .save(recipeOutput);

        ShapedRecipeBuilder.shaped(ModBlocks.BLACK_SANDSTONE.get())
                .pattern("##")
                .pattern("##")
                .define('#', ModBlocks.BLACK_SAND.get())
                .unlockedBy(getHasName(ModBlocks.BLACK_SAND.get()), has(ModBlocks.BLACK_SAND.get()))
                .save(recipeOutput);
        ShapedRecipeBuilder.shaped(ModBlocks.CUT_BLACK_SANDSTONE.get(), 4)
                .pattern("##")
                .pattern("##")
                .define('#', ModBlocks.BLACK_SANDSTONE.get())
                .unlockedBy(getHasName(ModBlocks.BLACK_SANDSTONE.get()), has(ModBlocks.BLACK_SANDSTONE.get()))
                .save(recipeOutput);
        ShapedRecipeBuilder.shaped(ModBlocks.CHISELED_BLACK_SANDSTONE.get())
                .pattern("#")
                .pattern("#")
                .define('#', ModBlocks.BLACK_SANDSTONE_SLAB.get())
                .unlockedBy(getHasName(ModBlocks.BLACK_SANDSTONE_SLAB.get()), has(ModBlocks.BLACK_SANDSTONE_SLAB.get()))
                .save(recipeOutput);
        ShapedRecipeBuilder.shaped(Items.TNT)
                .pattern("#~#")
                .pattern("~#~")
                .pattern("#~#")
                .define('#', ModBlocks.BLACK_SAND.get())
                .define('~', Items.GUNPOWDER)
                .unlockedBy(getHasName(ModBlocks.BLACK_SAND.get()), has(ModBlocks.BLACK_SAND.get()))
                .save(recipeOutput, ExtraBiomes.MOD_ID + ":tnt_from_black_sand");

        slab(recipeOutput, ModBlocks.BLACK_SANDSTONE.get(), ModBlocks.BLACK_SANDSTONE_SLAB.get());
        slab(recipeOutput, ModBlocks.CUT_BLACK_SANDSTONE.get(), ModBlocks.CUT_BLACK_SANDSTONE_SLAB.get());
        slab(recipeOutput, ModBlocks.SMOOTH_BLACK_SANDSTONE.get(), ModBlocks.SMOOTH_BLACK_SANDSTONE_SLAB.get());
        stair(recipeOutput, ModBlocks.BLACK_SANDSTONE.get(), ModBlocks.BLACK_SANDSTONE_STAIRS.get());
        stair(recipeOutput, ModBlocks.SMOOTH_BLACK_SANDSTONE.get(), ModBlocks.SMOOTH_BLACK_SANDSTONE_STAIRS.get());
        wall(recipeOutput, ModBlocks.BLACK_SANDSTONE.get(), ModBlocks.BLACK_SANDSTONE_WALL.get());

        stonecutting(recipeOutput, ModBlocks.BLACK_SANDSTONE.get(), ModBlocks.CHISELED_BLACK_SANDSTONE.get(), 1);
        stonecutting(recipeOutput, ModBlocks.BLACK_SANDSTONE.get(), ModBlocks.CUT_BLACK_SANDSTONE.get(), 1);
        stonecutting(recipeOutput, ModBlocks.BLACK_SANDSTONE.get(), ModBlocks.BLACK_SANDSTONE_SLAB.get(), 2);
        stonecutting(recipeOutput, ModBlocks.BLACK_SANDSTONE.get(), ModBlocks.BLACK_SANDSTONE_STAIRS.get(), 1);
        stonecutting(recipeOutput, ModBlocks.BLACK_SANDSTONE.get(), ModBlocks.BLACK_SANDSTONE_WALL.get(), 1);
        stonecutting(recipeOutput, ModBlocks.CUT_BLACK_SANDSTONE.get(), ModBlocks.CUT_BLACK_SANDSTONE_SLAB.get(), 2);
        stonecutting(recipeOutput, ModBlocks.SMOOTH_BLACK_SANDSTONE.get(), ModBlocks.SMOOTH_BLACK_SANDSTONE_SLAB.get(), 2);
        stonecutting(recipeOutput, ModBlocks.SMOOTH_BLACK_SANDSTONE.get(), ModBlocks.SMOOTH_BLACK_SANDSTONE_STAIRS.get(), 1);
    }

    private static void wall(Consumer<FinishedRecipe> recipeOutput, Block ingredient, Block output) {
        ShapedRecipeBuilder.shaped(output, 6)
                .pattern("&&&")
                .pattern("&&&")
                .define('&', ingredient)
                .unlockedBy(getHasName(ingredient), has(ingredient))
                .save(recipeOutput, ExtraBiomes.MOD_ID + ":" + getItemName(output) + "_from_" + getItemName(ingredient));
    }

    private static void stonecutting(Consumer<FinishedRecipe> recipeOutput, Block ingredient, Block output, int count) {
        SingleItemRecipeBuilder.stonecutting(Ingredient.of(ingredient), output, count)
                .unlockedBy(getHasName(ingredient), has(ingredient))
                .save(recipeOutput, ExtraBiomes.MOD_ID + ":" + getItemName(output) + "_from_" + getItemName(ingredient) + "_stonecutting");
    }

    // Ported from ExtraBiomes - Bedrock/packs/BP/recipes/pebbles/*.json.
    private static void pebbleRecipes(Consumer<FinishedRecipe> recipeOutput) {
        ShapelessRecipeBuilder.shapeless(ModItems.PEBBLE.get(), 4)
                .requires(Items.COBBLESTONE)
                .unlockedBy(getHasName(Items.COBBLESTONE), has(Items.COBBLESTONE))
                .save(recipeOutput, ExtraBiomes.MOD_ID + ":pebble_from_cobble");
        ShapedRecipeBuilder.shaped(Items.COBBLESTONE)
                .pattern("##")
                .pattern("##")
                .define('#', ModItems.PEBBLE.get())
                .unlockedBy(getHasName(ModItems.PEBBLE.get()), has(ModItems.PEBBLE.get()))
                .save(recipeOutput, ExtraBiomes.MOD_ID + ":cobble_from_pebble");
        ShapelessRecipeBuilder.shapeless(ModItems.MOSSY_PEBBLE.get(), 4)
                .requires(Items.MOSSY_COBBLESTONE)
                .unlockedBy(getHasName(Items.MOSSY_COBBLESTONE), has(Items.MOSSY_COBBLESTONE))
                .save(recipeOutput, ExtraBiomes.MOD_ID + ":mossy_pebble_from_cobble");
        ShapedRecipeBuilder.shaped(Items.MOSSY_COBBLESTONE)
                .pattern("##")
                .pattern("##")
                .define('#', ModItems.MOSSY_PEBBLE.get())
                .unlockedBy(getHasName(ModItems.MOSSY_PEBBLE.get()), has(ModItems.MOSSY_PEBBLE.get()))
                .save(recipeOutput, ExtraBiomes.MOD_ID + ":mossy_cobble_from_pebble");
    }

    // Ported from ExtraBiomes - Bedrock/packs/BP/recipes/diamond_razor_feather.json and diamond_razor_feather_to_netherite.json.
    private static void razorFeatherRecipes(Consumer<FinishedRecipe> recipeOutput) {
        ShapedRecipeBuilder.shaped(ModItems.DIAMOND_RAZOR_FEATHER.get(), 3)
                .pattern("#+")
                .pattern("##")
                .define('#', ModItems.RAZOR_FEATHER.get())
                .define('+', Items.DIAMOND)
                .unlockedBy(getHasName(ModItems.RAZOR_FEATHER.get()), has(ModItems.RAZOR_FEATHER.get()))
                .save(recipeOutput);
        ShapedRecipeBuilder.shaped(ModItems.NETHERITE_RAZOR_FEATHER.get(), 8)
                .pattern("##+")
                .pattern("###")
                .pattern("###")
                .define('#', ModItems.DIAMOND_RAZOR_FEATHER.get())
                .define('+', Items.NETHERITE_INGOT)
                .unlockedBy(getHasName(ModItems.DIAMOND_RAZOR_FEATHER.get()), has(ModItems.DIAMOND_RAZOR_FEATHER.get()))
                .save(recipeOutput, ExtraBiomes.MOD_ID + ":diamond_razor_feather_to_netherite");
    }

    // Ported from ExtraBiomes - Bedrock/packs/BP/recipes/stick_pile_from_stick.json and stick_from_stick_pile.json.
    private static void stickPileRecipes(Consumer<FinishedRecipe> recipeOutput) {
        ShapedRecipeBuilder.shaped(ModBlocks.STICK_PILE.get())
                .pattern("~~~")
                .pattern("~~~")
                .pattern("~~~")
                .define('~', Items.STICK)
                .unlockedBy(getHasName(Items.STICK), has(Items.STICK))
                .save(recipeOutput, ExtraBiomes.MOD_ID + ":stick_pile_from_stick");
        ShapelessRecipeBuilder.shapeless(Items.STICK, 9)
                .requires(ModBlocks.STICK_PILE.get())
                .unlockedBy(getHasName(ModBlocks.STICK_PILE.get()), has(ModBlocks.STICK_PILE.get()))
                .save(recipeOutput, ExtraBiomes.MOD_ID + ":stick_from_stick_pile");
    }

    private static void gild(Consumer<FinishedRecipe> recipeOutput, Block ingredient, Block output) {
        ShapedRecipeBuilder.shaped(output)
                .pattern(" * ")
                .pattern("*^*")
                .pattern(" * ")
                .define('^', ingredient)
                .define('*', Items.GOLD_NUGGET)
                .unlockedBy(getHasName(ingredient), has(ingredient))
                .unlockedBy(getHasName(Items.GOLD_NUGGET), has(Items.GOLD_NUGGET))
                .save(recipeOutput);
    }

}
