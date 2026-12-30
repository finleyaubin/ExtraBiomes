package net.winepicfin.extrabiomes.datagen.loot;

import net.minecraft.data.loot.BlockLoot;
import net.minecraft.world.level.block.Block;
import dev.architectury.registry.registries.RegistrySupplier;
import net.winepicfin.extrabiomes.block.ModBlocks;
import net.winepicfin.extrabiomes.commondatagen.loot.ModBlockLootTableEntries;
import org.jetbrains.annotations.NotNull;

public class ModBlockLootTables extends BlockLoot {
    // BlockLoot keeps its own copy private.
    private static final float[] VANILLA_LEAVES_SAPLING_CHANCES = {0.05F, 0.0625F, 0.083333336F, 0.1F};

    @Override
    protected void addTables() {
        ModBlockLootTableEntries.populate(
                this::dropSelf,
                this::add,
                ModBlockLootTables::createSlabItemTable,
                ModBlockLootTables::createDoorTable,
                (leavesBlock, saplingBlock) -> createLeavesDrops(leavesBlock, saplingBlock, VANILLA_LEAVES_SAPLING_CHANCES),
                ModBlockLootTables::createOreDrop,
                ModBlockLootTables::createSingleItemTable,
                ModBlockLootTables::createMushroomBlockDrop,
                ModBlockLootTables::createCopperOreDrops,
                ModBlockLootTables::createLapisOreDrops,
                ModBlockLootTables::createRedstoneOreDrops);
    }

    @Override
    protected @NotNull Iterable<Block> getKnownBlocks(){
        return java.util.stream.StreamSupport.stream(ModBlocks.BLOCKS.spliterator(), false).map(RegistrySupplier::get)::iterator;
    }
}
