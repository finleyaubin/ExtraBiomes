package net.winepicfin.extrabiomes.datagen;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.tags.ItemTags;
import net.neoforged.neoforge.common.Tags;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import dev.architectury.registry.registries.RegistrySupplier;
import net.winepicfin.extrabiomes.ExtraBiomes;
import net.winepicfin.extrabiomes.block.ModBlocks;
import net.winepicfin.extrabiomes.commondatagen.ModTagContents;
import net.winepicfin.extrabiomes.item.ModItems;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ModItemTagGenerator extends ItemTagsProvider {

    public ModItemTagGenerator(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider, CompletableFuture<TagLookup<Block>> blockTags, @Nullable ExistingFileHelper existingFileHelper) {
        super(packOutput, lookupProvider, blockTags, ExtraBiomes.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.@NotNull Provider provider) {
        //this.tag(ItemTags.TRIMMABLE_ARMOR).add(ModItems.FROG_HELMET.get()); does now work with the gecolib model

        this.tag(ItemTags.WOODEN_FENCES).add(
                ModBlocks.MYSTIC_FENCE.get().asItem(),
                ModBlocks.SKY_FENCE.get().asItem(),
                ModBlocks.PALM_FENCE.get().asItem(),
                ModBlocks.LARCH_FENCE.get().asItem(),
                ModBlocks.GILDED_SKY_FENCE.get().asItem()
        );

        this.tag(ItemTags.FENCE_GATES).add(
                ModBlocks.MYSTIC_FENCE_GATE.get().asItem(),
                ModBlocks.SKY_FENCE_GATE.get().asItem(),
                ModBlocks.PALM_FENCE_GATE.get().asItem(),
                ModBlocks.LARCH_FENCE_GATE.get().asItem(),
                ModBlocks.GILDED_SKY_FENCE_GATE.get().asItem()
        );

        this.tag(ItemTags.LOGS).add(
                ModBlocks.MYSTIC_LOG.get().asItem(),
                ModBlocks.STRIPPED_MYSTIC_LOG.get().asItem(),
                ModBlocks.MYSTIC_WOOD.get().asItem(),
                ModBlocks.STRIPPED_MYSTIC_WOOD.get().asItem(),
                ModBlocks.SKY_LOG.get().asItem(),
                ModBlocks.STRIPPED_SKY_LOG.get().asItem(),
                ModBlocks.SKY_WOOD.get().asItem(),
                ModBlocks.STRIPPED_SKY_WOOD.get().asItem(),
                ModBlocks.GILDED_SKY_LOG.get().asItem(),
                ModBlocks.STRIPPED_GILDED_SKY_LOG.get().asItem(),
                ModBlocks.GILDED_SKY_WOOD.get().asItem(),
                ModBlocks.STRIPPED_GILDED_SKY_WOOD.get().asItem(),
                ModBlocks.PALM_LOG.get().asItem(),
                ModBlocks.STRIPPED_PALM_LOG.get().asItem(),
                ModBlocks.PALM_WOOD.get().asItem(),
                ModBlocks.LARCH_LOG.get().asItem(),
                ModBlocks.STRIPPED_LARCH_LOG.get().asItem(),
                ModBlocks.LARCH_WOOD.get().asItem(),
                ModBlocks.STRIPPED_LARCH_WOOD.get().asItem(),
                ModBlocks.STRIPPED_PALM_WOOD.get().asItem()
        );
        this.tag(ItemTags.LOGS_THAT_BURN).add(
                ModBlocks.MYSTIC_LOG.get().asItem(),
                ModBlocks.STRIPPED_MYSTIC_LOG.get().asItem(),
                ModBlocks.MYSTIC_WOOD.get().asItem(),
                ModBlocks.STRIPPED_MYSTIC_WOOD.get().asItem(),
                ModBlocks.SKY_LOG.get().asItem(),
                ModBlocks.STRIPPED_SKY_LOG.get().asItem(),
                ModBlocks.SKY_WOOD.get().asItem(),
                ModBlocks.STRIPPED_SKY_WOOD.get().asItem(),
                ModBlocks.GILDED_SKY_LOG.get().asItem(),
                ModBlocks.STRIPPED_GILDED_SKY_LOG.get().asItem(),
                ModBlocks.GILDED_SKY_WOOD.get().asItem(),
                ModBlocks.STRIPPED_GILDED_SKY_WOOD.get().asItem(),
                ModBlocks.PALM_LOG.get().asItem(),
                ModBlocks.STRIPPED_PALM_LOG.get().asItem(),
                ModBlocks.PALM_WOOD.get().asItem(),
                ModBlocks.LARCH_LOG.get().asItem(),
                ModBlocks.STRIPPED_LARCH_LOG.get().asItem(),
                ModBlocks.LARCH_WOOD.get().asItem(),
                ModBlocks.STRIPPED_LARCH_WOOD.get().asItem(),
                ModBlocks.STRIPPED_PALM_WOOD.get().asItem()
        );
        this.tag(ItemTags.LEAVES).add(
                ModBlocks.MYSTIC_LEAVES.get().asItem(),
                ModBlocks.SKY_LEAVES.get().asItem(),
                ModBlocks.LARCH_LEAVES.get().asItem(),
                ModBlocks.PALM_LEAVES.get().asItem()
        );
        this.tag(ItemTags.PLANKS).add(
                ModBlocks.MYSTIC_PLANKS.get().asItem(),
                ModBlocks.SKY_PLANKS.get().asItem(),
                ModBlocks.PALM_PLANKS.get().asItem(),
                ModBlocks.LARCH_PLANKS.get().asItem(),
                ModBlocks.GILDED_SKY_PLANKS.get().asItem()
        );

        this.tag(ItemTags.BOATS).add(ModItems.BOAT_ITEMS.stream().map(RegistrySupplier::get).toArray(Item[]::new));
        this.tag(ItemTags.CHEST_BOATS).add(ModItems.CHEST_BOAT_ITEMS.stream().map(RegistrySupplier::get).toArray(Item[]::new));

        this.tag(ItemTags.WALLS).add(itemKeys(ModTagContents.WALLS));
        this.tag(ItemTags.STAIRS).add(itemKeys(ModTagContents.STONE_STAIRS));
        this.tag(ItemTags.SLABS).add(itemKeys(ModTagContents.STONE_SLABS));
        this.tag(ItemTags.WOODEN_STAIRS).add(itemKeys(ModTagContents.WOODEN_STAIRS));
        this.tag(ItemTags.WOODEN_SLABS).add(itemKeys(ModTagContents.WOODEN_SLABS));
        this.tag(ItemTags.WOODEN_BUTTONS).add(itemKeys(ModTagContents.WOODEN_BUTTONS));
        this.tag(ItemTags.WOODEN_PRESSURE_PLATES).add(itemKeys(ModTagContents.WOODEN_PRESSURE_PLATES));
        this.tag(ItemTags.WOODEN_DOORS).add(itemKeys(ModTagContents.WOODEN_DOORS));
        this.tag(ItemTags.WOODEN_TRAPDOORS).add(itemKeys(ModTagContents.WOODEN_TRAPDOORS));
        this.tag(ItemTags.SIGNS).add(ModTagContents.SIGN_ITEMS.stream().map(RegistrySupplier::get).toArray(Item[]::new));
        this.tag(ItemTags.HANGING_SIGNS).add(ModTagContents.HANGING_SIGN_ITEMS.stream().map(RegistrySupplier::get).toArray(Item[]::new));
        this.tag(ItemTags.SAPLINGS).add(itemKeys(ModTagContents.SAPLINGS));
        this.tag(ItemTags.SAND).add(itemKeys(ModTagContents.SAND));

        this.tag(Tags.Items.STRIPPED_LOGS).add(itemKeys(ModTagContents.STRIPPED_LOGS));
        this.tag(Tags.Items.STRIPPED_WOODS).add(itemKeys(ModTagContents.STRIPPED_WOODS));
        this.tag(Tags.Items.ORES).add(itemKeys(ModTagContents.ORES));
        this.tag(Tags.Items.MUSHROOMS).add(itemKeys(ModTagContents.MUSHROOMS));
        ModTagContents.CONVENTIONAL_BLOCK_TAGS.forEach((path, blocks) ->
                this.tag(ModTagContents.conventionalTag(Registries.ITEM, path)).add(itemKeys(blocks)));
        ModTagContents.CONVENTIONAL_FOOD_TAGS.forEach((path, items) -> this.tag(ModTagContents.conventionalTag(Registries.ITEM, path))
                .add(items.stream().map(RegistrySupplier::get).toArray(net.minecraft.world.item.Item[]::new)));
        ModTagContents.VANILLA_ITEM_TAGS.forEach((path, items) -> this.tag(TagKey.create(Registries.ITEM, ResourceLocation.withDefaultNamespace(path)))
                .add(items.stream().map(RegistrySupplier::get).toArray(net.minecraft.world.item.Item[]::new)));
    }

    private static Item[] itemKeys(List<RegistrySupplier<Block>> blocks) {
        return blocks.stream().map(b -> b.get().asItem()).toArray(Item[]::new);
    }
}
