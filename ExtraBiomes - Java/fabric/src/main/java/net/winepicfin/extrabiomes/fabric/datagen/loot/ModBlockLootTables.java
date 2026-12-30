package net.winepicfin.extrabiomes.fabric.datagen.loot;

import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootTableProvider;
import net.winepicfin.extrabiomes.commondatagen.loot.ModBlockLootTableEntries;

// Fabric wiring for the shared block loot table entries in
// net.winepicfin.extrabiomes.commondatagen.loot.ModBlockLootTableEntries (common) - see that class's
// javadoc for why the entries live there instead of here directly. Unlike Forge (whose patched
// BlockLootSubProvider takes a getKnownBlocks() override to scope its "did every block get a loot
// table" completeness check to this mod's own blocks), plain vanilla's BlockLootSubProvider
// hardcodes that check against the ENTIRE BuiltInRegistries.BLOCK registry - extending it directly
// on Fabric throws "Missing loottable 'minecraft:blocks/stone' for 'minecraft:stone'" (and for every
// other vanilla/other-mod block) since nothing here generates tables for blocks that aren't ours.
// Fabric API's own FabricBlockLootTableProvider is the documented fix: it overrides that same
// completeness check to scope by FabricDataOutput#getModId() instead of the full registry.
public class ModBlockLootTables extends FabricBlockLootTableProvider {
    public ModBlockLootTables(FabricDataGenerator generator) {
        super(generator);
    }

    // BlockLoot keeps its own copy private.
    private static final float[] VANILLA_LEAVES_SAPLING_CHANCES = {0.05F, 0.0625F, 0.083333336F, 0.1F};

    @Override
    protected void generateBlockLootTables() {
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
}
