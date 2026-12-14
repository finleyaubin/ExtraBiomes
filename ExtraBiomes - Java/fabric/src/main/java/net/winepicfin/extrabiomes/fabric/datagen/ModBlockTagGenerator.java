package net.winepicfin.extrabiomes.fabric.datagen;

import net.minecraft.core.registries.Registries;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import dev.architectury.registry.registries.RegistrySupplier;
import net.winepicfin.extrabiomes.commondatagen.ModTagContents;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.winepicfin.extrabiomes.block.ModBlocks;
import net.winepicfin.extrabiomes.commondatagen.ModTagContents;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.concurrent.CompletableFuture;

// Fabric port of forge/datagen/ModBlockTagGenerator.java. Fabric API's FabricTagProvider.BlockTagProvider
// is the direct equivalent of Forge's net.minecraftforge.common.data.BlockTagsProvider convenience class
// (both just wrap vanilla TagsProvider<Block> with a computed "blocks" tag directory). Forge's
// Tags.Blocks.NEEDS_WOOD_TOOL (a Forge-only common convention tag) has no Fabric Convention Tags
// equivalent wired up elsewhere in this mod, so it's dropped here rather than guessing at one.
public class ModBlockTagGenerator extends FabricTagProvider.BlockTagProvider {

    public ModBlockTagGenerator(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider);
    }

    @Override
    protected void addTags(HolderLookup.@NotNull Provider provider) {

        this.valueLookupBuilder(BlockTags.NEEDS_STONE_TOOL).add(keys(
                ModBlocks.NETHER_COPPER_ORE.get(),
                ModBlocks.NETHER_IRON_ORE.get(),
                ModBlocks.NETHER_LAPIS_ORE.get()
        ));

        this.valueLookupBuilder(BlockTags.NEEDS_IRON_TOOL).add(keys(
                ModBlocks.NETHER_EMERALD_ORE.get(),
                ModBlocks.NETHER_REDSTONE_ORE.get(),
                ModBlocks.NETHER_DIAMOND_ORE.get()
        ));

        this.valueLookupBuilder(BlockTags.NEEDS_DIAMOND_TOOL);

        this.valueLookupBuilder(BlockTags.MINEABLE_WITH_PICKAXE).add(keys(
                ModBlocks.DENSE_CLOUD_BRICK.get(),
                ModBlocks.DENSE_CLOUD_BRICK_SLAB.get(),
                ModBlocks.DENSE_CLOUD_BRICK_STAIRS.get(),
                ModBlocks.NETHER_DIAMOND_ORE.get(),
                ModBlocks.NETHER_COAL_ORE.get(),
                ModBlocks.NETHER_COPPER_ORE.get(),
                ModBlocks.NETHER_EMERALD_ORE.get(),
                ModBlocks.NETHER_IRON_ORE.get(),
                ModBlocks.NETHER_LAPIS_ORE.get(),
                ModBlocks.NETHER_REDSTONE_ORE.get(),
                ModBlocks.PEBBLE.get(),
                ModBlocks.MOSSY_PEBBLE.get(),
                ModBlocks.GRASS_STONE.get(),
                ModBlocks.BLACK_SANDSTONE.get(),
                ModBlocks.CHISELED_BLACK_SANDSTONE.get(),
                ModBlocks.CUT_BLACK_SANDSTONE.get(),
                ModBlocks.SMOOTH_BLACK_SANDSTONE.get(),
                ModBlocks.BLACK_SANDSTONE_SLAB.get(),
                ModBlocks.CUT_BLACK_SANDSTONE_SLAB.get(),
                ModBlocks.SMOOTH_BLACK_SANDSTONE_SLAB.get(),
                ModBlocks.BLACK_SANDSTONE_STAIRS.get(),
                ModBlocks.SMOOTH_BLACK_SANDSTONE_STAIRS.get(),
                ModBlocks.BLACK_SANDSTONE_WALL.get()
        ));

        this.valueLookupBuilder(BlockTags.MINEABLE_WITH_AXE).add(keys(
                ModBlocks.STICK_PILE.get(),
                // mystic wood
                ModBlocks.MYSTIC_PLANKS.get(),
                ModBlocks.MYSTIC_STAIRS.get(),
                ModBlocks.MYSTIC_SLAB.get(),
                ModBlocks.MYSTIC_BUTTON.get(),
                ModBlocks.MYSTIC_PRESSURE_PLATE.get(),
                ModBlocks.MYSTIC_FENCE.get(),
                ModBlocks.MYSTIC_FENCE_GATE.get(),
                ModBlocks.MYSTIC_DOOR.get(),
                ModBlocks.MYSTIC_TRAPDOOR.get(),
                ModBlocks.MYSTIC_SHELF.get(),
                ModBlocks.MYSTIC_SIGN.get(),
                ModBlocks.MYSTIC_HANGING_SIGN.get(),
                ModBlocks.MYSTIC_WALL_SIGN.get(),
                ModBlocks.MYSTIC_WALL_HANGING_SIGN.get(),
                // sky wood
                ModBlocks.SKY_PLANKS.get(),
                ModBlocks.SKY_STAIRS.get(),
                ModBlocks.SKY_SLAB.get(),
                ModBlocks.SKY_BUTTON.get(),
                ModBlocks.SKY_PRESSURE_PLATE.get(),
                ModBlocks.SKY_FENCE.get(),
                ModBlocks.SKY_FENCE_GATE.get(),
                ModBlocks.SKY_DOOR.get(),
                ModBlocks.SKY_TRAPDOOR.get(),
                ModBlocks.SKY_SHELF.get(),
                ModBlocks.SKY_SIGN.get(),
                ModBlocks.SKY_HANGING_SIGN.get(),
                ModBlocks.SKY_WALL_SIGN.get(),
                ModBlocks.SKY_WALL_HANGING_SIGN.get(),
                ModBlocks.LARCH_PLANKS.get(),
                ModBlocks.LARCH_STAIRS.get(),
                ModBlocks.LARCH_SLAB.get(),
                ModBlocks.LARCH_BUTTON.get(),
                ModBlocks.LARCH_PRESSURE_PLATE.get(),
                ModBlocks.LARCH_FENCE.get(),
                ModBlocks.LARCH_FENCE_GATE.get(),
                ModBlocks.LARCH_DOOR.get(),
                ModBlocks.LARCH_TRAPDOOR.get(),
                ModBlocks.LARCH_SHELF.get(),
                ModBlocks.LARCH_SIGN.get(),
                ModBlocks.LARCH_HANGING_SIGN.get(),
                ModBlocks.LARCH_WALL_SIGN.get(),
                ModBlocks.LARCH_WALL_HANGING_SIGN.get(),
                // palm wood
                ModBlocks.PALM_PLANKS.get(),
                ModBlocks.PALM_STAIRS.get(),
                ModBlocks.PALM_SLAB.get(),
                ModBlocks.PALM_BUTTON.get(),
                ModBlocks.PALM_PRESSURE_PLATE.get(),
                ModBlocks.PALM_FENCE.get(),
                ModBlocks.PALM_FENCE_GATE.get(),
                ModBlocks.PALM_DOOR.get(),
                ModBlocks.PALM_TRAPDOOR.get(),
                ModBlocks.PALM_SHELF.get(),
                ModBlocks.PALM_SIGN.get(),
                ModBlocks.PALM_HANGING_SIGN.get(),
                ModBlocks.PALM_WALL_SIGN.get(),
                ModBlocks.PALM_WALL_HANGING_SIGN.get(),
                // Gilded_sky wood
                ModBlocks.GILDED_SKY_PLANKS.get(),
                ModBlocks.GILDED_SKY_STAIRS.get(),
                ModBlocks.GILDED_SKY_SLAB.get(),
                ModBlocks.GILDED_SKY_BUTTON.get(),
                ModBlocks.GILDED_SKY_PRESSURE_PLATE.get(),
                ModBlocks.GILDED_SKY_FENCE.get(),
                ModBlocks.GILDED_SKY_FENCE_GATE.get(),
                ModBlocks.GILDED_SKY_DOOR.get(),
                ModBlocks.GILDED_SKY_TRAPDOOR.get(),
                ModBlocks.GILDED_SKY_SHELF.get(),
                ModBlocks.GILDED_SKY_SIGN.get(),
                ModBlocks.GILDED_SKY_HANGING_SIGN.get(),
                ModBlocks.GILDED_SKY_WALL_SIGN.get(),
                ModBlocks.GILDED_SKY_WALL_HANGING_SIGN.get()
        ));
        this.valueLookupBuilder(BlockTags.MINEABLE_WITH_SHOVEL).add(keys(
                ModBlocks.BLACK_SAND.get()
        ));
        this.valueLookupBuilder(BlockTags.MINEABLE_WITH_HOE).add(blocks(ModTagContents.LEAVES));

        this.valueLookupBuilder(BlockTags.WOODEN_FENCES).add(keys(
                ModBlocks.MYSTIC_FENCE.get(),
                ModBlocks.SKY_FENCE.get(),
                ModBlocks.LARCH_FENCE.get(),
                ModBlocks.PALM_FENCE.get(),
                ModBlocks.GILDED_SKY_FENCE.get()
        ));

        this.valueLookupBuilder(BlockTags.FENCE_GATES).add(keys(
                ModBlocks.MYSTIC_FENCE_GATE.get(),
                ModBlocks.SKY_FENCE_GATE.get(),
                ModBlocks.LARCH_FENCE_GATE.get(),
                ModBlocks.PALM_FENCE_GATE.get(),
                ModBlocks.GILDED_SKY_FENCE_GATE.get()
        ));

        this.valueLookupBuilder(BlockTags.LOGS).add(keys(
                ModBlocks.MYSTIC_LOG.get(),
                ModBlocks.STRIPPED_MYSTIC_LOG.get(),
                ModBlocks.MYSTIC_WOOD.get(),
                ModBlocks.STRIPPED_MYSTIC_WOOD.get(),
                ModBlocks.PALM_LOG.get(),
                ModBlocks.STRIPPED_PALM_LOG.get(),
                ModBlocks.PALM_WOOD.get(),
                ModBlocks.STRIPPED_PALM_WOOD.get(),
                ModBlocks.SKY_LOG.get(),
                ModBlocks.STRIPPED_SKY_LOG.get(),
                ModBlocks.SKY_WOOD.get(),
                ModBlocks.STRIPPED_SKY_WOOD.get(),
                ModBlocks.LARCH_LOG.get(),
                ModBlocks.STRIPPED_LARCH_LOG.get(),
                ModBlocks.LARCH_WOOD.get(),
                ModBlocks.STRIPPED_LARCH_WOOD.get(),
                ModBlocks.GILDED_SKY_LOG.get(),
                ModBlocks.GILDED_SKY_WOOD.get(),
                ModBlocks.STRIPPED_GILDED_SKY_LOG.get(),
                ModBlocks.STRIPPED_GILDED_SKY_WOOD.get()
        ));
        this.valueLookupBuilder(BlockTags.LOGS_THAT_BURN).add(keys(
                ModBlocks.MYSTIC_LOG.get(),
                ModBlocks.STRIPPED_MYSTIC_LOG.get(),
                ModBlocks.MYSTIC_WOOD.get(),
                ModBlocks.STRIPPED_MYSTIC_WOOD.get(),
                ModBlocks.PALM_LOG.get(),
                ModBlocks.STRIPPED_PALM_LOG.get(),
                ModBlocks.PALM_WOOD.get(),
                ModBlocks.STRIPPED_PALM_WOOD.get(),
                ModBlocks.SKY_LOG.get(),
                ModBlocks.STRIPPED_SKY_LOG.get(),
                ModBlocks.SKY_WOOD.get(),
                ModBlocks.STRIPPED_SKY_WOOD.get(),
                ModBlocks.LARCH_LOG.get(),
                ModBlocks.STRIPPED_LARCH_LOG.get(),
                ModBlocks.LARCH_WOOD.get(),
                ModBlocks.STRIPPED_LARCH_WOOD.get(),
                ModBlocks.GILDED_SKY_LOG.get(),
                ModBlocks.GILDED_SKY_WOOD.get(),
                ModBlocks.STRIPPED_GILDED_SKY_LOG.get(),
                ModBlocks.STRIPPED_GILDED_SKY_WOOD.get()
        ));
        this.valueLookupBuilder(BlockTags.LEAVES).add(keys(
                ModBlocks.MYSTIC_LEAVES.get(),
                ModBlocks.SKY_LEAVES.get(),
                ModBlocks.LARCH_LEAVES.get(),
                ModBlocks.PALM_LEAVES.get()
        ));
        this.valueLookupBuilder(BlockTags.PLANKS).add(keys(
                ModBlocks.MYSTIC_PLANKS.get(),
                ModBlocks.SKY_PLANKS.get(),
                ModBlocks.LARCH_PLANKS.get(),
                ModBlocks.PALM_PLANKS.get(),
                ModBlocks.GILDED_SKY_PLANKS.get()
        ));

        this.valueLookupBuilder(BlockTags.WALLS).add(blocks(ModTagContents.WALLS));
        this.valueLookupBuilder(BlockTags.STAIRS).add(blocks(ModTagContents.STONE_STAIRS));
        this.valueLookupBuilder(BlockTags.SLABS).add(blocks(ModTagContents.STONE_SLABS));

        // The vanilla stairs/slabs/doors/trapdoors/buttons/pressure_plates/signs tags already nest
        // these wooden_* tags, so filling the wooden_* ones is enough for the parent tags too.
        this.valueLookupBuilder(BlockTags.WOODEN_STAIRS).add(blocks(ModTagContents.WOODEN_STAIRS));
        this.valueLookupBuilder(BlockTags.WOODEN_SLABS).add(blocks(ModTagContents.WOODEN_SLABS));
        this.valueLookupBuilder(BlockTags.WOODEN_BUTTONS).add(blocks(ModTagContents.WOODEN_BUTTONS));
        this.valueLookupBuilder(BlockTags.WOODEN_PRESSURE_PLATES).add(blocks(ModTagContents.WOODEN_PRESSURE_PLATES));
        this.valueLookupBuilder(BlockTags.WOODEN_DOORS).add(blocks(ModTagContents.WOODEN_DOORS));
        this.valueLookupBuilder(BlockTags.WOODEN_TRAPDOORS).add(blocks(ModTagContents.WOODEN_TRAPDOORS));
        this.valueLookupBuilder(BlockTags.WOODEN_SHELVES).add(blocks(ModTagContents.WOODEN_SHELVES));
        this.valueLookupBuilder(BlockTags.STANDING_SIGNS).add(blocks(ModTagContents.STANDING_SIGNS));
        this.valueLookupBuilder(BlockTags.WALL_SIGNS).add(blocks(ModTagContents.WALL_SIGNS));
        this.valueLookupBuilder(BlockTags.CEILING_HANGING_SIGNS).add(blocks(ModTagContents.CEILING_HANGING_SIGNS));
        this.valueLookupBuilder(BlockTags.WALL_HANGING_SIGNS).add(blocks(ModTagContents.WALL_HANGING_SIGNS));
        this.valueLookupBuilder(BlockTags.SAPLINGS).add(blocks(ModTagContents.SAPLINGS));
        this.valueLookupBuilder(BlockTags.SAND).add(blocks(ModTagContents.SAND));

        this.valueLookupBuilder(ConventionalBlockTags.STRIPPED_LOGS).add(blocks(ModTagContents.STRIPPED_LOGS));
        this.valueLookupBuilder(ConventionalBlockTags.STRIPPED_WOODS).add(blocks(ModTagContents.STRIPPED_WOODS));
        this.valueLookupBuilder(ConventionalBlockTags.ORES).add(blocks(ModTagContents.ORES));
        this.valueLookupBuilder(BlockTags.MINEABLE_WITH_AXE).add(blocks(ModTagContents.HUGE_MUSHROOM_BLOCKS));
        this.valueLookupBuilder(BlockTags.ENDERMAN_HOLDABLE).add(blocks(ModTagContents.MUSHROOMS));
        ModTagContents.CONVENTIONAL_BLOCK_TAGS.forEach((path, blocks) ->
                this.valueLookupBuilder(ModTagContents.conventionalTag(Registries.BLOCK, path)).add(blocks(blocks)));
        ModTagContents.FARMERS_DELIGHT_BLOCK_TAGS.forEach((path, blocks) ->
                this.valueLookupBuilder(ModTagContents.farmersDelightTag(Registries.BLOCK, path)).add(blocks(blocks)));

        // Vanilla's #minecraft:terracotta (part of overworld_carver_replaceables) covers every
        // plain/colored terracotta block, which is why cave carvers cut through ModSurfaceRules'
        // regular-terracotta bands fine but leave the glazed-terracotta bands standing untouched -
        // glazed terracotta isn't in that tag at all. Adding the four colors used there fixes it.
        this.valueLookupBuilder(BlockTags.OVERWORLD_CARVER_REPLACEABLES).add(keys(
                Blocks.WHITE_GLAZED_TERRACOTTA,
                Blocks.ORANGE_GLAZED_TERRACOTTA,
                Blocks.RED_GLAZED_TERRACOTTA,
                Blocks.BLACK_GLAZED_TERRACOTTA,
                // The Netherlands is netherrack down to bedrock (see ModSurfaceRules).
                Blocks.NETHERRACK
        ));


    }

    private static Block[] blocks(List<RegistrySupplier<Block>> blocks) {
        return blocks.stream().map(RegistrySupplier::get).toArray(Block[]::new);
    }

    // valueLookupBuilder()'s TagAppender takes Block directly (Fabric API 1.21.6+), so this is now an identity passthrough.
    private static Block[] keys(Block... blocks) {
        return blocks;
    }
}
