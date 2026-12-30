package net.winepicfin.extrabiomes.datagen;

import net.minecraft.data.DataGenerator;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.model.generators.ItemModelBuilder;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.ForgeRegistries;
import dev.architectury.registry.registries.RegistrySupplier;
import net.winepicfin.extrabiomes.ExtraBiomes;
import net.winepicfin.extrabiomes.commondatagen.TexturePaths;
import net.winepicfin.extrabiomes.block.ModBlocks;
import net.winepicfin.extrabiomes.item.ModItems;


public class ModItemModelProvider extends ItemModelProvider {

    public ModItemModelProvider(DataGenerator generator, ExistingFileHelper existingFileHelper) {
        super(generator, ExtraBiomes.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        simpleItem(ModItems.PEBBLE);
        simpleItem(ModItems.MOSSY_PEBBLE);
        simpleItem(ModItems.COOKED_FROGS_LEGS);
        simpleItem(ModItems.FROGS_LEGS);
        simpleItem(ModItems.RAZOR_FEATHER);
        simpleItem(ModItems.DIAMOND_RAZOR_FEATHER);
        simpleItem(ModItems.NETHERITE_RAZOR_FEATHER);
        simpleItem(ModItems.PIRANHA);
        simpleItem(ModItems.COOKED_PIRANHA);
        simpleItem(ModItems.WORM);
        simpleItem(ModItems.BAIT);
        simpleItem(ModItems.JELLYFISH_JAM_BOTTLE);
        // Small Mushrooms
        saplingItem(ModBlocks.BLACK_MUSHROOM);
        saplingItem(ModBlocks.BLUE_MUSHROOM);
        saplingItem(ModBlocks.CYAN_MUSHROOM);
        saplingItem(ModBlocks.GREEN_MUSHROOM);
        saplingItem(ModBlocks.ORANGE_MUSHROOM);
        saplingItem(ModBlocks.PURPLE_MUSHROOM);
        saplingItem(ModBlocks.WHITE_MUSHROOM);
        saplingItem(ModBlocks.YELLOW_MUSHROOM);
        saplingItem(ModBlocks.GLOW_MUSHROOM);
        simpleItem(ModItems.JELLYFISHING_NET_EMPTY);
        simpleItem(ModItems.JELLYFISHING_NET_FULL);
        simpleItem(ModItems.BUCKET_OF_GOO);
        // Boat items - see ModItems.BOAT_MODEL_ENTRIES (common) for which wood type uses which texture.
        ModItems.BOAT_MODEL_ENTRIES.forEach(entry -> boatItem(entry.item(), entry.texture()));
        simpleItem(ModItems.FROG_HELMET);
        evenSimplerBlockItem(ModBlocks.DENSE_CLOUD_STAIRS);
        evenSimplerBlockItem(ModBlocks.DENSE_CLOUD_SLAB);
        evenSimplerBlockItem(ModBlocks.DENSE_CLOUD_BRICK_STAIRS);
        evenSimplerBlockItem(ModBlocks.DENSE_CLOUD_BRICK_SLAB);

        // Black Sand
        evenSimplerBlockItem(ModBlocks.BLACK_SANDSTONE_STAIRS);
        evenSimplerBlockItem(ModBlocks.SMOOTH_BLACK_SANDSTONE_STAIRS);
        evenSimplerBlockItem(ModBlocks.BLACK_SANDSTONE_SLAB);
        evenSimplerBlockItem(ModBlocks.CUT_BLACK_SANDSTONE_SLAB);
        evenSimplerBlockItem(ModBlocks.SMOOTH_BLACK_SANDSTONE_SLAB);
        withExistingParent(ForgeRegistries.BLOCKS.getKey(ModBlocks.BLACK_SANDSTONE_WALL.get()).getPath(), mcLoc("block/wall_inventory"))
                .texture("wall", new ResourceLocation(ExtraBiomes.MOD_ID, TexturePaths.block("black_sandstone")));

        // Mystic Wood
        simpleBlockItem(ModBlocks.MYSTIC_DOOR);
        fenceItem(ModBlocks.MYSTIC_FENCE, ModBlocks.MYSTIC_PLANKS);
        buttonItem(ModBlocks.MYSTIC_BUTTON, ModBlocks.MYSTIC_PLANKS);
        trapdoorItem(ModBlocks.MYSTIC_TRAPDOOR);
        evenSimplerBlockItem(ModBlocks.MYSTIC_STAIRS);
        evenSimplerBlockItem(ModBlocks.MYSTIC_SLAB);
        evenSimplerBlockItem(ModBlocks.MYSTIC_PRESSURE_PLATE);
        evenSimplerBlockItem(ModBlocks.MYSTIC_FENCE_GATE);
        saplingItem(ModBlocks.MYSTIC_SAPLING);
        simpleItem(ModItems.MYSTIC_SIGN);
        // Sky Wood
        simpleBlockItem(ModBlocks.SKY_DOOR);
        fenceItem(ModBlocks.SKY_FENCE, ModBlocks.SKY_PLANKS);
        buttonItem(ModBlocks.SKY_BUTTON, ModBlocks.SKY_PLANKS);
        trapdoorItem(ModBlocks.SKY_TRAPDOOR);
        evenSimplerBlockItem(ModBlocks.SKY_STAIRS);
        evenSimplerBlockItem(ModBlocks.SKY_SLAB);
        evenSimplerBlockItem(ModBlocks.SKY_PRESSURE_PLATE);
        evenSimplerBlockItem(ModBlocks.SKY_FENCE_GATE);
        saplingItem(ModBlocks.SKY_SAPLING);
        simpleItem(ModItems.SKY_SIGN);
        simpleBlockItem(ModBlocks.LARCH_DOOR);
        fenceItem(ModBlocks.LARCH_FENCE, ModBlocks.LARCH_PLANKS);
        buttonItem(ModBlocks.LARCH_BUTTON, ModBlocks.LARCH_PLANKS);
        trapdoorItem(ModBlocks.LARCH_TRAPDOOR);
        evenSimplerBlockItem(ModBlocks.LARCH_STAIRS);
        evenSimplerBlockItem(ModBlocks.LARCH_SLAB);
        evenSimplerBlockItem(ModBlocks.LARCH_PRESSURE_PLATE);
        evenSimplerBlockItem(ModBlocks.LARCH_FENCE_GATE);
        saplingItem(ModBlocks.LARCH_SAPLING);
        simpleItem(ModItems.LARCH_SIGN);
        // Palm Wood
        simpleBlockItem(ModBlocks.PALM_DOOR);
        fenceItem(ModBlocks.PALM_FENCE, ModBlocks.PALM_PLANKS);
        buttonItem(ModBlocks.PALM_BUTTON, ModBlocks.PALM_PLANKS);
        trapdoorItem(ModBlocks.PALM_TRAPDOOR);
        evenSimplerBlockItem(ModBlocks.PALM_STAIRS);
        evenSimplerBlockItem(ModBlocks.PALM_SLAB);
        evenSimplerBlockItem(ModBlocks.PALM_PRESSURE_PLATE);
        evenSimplerBlockItem(ModBlocks.PALM_FENCE_GATE);
        saplingItem(ModBlocks.PALM_SAPLING);
        simpleItem(ModItems.PALM_SIGN);
        // Gilded Sky Wood
        simpleBlockItem(ModBlocks.GILDED_SKY_DOOR);
        fenceItem(ModBlocks.GILDED_SKY_FENCE, ModBlocks.GILDED_SKY_PLANKS);
        buttonItem(ModBlocks.GILDED_SKY_BUTTON, ModBlocks.GILDED_SKY_PLANKS);
        trapdoorItem(ModBlocks.GILDED_SKY_TRAPDOOR);
        evenSimplerBlockItem(ModBlocks.GILDED_SKY_STAIRS);
        evenSimplerBlockItem(ModBlocks.GILDED_SKY_SLAB);
        evenSimplerBlockItem(ModBlocks.GILDED_SKY_PRESSURE_PLATE);
        evenSimplerBlockItem(ModBlocks.GILDED_SKY_FENCE_GATE);
        simpleItem(ModItems.GILDED_SKY_SIGN);
        // Spawn Eggs
        withExistingParent(ModItems.PUCKOO_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(ModItems.WORM_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(ModItems.TREEFROG_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(ModItems.HOPPLESHROOM_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(ModItems.GIANT_TORTOISE_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(ModItems.JELLYFISH_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(ModItems.PIRANHA_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));
        withExistingParent(ModItems.HARPY_SPAWN_EGG.getId().getPath(), mcLoc("item/template_spawn_egg"));



    }
    // Unlike simpleItem(), the texture stem is passed explicitly rather than derived from the item's
    // own registry path - boat items are named "<wood>_boat" (matching this mod's other wood items),
    // but the pre-staged art (ported from the Bedrock module) is named "boat_<wood>", so the two don't
    // match by convention.
    private ItemModelBuilder boatItem(RegistrySupplier<Item> item, String texture) {
        return withExistingParent(item.getId().getPath(),
                new ResourceLocation("item/generated")).texture("layer0",
                new ResourceLocation(ExtraBiomes.MOD_ID, TexturePaths.item(texture)));
    }

    private ItemModelBuilder simpleItem(RegistrySupplier<Item> item){
        return withExistingParent(item.getId().getPath(),
            new ResourceLocation("item/generated")).texture("layer0",
                new ResourceLocation(ExtraBiomes.MOD_ID,TexturePaths.item(item.getId().getPath())));
    }
    public void evenSimplerBlockItem(RegistrySupplier<Block> block) {
        this.withExistingParent(ExtraBiomes.MOD_ID + ":" + ForgeRegistries.BLOCKS.getKey(block.get()).getPath(),
                modLoc("block/" + ForgeRegistries.BLOCKS.getKey(block.get()).getPath()));
    }

    public void trapdoorItem(RegistrySupplier<Block> block) {
        this.withExistingParent(ForgeRegistries.BLOCKS.getKey(block.get()).getPath(),
                modLoc("block/" + ForgeRegistries.BLOCKS.getKey(block.get()).getPath() + "_bottom"));
    }

    public void fenceItem(RegistrySupplier<Block> block, RegistrySupplier<Block> baseBlock) {
        this.withExistingParent(ForgeRegistries.BLOCKS.getKey(block.get()).getPath(), mcLoc("block/fence_inventory"))
                .texture("texture",  new ResourceLocation(ExtraBiomes.MOD_ID, TexturePaths.block(ForgeRegistries.BLOCKS.getKey(baseBlock.get()).getPath())));
    }

    public void buttonItem(RegistrySupplier<Block> block, RegistrySupplier<Block> baseBlock) {
        this.withExistingParent(ForgeRegistries.BLOCKS.getKey(block.get()).getPath(), mcLoc("block/button_inventory"))
                .texture("texture",  new ResourceLocation(ExtraBiomes.MOD_ID, TexturePaths.block(ForgeRegistries.BLOCKS.getKey(baseBlock.get()).getPath())));
    }

    private ItemModelBuilder simpleBlockItem(RegistrySupplier<Block> item) {
        return withExistingParent(item.getId().getPath(),
                new ResourceLocation("item/generated")).texture("layer0",
                new ResourceLocation(ExtraBiomes.MOD_ID,TexturePaths.item(item.getId().getPath())));
    }

    private ItemModelBuilder saplingItem(RegistrySupplier<Block> item) {
        return withExistingParent(item.getId().getPath(),
                new ResourceLocation("item/generated")).texture("layer0",
                new ResourceLocation(ExtraBiomes.MOD_ID, TexturePaths.block(item.getId().getPath())));
    }
}
