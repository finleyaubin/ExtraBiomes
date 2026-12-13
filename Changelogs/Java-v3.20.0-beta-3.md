# ExtraBiomes for Java Edition v3.20.0 Beta 3
This beta adds Minecraft 26.4 support and is all about playing nicely with other mods. ExtraBiomes' biomes, ores, sand and food now describe themselves in the shared "convention" tags that other mods read, so mobs, structures, machines and recipes from other mods treat them like the vanilla equivalents without needing any special support for ExtraBiomes.

# Changes

## Minecraft 26.4
ExtraBiomes now runs on Minecraft 26.4, on Fabric and NeoForge, and puts 26.4's new icy blocks and mob to use. These additions are for 26.4 only, and show up in newly generated chunks.

### Taiga Spikes and Shattered Taiga Spikes
- Single ice crystals are scattered across the ground, including on grass.
- Now and then an icicle stands on the ground, between 1 and 5 blocks tall.
- Icicles hang from packed ice overhangs.

### Glacier
- The glacier's caves now have large ice formations, clusters of icicles and ice crystals.
- The frostbite now spawns in the Glacier, both on the surface and in its caves.

### You will also need
On 26.4 you will need TerraBlender 26.3.0.0.10, GeckoLib 5.6 (currently an alpha) and Architectury API 23.1.2, plus Fabric API if you use Fabric.

## Mod Compatibility
### Biomes
All 27 ExtraBiomes biomes are now listed in the shared biome tags used by other mods, for example:
- **Climate:** hot, cold, temperate, wet and dry
- **Plants:** dense or sparse vegetation, coniferous and jungle trees
- **Terrain:** desert, sandy, plains, snowy, icy, plateau, lush
- **Mood:** magical, rare, spooky, dead, aquatic, floral

Mods that spawn mobs, place structures or change gameplay by biome type (for example season, temperature and creature mods) can now find the right ExtraBiomes biomes on their own.

### Ores, sand and sandstone
- The Nether ores now count as the matching coal, copper, diamond, emerald, iron, lapis and redstone ores, and as ores found in netherrack, so other mods' machines and recipes accept them.
- Black sand is now a "sand", and the black sandstone blocks, slabs and stairs are now "sandstone", so they work in other mods' sand and sandstone recipes.

### Food
- Frog's legs and piranha (raw and cooked) are now tagged as raw/cooked meat and raw/cooked fish, so cooking mods and food mods treat them as such.
- Piranha (raw and cooked) now also count as fish. Piranha and frog's legs (raw and cooked) now count as food for wolves and as animal food. Raw piranha is also a safe raw fish, since it has no bad effects.

### Mob variants
- Cows, pigs and chickens can now spawn with their cold coat in the cold ExtraBiomes biomes (Glacier, the Taiga Spikes, Larch Forest and Volcanic Moss Tundra) and with their warm coat in the hot ones (the deserts, Grand Oasis, Charred Forest and the ocean and island biomes). The jungle and mesa biomes already got warm coats, so the Cold Mesas and Deep Dark Green have a mix of cold and warm.
- Gold rabbits now spawn in Desert Bryce, and the zombie nautilus gets its coral look in the warm ocean biomes.
- Wolves in the ExtraBiomes taiga biomes now get their own coats instead of all being the default pale wolf: chestnut wolves in the Taiga Spikes, ashen wolves in the Shattered Taiga Spikes and snowy wolves in the Larch Forest.

## Fixes
- ExtraBiomes wooden fences are tagged as wooden fences again, so they connect to vanilla wooden fences.

## Notes
- The mod compatibility changes are tags other mods read; they change nothing in ExtraBiomes itself apart from the mob coats.
- Create and Farmer's Delight recipes (sawing, cutting board) aren't included yet because neither mod has a 26.4 release.
