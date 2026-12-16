import { world, system, GameMode } from "@minecraft/server";

// Custom block items can't be made compostable in JSON, so leaves and saplings are fed to the composter by hand here.
const COMPOSTABLES = new Set(
  ["larch", "mystic", "palm", "sky"].flatMap((wood) => [`extrabiomes:${wood}_leaves`, `extrabiomes:${wood}_sapling`])
);
const COMPOSTER = "minecraft:composter";
const FILL_STATE = "composter_fill_level";
const FULL_LEVEL = 7;
const READY_LEVEL = 8;
const COMPOST_CHANCE = 0.3;
const RIPEN_TICKS = 20;

function setFillLevel(block, level) {
  block.setPermutation(block.permutation.withState(FILL_STATE, level));
}

function consumeHeldItem(player) {
  if (player.getGameMode() === GameMode.Creative) return;
  const slot = player.getComponent("minecraft:inventory").container.getSlot(player.selectedSlotIndex);
  if (slot.amount > 1) slot.amount--;
  else slot.setItem(undefined);
}

function ripenLater(dimension, location) {
  system.runTimeout(() => {
    const block = dimension.getBlock(location);
    if (block?.typeId !== COMPOSTER || block.permutation.getState(FILL_STATE) !== FULL_LEVEL) return;
    setFillLevel(block, READY_LEVEL);
    dimension.playSound("block.composter.ready", block.center());
  }, RIPEN_TICKS);
}

function compost(player, location) {
  const dimension = player.dimension;
  const block = dimension.getBlock(location);
  if (block?.typeId !== COMPOSTER) return;
  const level = block.permutation.getState(FILL_STATE);
  if (level >= FULL_LEVEL) return;

  consumeHeldItem(player);
  // Like vanilla, the first item into an empty composter always adds a layer.
  if (level > 0 && Math.random() >= COMPOST_CHANCE) {
    dimension.playSound("block.composter.fill", block.center());
    return;
  }
  setFillLevel(block, level + 1);
  dimension.playSound("block.composter.fill_success", block.center());
  dimension.spawnParticle("minecraft:crop_growth_emitter", block.center());
  if (level + 1 === FULL_LEVEL) ripenLater(dimension, location);
}

world.beforeEvents.playerInteractWithBlock.subscribe((event) => {
  const { player, block, itemStack, isFirstEvent } = event;
  if (!COMPOSTABLES.has(itemStack?.typeId) || block.typeId !== COMPOSTER || player.isSneaking) return;
  if (block.permutation.getState(FILL_STATE) >= FULL_LEVEL) return;

  event.cancel = true;
  if (!isFirstEvent) return;
  const location = block.location;
  system.run(() => compost(player, location));
});
