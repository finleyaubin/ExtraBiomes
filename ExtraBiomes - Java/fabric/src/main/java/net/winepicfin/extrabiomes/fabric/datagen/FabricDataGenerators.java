package net.winepicfin.extrabiomes.fabric.datagen;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.winepicfin.extrabiomes.fabric.datagen.loot.ModBlockLootTables;
import net.winepicfin.extrabiomes.fabric.datagen.loot.ModEntityLootTables;

// Worldgen is committed JSON in common/src/main/resources/data, so only tags, loot, recipes, models and advancements are generated.
public class FabricDataGenerators implements DataGeneratorEntrypoint {
    @Override
    public void onInitializeDataGenerator(FabricDataGenerator generator) {
        generator.addProvider(ModRecipeProvider::new);
        generator.addProvider(ModBlockLootTables::new);
        generator.addProvider(ModEntityLootTables::new);

        ModBlockTagGenerator blockTags = generator.addProvider(ModBlockTagGenerator::new);
        generator.addProvider(ModBiomeTagProvider::new);
        generator.addProvider(output -> new ModItemTagGenerator(output, blockTags));

        generator.addProvider(ModBlockStateProvider::new);
        generator.addProvider(ModItemModelProvider::new);

        generator.addProvider(ModAdvancementProvider::new);
    }
}
