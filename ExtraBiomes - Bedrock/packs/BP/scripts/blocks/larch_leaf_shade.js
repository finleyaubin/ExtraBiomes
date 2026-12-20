import { world, system, BlockVolume } from "@minecraft/server";
import { larchShadeIndexAt } from "./larch_leaf_noise.js";

const LARCH_LEAVES = "extrabiomes:larch_leaves";
const SHADE_STATE = "extrabiomes:shade";
const CHUNK_SIZE = 16;
const CHUNK_RADIUS = 2;
const SCAN_INTERVAL_TICKS = 40;
const BLOCKS_PER_TICK = 256;

const scannedChunks = new Set();

function applyShade(dimension, pos) {
  const block = dimension.getBlock(pos);
  if (block?.typeId !== LARCH_LEAVES) return;
  const shade = larchShadeIndexAt(pos);
  if (block.permutation.getState(SHADE_STATE) !== shade) block.setPermutation(block.permutation.withState(SHADE_STATE, shade));
}

function* shadeLeavesJob(dimension, from, to) {
  const volume = new BlockVolume(from, to);
  let checked = 0;
  for (const pos of dimension.getBlocks(volume, { includeTypes: [LARCH_LEAVES] }, true).getBlockLocationIterator()) {
    applyShade(dimension, pos);
    if (++checked % BLOCKS_PER_TICK === 0) yield;
  }
}

// Sapling growth loads a structure by command, so there is no per-block event; scan the known footprint once.
export function shadeLarchLeavesInBox(dimension, from, to) {
  system.runJob(shadeLeavesJob(dimension, from, to));
}

world.afterEvents.playerPlaceBlock.subscribe(({ block, dimension }) => {
  if (block.typeId === LARCH_LEAVES) applyShade(dimension, block.location);
});

// Bedrock has no hook for structure/feature placement, so worldgen trees are shaded the first time their chunk comes near a player.
function shadeNewChunksAroundPlayers() {
  for (const player of world.getAllPlayers()) {
    const dimension = player.dimension;
    const centerX = Math.floor(player.location.x / CHUNK_SIZE);
    const centerZ = Math.floor(player.location.z / CHUNK_SIZE);
    for (let chunkX = centerX - CHUNK_RADIUS; chunkX <= centerX + CHUNK_RADIUS; chunkX++) {
      for (let chunkZ = centerZ - CHUNK_RADIUS; chunkZ <= centerZ + CHUNK_RADIUS; chunkZ++) {
        const key = `${dimension.id}:${chunkX},${chunkZ}`;
        if (scannedChunks.has(key)) continue;
        scannedChunks.add(key);
        const minX = chunkX * CHUNK_SIZE;
        const minZ = chunkZ * CHUNK_SIZE;
        const { min, max } = dimension.heightRange;
        shadeLarchLeavesInBox(dimension, { x: minX, y: min, z: minZ }, { x: minX + CHUNK_SIZE - 1, y: max - 1, z: minZ + CHUNK_SIZE - 1 });
      }
    }
  }
}

system.runInterval(shadeNewChunksAroundPlayers, SCAN_INTERVAL_TICKS);
