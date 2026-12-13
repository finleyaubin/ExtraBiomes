package net.winepicfin.extrabiomes.datagen;

import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.winepicfin.extrabiomes.ExtraBiomes;

// NeoForge 21.4 reshaped GatherDataEvent: it's now abstract, fired separately as
// GatherDataEvent.Server / GatherDataEvent.Client instead of one event carrying
// includeServer()/includeClient() booleans, addProvider(T) no longer takes a boolean gate (each
// subtype only fires when that half of datagen is actually running), and getExistingFileHelper()
// is gone along with the ExistingFileHelper class itself (see ModBlockStateProvider's header
// comment) - confirmed via javap on neoforge-21.4.157-universal.jar's GatherDataEvent.class.
//
@EventBusSubscriber(modid = ExtraBiomes.MOD_ID)
public class DataGenerators {
    @SubscribeEvent
    public static void gatherRegistryEntries(GatherDataRegistryEntriesEvent event){
        ModWorldGenProvider.register(event);
        // Recipes and their unlock advancements must share one bootstrap, see ModRecipeProvider.
        event.add(ModRecipeProvider.BOOTSTRAP)
                .add(Registries.LOOT_TABLE, ModLootTableProvider.create());
    }

    @SubscribeEvent
    public static void gatherServerData(GatherDataEvent.Server event){
        event.addProvider(ModBlockTagGenerator::new);
        event.addProvider(ModBiomeTagProvider::new);
        event.addProvider(ModItemTagGenerator::new);
        event.addProvider(ModDataMapProvider::new);
    }

    @SubscribeEvent
    public static void gatherClientData(GatherDataEvent.Client event){
        event.addProvider(ModBlockStateProvider::new);
        event.addProvider(ModItemModelProvider::new);
    }
}
