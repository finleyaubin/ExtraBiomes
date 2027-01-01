//Imoport block components
import { system } from "@minecraft/server";
import { MushroomGrowComponent } from "./blocks/Components/mushroom_grower.js";
import { XpRewardComponent } from "./blocks/Components/xp_reward.js";
import { MushroomLootComponent } from "./blocks/Components/mushroom_loot.js";
import { PebbleUpdaterComponent } from "./blocks/Components/pebble_updater.js";
import { StripperComponent } from "./blocks/Components/stripper.js";
import { SlabberComponent } from "./blocks/Components/slabber.js";
import { LeafLootComponent } from "./blocks/Components/leaf_loot.js";
import { SaplingGrowComponent } from "./blocks/Components/sapling_grower.js";
import { ShelfComponent } from "./blocks/Components/shelf.js";
import { OpenComponent } from "./blocks/Components/open.js";
import { fence } from "./blocks/Components/fence_place.js";
import { wall } from "./blocks/Components/wall_place.js";
import { DoorCloseComponent, DoorOnPlace, DoorOpenComponent, ResetTop, ResetBottom } from "./blocks/Components/door.js";

//Import item components
import { JellyfishReleaseComponent } from "./items/jellyfish_release.js";
import { DrinkJellyfishJamComponent } from "./items/drink_jellyfish_jam.js";
import "./items/bait.js";

//Runs Scripts
import "./blocks/dense_cloud_effect.js";
import "./blocks/dense_cloud_farm.js";
import "./blocks/worldgen_block_updates.js";
import "./blocks/larch_leaf_shade.js";
import "./blocks/stairs.js"
import { LeafDecay } from "./blocks/leaf_decay.js";
import "./entities/worm.js";
import "./entities/witch_hats.js";

system.beforeEvents.startup.subscribe(({ blockComponentRegistry, itemComponentRegistry }) => {
  //Registers block components
  blockComponentRegistry.registerCustomComponent("extrabiomes:mushroom_grow",MushroomGrowComponent);
  blockComponentRegistry.registerCustomComponent("extrabiomes:xp_reward_component",XpRewardComponent);
  blockComponentRegistry.registerCustomComponent("extrabiomes:mushroom_loot",MushroomLootComponent);
  blockComponentRegistry.registerCustomComponent("extrabiomes:pebbleUpdater",PebbleUpdaterComponent);
  blockComponentRegistry.registerCustomComponent("extrabiomes:stripper_component",StripperComponent);
  blockComponentRegistry.registerCustomComponent("extrabiomes:slabber_component",SlabberComponent);
  blockComponentRegistry.registerCustomComponent("extrabiomes:leaf_loot",LeafLootComponent);
  blockComponentRegistry.registerCustomComponent("extrabiomes:leaf_decay",LeafDecay);
  blockComponentRegistry.registerCustomComponent("extrabiomes:sapling_grower",SaplingGrowComponent);
  blockComponentRegistry.registerCustomComponent("extrabiomes:open",OpenComponent);
  blockComponentRegistry.registerCustomComponent("extrabiomes:shelf",ShelfComponent);
  blockComponentRegistry.registerCustomComponent("extrabiomes:fence",fence);
  blockComponentRegistry.registerCustomComponent("extrabiomes:wall",wall);
  blockComponentRegistry.registerCustomComponent("extrabiomes:door_place",DoorOnPlace);
  blockComponentRegistry.registerCustomComponent("extrabiomes:door_close",DoorCloseComponent);
  blockComponentRegistry.registerCustomComponent("extrabiomes:door_open",DoorOpenComponent);
  blockComponentRegistry.registerCustomComponent("extrabiomes:reset_top",ResetTop);
  blockComponentRegistry.registerCustomComponent("extrabiomes:reset_bottom",ResetBottom);

  //Registers item components
  itemComponentRegistry.registerCustomComponent("extrabiomes:jellyfish_release",JellyfishReleaseComponent);
  itemComponentRegistry.registerCustomComponent("extrabiomes:drink_jellyfish_jam",DrinkJellyfishJamComponent);
});