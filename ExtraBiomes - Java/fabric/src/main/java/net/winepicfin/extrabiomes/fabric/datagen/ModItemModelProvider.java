package net.winepicfin.extrabiomes.fabric.datagen;

import net.minecraft.core.Registry;
import com.google.gson.JsonObject;
import net.winepicfin.extrabiomes.commondatagen.TexturePaths;
import net.minecraft.data.HashCache;
import net.minecraft.data.DataProvider;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.nio.file.Path;
import net.minecraft.data.models.model.ModelLocationUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.winepicfin.extrabiomes.ExtraBiomes;
import net.winepicfin.extrabiomes.block.ModBlocks;
import net.winepicfin.extrabiomes.item.ModItems;

import java.util.LinkedHashMap;
import java.util.List;
import java.io.IOException;
import java.util.function.Supplier;
import com.google.gson.JsonElement;
import java.util.HashMap;
import java.util.Map;

// Fabric port of forge/datagen/ModItemModelProvider.java. Every item that's really just the item-form
// of a block (stairs, slabs, fences, buttons, plates, gates, trapdoors, saplings, cube-shaped blocks,
// etc) already gets its item model auto-derived by ModBlockStateProvider (mirroring how Forge's own
// simpleBlockWithItem/stairsBlock/etc block-state helpers already covered those, leaving Forge's own
// ModItemModelProvider.registerModels() to only list genuinely standalone items). This class only
// covers that same standalone-item subset: hand items with their own texture, sign
// inventory icons (separate from the in-world block-entity-rendered model), the frog helmet,
// spawn eggs, and the black sandstone wall's item icon.
public class ModItemModelProvider implements DataProvider {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final Path assetsFolder;
    private final Map<ResourceLocation, Supplier<JsonElement>> models = new HashMap<>();

    public ModItemModelProvider(net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator generator) {
        this.assetsFolder = generator.getOutputFolder().resolve("assets");
        registerModels();
    }

    private void registerModels() {
        simpleItem(ModItems.PEBBLE.get());
        simpleItem(ModItems.MOSSY_PEBBLE.get());
        simpleItem(ModItems.COOKED_FROGS_LEGS.get());
        simpleItem(ModItems.FROGS_LEGS.get());
        simpleItem(ModItems.RAZOR_FEATHER.get());
        simpleItem(ModItems.DIAMOND_RAZOR_FEATHER.get());
        simpleItem(ModItems.NETHERITE_RAZOR_FEATHER.get());
        simpleItem(ModItems.PIRANHA.get());
        simpleItem(ModItems.COOKED_PIRANHA.get());
        simpleItem(ModItems.WORM.get());
        simpleItem(ModItems.BAIT.get());
        simpleItem(ModItems.JELLYFISH_JAM_BOTTLE.get());
        simpleItem(ModItems.JELLYFISHING_NET_EMPTY.get());
        simpleItem(ModItems.JELLYFISHING_NET_FULL.get());
        simpleItem(ModItems.BUCKET_OF_GOO.get());
        // Boat items - see ModItems.BOAT_MODEL_ENTRIES (common) for which wood type uses which texture.
        ModItems.BOAT_MODEL_ENTRIES.forEach(entry -> boatItem(entry.item().get(), entry.texture()));
        simpleItem(ModItems.FROG_HELMET.get());

        // Sign items have their own flat inventory icon, separate from the in-world
        // block model (which is rendered by a block entity renderer) that ModBlockStateProvider wrote.
        simpleItem(ModItems.MYSTIC_SIGN.get());
        simpleItem(ModItems.SKY_SIGN.get());
        simpleItem(ModItems.PALM_SIGN.get());
        simpleItem(ModItems.GILDED_SKY_SIGN.get());
        simpleItem(ModItems.LARCH_SIGN.get());

        // Trapdoors delegate to their block model instead (see ModBlockStateProvider.trapdoorBlockState).
        simpleItem(ModBlocks.MYSTIC_DOOR.get().asItem());
        simpleItem(ModBlocks.SKY_DOOR.get().asItem());
        simpleItem(ModBlocks.PALM_DOOR.get().asItem());
        simpleItem(ModBlocks.GILDED_SKY_DOOR.get().asItem());
        simpleItem(ModBlocks.LARCH_DOOR.get().asItem());

        // Black Sandstone Wall - "wall_inventory" parent needs an explicit item entry (walls, unlike
        // most blocks, use a dedicated inventory-only model rather than reusing a placed-block model).
        withExistingParent(ModBlocks.BLACK_SANDSTONE_WALL.getId().getPath(), "minecraft:block/wall_inventory")
                .add("wall", new ResourceLocation(ExtraBiomes.MOD_ID, TexturePaths.block("black_sandstone")).toString());

        // Spawn Eggs
        spawnEgg(ModItems.PUCKOO_SPAWN_EGG.get());
        spawnEgg(ModItems.WORM_SPAWN_EGG.get());
        spawnEgg(ModItems.TREEFROG_SPAWN_EGG.get());
        spawnEgg(ModItems.HOPPLESHROOM_SPAWN_EGG.get());
        spawnEgg(ModItems.GIANT_TORTOISE_SPAWN_EGG.get());
        spawnEgg(ModItems.JELLYFISH_SPAWN_EGG.get());
        spawnEgg(ModItems.PIRANHA_SPAWN_EGG.get());
        spawnEgg(ModItems.HARPY_SPAWN_EGG.get());
    }

    private void simpleItem(Item item) {
        ResourceLocation id = ModelLocationUtils.getModelLocation(item);
        // decorateItemModelLocation(path) defaults to the "minecraft" namespace, not this mod's - producing missing textures.
        ResourceLocation texture = new ResourceLocation(ExtraBiomes.MOD_ID, TexturePaths.item(Registry.ITEM.getKey(item).getPath()));
        models.put(id, () -> {
            JsonObject json = new JsonObject();
            json.addProperty("parent", "minecraft:item/generated");
            JsonObject textures = new JsonObject();
            textures.addProperty("layer0", texture.toString());
            json.add("textures", textures);
            return json;
        });
    }

    // Unlike simpleItem(), the texture stem is passed explicitly rather than derived from the item's
    // own registry path - boat items are named "<wood>_boat" (matching this mod's other wood items),
    // but the pre-staged art (ported from the Bedrock module) is named "boat_<wood>", so the two don't
    // match by convention.
    private void boatItem(Item item, String texture) {
        ResourceLocation id = ModelLocationUtils.getModelLocation(item);
        ResourceLocation textureLocation = new ResourceLocation(ExtraBiomes.MOD_ID, TexturePaths.item(texture));
        models.put(id, () -> {
            JsonObject json = new JsonObject();
            json.addProperty("parent", "minecraft:item/generated");
            JsonObject textures = new JsonObject();
            textures.addProperty("layer0", textureLocation.toString());
            json.add("textures", textures);
            return json;
        });
    }

    private void spawnEgg(Item item) {
        withExistingParent(Registry.ITEM.getKey(item).getPath(), "minecraft:item/template_spawn_egg");
    }

    // Minimal withExistingParent-style builder: registers a model whose only content is "parent" plus
    // whatever textures the caller adds.
    private ItemModelBuilder withExistingParent(String path, String parent) {
        ResourceLocation id = new ResourceLocation(ExtraBiomes.MOD_ID, "item/" + path);
        ItemModelBuilder builder = new ItemModelBuilder(parent);
        models.put(id, builder::build);
        return builder;
    }

    private static class ItemModelBuilder {
        private final String parent;
        private final Map<String, String> textures = new LinkedHashMap<>();

        private ItemModelBuilder(String parent) {
            this.parent = parent;
        }

        ItemModelBuilder add(String slot, String texture) {
            textures.put(slot, texture);
            return this;
        }

        JsonElement build() {
            JsonObject json = new JsonObject();
            json.addProperty("parent", parent);
            if (!textures.isEmpty()) {
                JsonObject textureJson = new JsonObject();
                textures.forEach(textureJson::addProperty);
                json.add("textures", textureJson);
            }
            return json;
        }
    }

    @Override
    public void run(HashCache cache) throws IOException {
        for (var entry : models.entrySet()) {
            save(cache, entry.getValue().get(), "models", entry.getKey());
        }
    }

    private void save(HashCache cache, JsonElement json, String folder, ResourceLocation id) throws IOException {
        Path file = assetsFolder.resolve(id.getNamespace()).resolve(folder).resolve(id.getPath() + ".json");
        DataProvider.save(GSON, cache, json, file);
    }

    @Override
    public String getName() {
        return "Item Models";
    }
}
