package net.winepicfin.extrabiomes.item;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.*;
import dev.architectury.registry.registries.DeferredRegister;
import net.minecraft.core.Registry;
import dev.architectury.registry.registries.RegistrySupplier;
import net.winepicfin.extrabiomes.ExtraBiomes;
import net.winepicfin.extrabiomes.block.ModBlocks;
import net.winepicfin.extrabiomes.entity.ModEntities;
import net.winepicfin.extrabiomes.entity.custom.projectile.BaitProjectileEntity;
import net.winepicfin.extrabiomes.item.custom.BaitItem;
import net.winepicfin.extrabiomes.item.custom.DiamondRazorFeatherItem;
import net.winepicfin.extrabiomes.item.custom.JellyfishJamBottleItem;
import net.winepicfin.extrabiomes.item.custom.JellyfishingNetItem;
import net.winepicfin.extrabiomes.item.custom.NetheriteRazorFeatherItem;
import net.winepicfin.extrabiomes.item.custom.PebbleItem;
import net.winepicfin.extrabiomes.item.custom.RazorFeatherItem;
import net.winepicfin.extrabiomes.item.custom.WormItem;
import net.winepicfin.extrabiomes.item.custom.ModBoatItem;

import java.util.List;
import net.winepicfin.extrabiomes.platform.ExtraBiomesExpectPlatform;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ExtraBiomes.MOD_ID, Registry.ITEM_REGISTRY);

    public static Item.Properties itemProperties() {
        return new Item.Properties().tab(ModCreativeModeTabs.EXTRABIOMES_TAB);
    }

    public  static final RegistrySupplier<Item> PEBBLE = ITEMS.register("pebble",()-> new PebbleItem(itemProperties()));
    public  static final RegistrySupplier<Item> MOSSY_PEBBLE = ITEMS.register("mossy_pebble",()-> new PebbleItem(itemProperties()));
    public static final RegistrySupplier<Item> BUCKET_OF_GOO = ITEMS.register("bucket_of_goo",()-> ExtraBiomesExpectPlatform.createBucketOfGooItem(itemProperties().craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final RegistrySupplier<Item> RAZOR_FEATHER = ITEMS.register("razor_feather",()-> new RazorFeatherItem(itemProperties()));
    public static final RegistrySupplier<Item> DIAMOND_RAZOR_FEATHER = ITEMS.register("diamond_razor_feather",()-> new DiamondRazorFeatherItem(itemProperties()));
    public static final RegistrySupplier<Item> NETHERITE_RAZOR_FEATHER = ITEMS.register("netherite_razor_feather",()-> new NetheriteRazorFeatherItem(itemProperties().fireResistant()));
    // durability(), not stacksTo() - a picked-back-up bait needs to carry its remaining health as a
    // damage bar (see BaitProjectileEntity.interact()), and vanilla items can't be both damageable
    // and stackable, so this now stacks to 1 like any other durability item.
    public static final RegistrySupplier<Item> BAIT = ITEMS.register("bait",()-> new BaitItem(itemProperties().durability(BaitProjectileEntity.MAX_HEALTH)));
    public static final RegistrySupplier<Item> FROGS_LEGS = ITEMS.register("frogs_legs",()-> new Item(itemProperties().food(ModFoods.FROGS_LEGS)));
    public static final RegistrySupplier<Item> COOKED_FROGS_LEGS = ITEMS.register("cooked_frogs_legs",()-> new Item(itemProperties().food(ModFoods.COOKED_FROGS_LEGS)));
    public static final RegistrySupplier<Item> PIRANHA = ITEMS.register("piranha",()-> new Item(itemProperties().food(ModFoods.PIRANHA)));
    public static final RegistrySupplier<Item> COOKED_PIRANHA = ITEMS.register("cooked_piranha",()-> new Item(itemProperties().food(ModFoods.COOKED_PIRANHA)));
    public static final RegistrySupplier<Item> WORM = ITEMS.register("worm",()-> new WormItem(itemProperties()));
    public static final RegistrySupplier<Item> JELLYFISH_JAM_BOTTLE = ITEMS.register("jellyfish_jam_bottle",()-> new JellyfishJamBottleItem(itemProperties().food(ModFoods.JELLYFISH_JAM).stacksTo(16).craftRemainder(Items.GLASS_BOTTLE)));
    public static final RegistrySupplier<Item> JELLYFISHING_NET_EMPTY = ITEMS.register("jellyfishing_net_empty",()-> new Item(itemProperties().stacksTo(1)));
    public static final RegistrySupplier<Item> JELLYFISHING_NET_FULL = ITEMS.register("jellyfishing_net_full",()-> new JellyfishingNetItem(itemProperties().stacksTo(1)));
    public static final RegistrySupplier<Item> FROG_HELMET = ITEMS.register("frog_helmet",()-> ExtraBiomesExpectPlatform.createFrogHelmetItem(ModItemMaterials.FROG, EquipmentSlot.HEAD, itemProperties().durability(325)));
    public static final RegistrySupplier<Item> MYSTIC_SIGN = ITEMS.register("mystic_sign",()-> new SignItem(itemProperties().stacksTo(16), ModBlocks.MYSTIC_SIGN.get(),ModBlocks.MYSTIC_WALL_SIGN.get()));
    public static final RegistrySupplier<Item> PALM_SIGN = ITEMS.register("palm_sign",()-> new SignItem(itemProperties().stacksTo(16), ModBlocks.PALM_SIGN.get(),ModBlocks.PALM_WALL_SIGN.get()));
    public static final RegistrySupplier<Item> SKY_SIGN = ITEMS.register("sky_sign",()-> new SignItem(itemProperties().stacksTo(16), ModBlocks.SKY_SIGN.get(),ModBlocks.SKY_WALL_SIGN.get()));
    public static final RegistrySupplier<Item> GILDED_SKY_SIGN = ITEMS.register("gilded_sky_sign",()-> new SignItem(itemProperties().stacksTo(16), ModBlocks.GILDED_SKY_SIGN.get(),ModBlocks.GILDED_SKY_WALL_SIGN.get()));
    public static final RegistrySupplier<Item> LARCH_SIGN = ITEMS.register("larch_sign",()-> new SignItem(itemProperties().stacksTo(16), ModBlocks.LARCH_SIGN.get(),ModBlocks.LARCH_WALL_SIGN.get()));

    public static final RegistrySupplier<Item> MYSTIC_BOAT = ITEMS.register("mystic_boat",()-> new ModBoatItem(ModEntities.MYSTIC_BOAT, itemProperties().stacksTo(1)));
    public static final RegistrySupplier<Item> MYSTIC_CHEST_BOAT = ITEMS.register("mystic_chest_boat",()-> new ModBoatItem(ModEntities.MYSTIC_CHEST_BOAT, itemProperties().stacksTo(1)));
    public static final RegistrySupplier<Item> PALM_BOAT = ITEMS.register("palm_boat",()-> new ModBoatItem(ModEntities.PALM_BOAT, itemProperties().stacksTo(1)));
    public static final RegistrySupplier<Item> PALM_CHEST_BOAT = ITEMS.register("palm_chest_boat",()-> new ModBoatItem(ModEntities.PALM_CHEST_BOAT, itemProperties().stacksTo(1)));
    public static final RegistrySupplier<Item> SKY_BOAT = ITEMS.register("sky_boat",()-> new ModBoatItem(ModEntities.SKY_BOAT, itemProperties().stacksTo(1)));
    public static final RegistrySupplier<Item> SKY_CHEST_BOAT = ITEMS.register("sky_chest_boat",()-> new ModBoatItem(ModEntities.SKY_CHEST_BOAT, itemProperties().stacksTo(1)));
    public static final RegistrySupplier<Item> GILDED_SKY_BOAT = ITEMS.register("gilded_sky_boat",()-> new ModBoatItem(ModEntities.GILDED_SKY_BOAT, itemProperties().stacksTo(1)));
    public static final RegistrySupplier<Item> GILDED_SKY_CHEST_BOAT = ITEMS.register("gilded_sky_chest_boat",()-> new ModBoatItem(ModEntities.GILDED_SKY_CHEST_BOAT, itemProperties().stacksTo(1)));
    public static final RegistrySupplier<Item> LARCH_BOAT = ITEMS.register("larch_boat",()-> new ModBoatItem(ModEntities.LARCH_BOAT, itemProperties().stacksTo(1)));
    public static final RegistrySupplier<Item> LARCH_CHEST_BOAT = ITEMS.register("larch_chest_boat",()-> new ModBoatItem(ModEntities.LARCH_CHEST_BOAT, itemProperties().stacksTo(1)));

    // Item id (path) is "<wood>_boat" - matching this mod's other wood items - but the pre-staged
    // art (ported from the Bedrock module) is named "boat_<wood>", so ModItemModelProvider's
    // boatItem() datagen helper takes the texture stem explicitly rather than deriving it.
    public static final List<RegistrySupplier<Item>> BOAT_ITEMS = List.of(MYSTIC_BOAT, PALM_BOAT, SKY_BOAT, GILDED_SKY_BOAT, LARCH_BOAT);
    public static final List<RegistrySupplier<Item>> CHEST_BOAT_ITEMS = List.of(MYSTIC_CHEST_BOAT, PALM_CHEST_BOAT, SKY_CHEST_BOAT, GILDED_SKY_CHEST_BOAT, LARCH_CHEST_BOAT);

    public record BoatModelEntry(RegistrySupplier<Item> item, String texture) {
    }

    public static final List<BoatModelEntry> BOAT_MODEL_ENTRIES = List.of(
            new BoatModelEntry(MYSTIC_BOAT, "boat_mystic"),
            new BoatModelEntry(MYSTIC_CHEST_BOAT, "boat_mystic_chest"),
            new BoatModelEntry(PALM_BOAT, "boat_palm"),
            new BoatModelEntry(PALM_CHEST_BOAT, "boat_palm_chest"),
            new BoatModelEntry(SKY_BOAT, "boat_sky"),
            new BoatModelEntry(SKY_CHEST_BOAT, "boat_sky_chest"),
            new BoatModelEntry(GILDED_SKY_BOAT, "boat_gilded_sky"),
            new BoatModelEntry(GILDED_SKY_CHEST_BOAT, "boat_gilded_sky_chest"),
            new BoatModelEntry(LARCH_BOAT, "boat_larch"),
            new BoatModelEntry(LARCH_CHEST_BOAT, "boat_larch_chest")
    );
    // Colors match the Bedrock addon's spawn_egg base_color/overlay_color exactly (see the entity
    // .entity.json files under ExtraBiomes - Bedrock/packs/RP/entity/) so the egg tint is consistent
    // across both editions.
    public static final RegistrySupplier<Item> PUCKOO_SPAWN_EGG= ITEMS.register("puckoo_spawn_egg",()->ExtraBiomesExpectPlatform.createSpawnEggItem(ModEntities.PUCKOO,0xffffff, 0xea7630,itemProperties()));
    public static final RegistrySupplier<Item> WORM_SPAWN_EGG = ITEMS.register("worm_spawn_egg",()->ExtraBiomesExpectPlatform.createSpawnEggItem(ModEntities.WORM,0xff81d9, 0xff4343,itemProperties()));
    public static final RegistrySupplier<Item> TREEFROG_SPAWN_EGG = ITEMS.register("treefrog_spawn_egg",()->ExtraBiomesExpectPlatform.createSpawnEggItem(ModEntities.TREEFROG,0x329b17, 0x034722,itemProperties()));
    public static final RegistrySupplier<Item> HOPPLESHROOM_SPAWN_EGG = ITEMS.register("hoppleshroom_spawn_egg",()->ExtraBiomesExpectPlatform.createSpawnEggItem(ModEntities.HOPPLESHROOM,0x9b1717, 0xfdd8d8,itemProperties()));
    public static final RegistrySupplier<Item> GIANT_TORTOISE_SPAWN_EGG = ITEMS.register("giant_tortoise_spawn_egg",()->ExtraBiomesExpectPlatform.createSpawnEggItem(ModEntities.GIANT_TORTOISE,0x364710, 0xa66643,itemProperties()));
    public static final RegistrySupplier<Item> JELLYFISH_SPAWN_EGG = ITEMS.register("jellyfish_spawn_egg",()->ExtraBiomesExpectPlatform.createSpawnEggItem(ModEntities.JELLYFISH,0x932a9e, 0xdc7ce6,itemProperties()));
    public static final RegistrySupplier<Item> PIRANHA_SPAWN_EGG = ITEMS.register("piranha_spawn_egg",()->ExtraBiomesExpectPlatform.createSpawnEggItem(ModEntities.PIRANHA,0x444444, 0x251515,itemProperties()));
    public static final RegistrySupplier<Item> HARPY_SPAWN_EGG = ITEMS.register("harpy_spawn_egg",()->ExtraBiomesExpectPlatform.createSpawnEggItem(ModEntities.HARPY,0x2319af, 0xe9c600,itemProperties()));


    public static void register() {
        ITEMS.register();
    }
}
