package net.winepicfin.extrabiomes.datagen;

import net.minecraft.data.DataGenerator;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.forge.event.lifecycle.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.winepicfin.extrabiomes.ExtraBiomes;

@Mod.EventBusSubscriber(modid = ExtraBiomes.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class DataGenerators {
    @SubscribeEvent
    public static void gatherData(GatherDataEvent event){
        DataGenerator generator = event.getGenerator();
        ExistingFileHelper existingFileHelper = event.getExistingFileHelper();

        if (event.includeServer()) generator.addProvider(new ModRecipeProvider(generator));
        if (event.includeServer()) generator.addProvider(new ModLootTableProvider(generator));

        if (event.includeClient()) generator.addProvider(new ModBlockStateProvider(generator, existingFileHelper));
        if (event.includeClient()) generator.addProvider(new ModItemModelProvider(generator, existingFileHelper));

        ModBlockTagGenerator blockTags = new ModBlockTagGenerator(generator, existingFileHelper);
        if (event.includeServer()) generator.addProvider(blockTags);
        if (event.includeServer()) generator.addProvider(new ModBiomeTagProvider(generator, existingFileHelper));
        if (event.includeServer()) generator.addProvider(new ModItemTagGenerator(generator, blockTags, existingFileHelper));

        if (event.includeServer()) generator.addProvider(new ModAdvancementProvider(generator, existingFileHelper));
    }
}
