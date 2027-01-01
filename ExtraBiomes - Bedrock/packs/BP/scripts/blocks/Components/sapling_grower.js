import { shadeLarchLeavesInBox } from "../larch_leaf_shade.js";

const LARCH_STRUCTURE_SIZE = { x: 5, y: 20, z: 5 };
// Printed by tools/build_tropical_island_bedrock.py: each template's corner relative to its trunk.
const COCONUT_PALM_OFFSETS = [[-1, -3], [0, -5], [0, -2], [-2, -4], [-1, -2]];

function growCoconutPalm(block, dimension) {
  const variant = Math.floor(Math.random() * COCONUT_PALM_OFFSETS.length);
  const [x, z] = COCONUT_PALM_OFFSETS[variant];
  dimension.runCommand(`structure load extrabiomes:tropical_island/coconut_palm_${variant + 1} ${block.location.x + x} ${block.location.y} ${block.location.z + z}`);
}

//if the player is holding bone meal, it has a chance to grow a large sapling structure of that type with the base replacing where the sapling was
/** @type {import("@minecraft/server").BlockCustomComponent} */
export const SaplingGrowComponent = {
  onPlayerInteract(event) {
    const { block, player, dimension } = event;
    const item = player?.getComponent("minecraft:equippable")?.getEquipment("Mainhand");

    if (!item) return;

    function gettypeFromId(blockId) {
      const [, rest] = blockId.split(':');
      const [type] = rest.split('_');
      return type;
    }
    const type = gettypeFromId(block.type.id)

    // Check if the player is holding bone meal
    if (item.typeId === "minecraft:bone_meal") {


        dimension.spawnParticle("minecraft:crop_growth_emitter", block.center());
        dimension.playSound("item.bone_meal.use", block.center());
        item.amount--; // decrement stack
      // 75% chance to just consume bone meal with particles
      if (Math.random() < 0.75) {
        return;
      }

      // 25% chance: to also grow a tree
      switch (type) {
        case "palm":
          if (Math.random() < 0.5) {
            growCoconutPalm(block, dimension);
            break;
          }
          const weight=Math.random()
          if(weight<0.15){
            dimension.runCommand(`structure load extrabiomes:palm_tree_1 ${block.location.x - 5} ${block.location.y} ${block.location.z - 2}`);
          }
          else if(weight>=0.15&& weight <0.35){
            dimension.runCommand(`structure load extrabiomes:palm_tree_2 ${block.location.x - 1} ${block.location.y} ${block.location.z - 1}`);
          }
          else if(weight>=0.35&& weight <0.60){
            dimension.runCommand(`structure load extrabiomes:palm_tree_3 ${block.location.x - 4} ${block.location.y} ${block.location.z - 5}`);
          }
          else{
            dimension.runCommand(`structure load extrabiomes:palm_tree_4 ${block.location.x - 6} ${block.location.y} ${block.location.z - 4}`);
          }
          break;

        case "larch": {
          const variant = Math.floor(Math.random() * 4) + 1;
          const origin = { x: block.location.x - 2, y: block.location.y, z: block.location.z - 2 };
          dimension.runCommand(`structure load extrabiomes:larch_forest/larch_${variant} ${origin.x} ${origin.y} ${origin.z}`);
          shadeLarchLeavesInBox(dimension, origin, { x: origin.x + LARCH_STRUCTURE_SIZE.x - 1, y: origin.y + LARCH_STRUCTURE_SIZE.y - 1, z: origin.z + LARCH_STRUCTURE_SIZE.z - 1 });
          break;
        }

        case "sky":
          dimension.runCommand(`structure load extrabiomes:sky_tree ${block.location.x - 2} ${block.location.y} ${block.location.z - 2}`);
          break;

        case "mystic":
          dimension.runCommand(`structure load extrabiomes:mystic_tree ${block.location.x - 4} ${block.location.y} ${block.location.z - 4}`);
          break;
      }
      item.amount--;
    }
  }
};