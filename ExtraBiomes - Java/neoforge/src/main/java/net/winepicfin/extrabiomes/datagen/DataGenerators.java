package net.winepicfin.extrabiomes.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.winepicfin.extrabiomes.ExtraBiomes;

import java.util.concurrent.CompletableFuture;

// NeoForge 21.4 reshaped GatherDataEvent: it's now abstract, fired separately as
// GatherDataEvent.Server / GatherDataEvent.Client instead of one event carrying
// includeServer()/includeClient() booleans, addProvider(T) no longer takes a boolean gate (each
// subtype only fires when that half of datagen is actually running), and getExistingFileHelper()
// is gone along with the ExistingFileHelper class itself (see ModBlockStateProvider's header
// comment) - confirmed via javap on neoforge-21.4.157-universal.jar's GatherDataEvent.class.
//
// As of 26.3, recipes/advancements/loot tables are themselves full BootstrapContext-backed
// registries (Registries.RECIPE/ADVANCEMENT/LOOT_TABLE) rather than DataProviders, wired in via
// event.createWorldRegistryObjects()/createReloadableRegistryObjects() instead of addProvider() -
// see ModWorldGenProvider and ModRecipeProvider for the RegistrySetBuilders themselves.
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
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getWorldLookupProvider();
        var packOutput = event.getGenerator().getPackOutput();
        event.addProvider(new ModBlockTagGenerator(packOutput, lookupProvider));
        event.addProvider(new ModBiomeTagProvider(packOutput, lookupProvider));
        event.addProvider(new ModItemTagGenerator(packOutput, lookupProvider));
        event.addProvider(new ModDataMapProvider(packOutput, lookupProvider));
    }

    @SubscribeEvent
    public static void gatherClientData(GatherDataEvent.Client event){
        var packOutput = event.getGenerator().getPackOutput();
        event.addProvider(new ModBlockStateProvider(packOutput));
        event.addProvider(new ModItemModelProvider(packOutput));
    }
}
