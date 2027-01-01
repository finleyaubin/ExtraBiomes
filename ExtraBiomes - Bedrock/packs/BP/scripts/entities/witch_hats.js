import { world, system } from "@minecraft/server";

const HAT_WEARERS = ["giant_tortoise", "harpy", "hoppleshroom", "jellyfish", "piranha", "puckoo", "treefrog", "worm"]
  .map((name) => `extrabiomes:${name}`);

// Months count from zero: 24 October to 2 November.
function isAroundHalloween(date) {
  const month = date.getMonth();
  const day = date.getDate();
  return (month === 9 && day >= 24) || (month === 10 && day <= 2);
}

// Set on every load, not just in season, so hats come off again afterwards.
function dressForTheSeason(entity) {
  if (HAT_WEARERS.includes(entity.typeId)) {
    entity.setProperty("extrabiomes:witch_hat", isAroundHalloween(new Date()));
  }
}

world.afterEvents.entitySpawn.subscribe(({ entity }) => dressForTheSeason(entity));
world.afterEvents.entityLoad.subscribe(({ entity }) => dressForTheSeason(entity));
// Mobs already loaded before the script started raise neither event.
system.run(() => {
  for (const id of ["overworld", "nether", "the_end"]) {
    world.getDimension(id).getEntities().forEach(dressForTheSeason);
  }
});
