# ExtraBiomes for Java Edition v3.20.0 Beta 3
This beta is all about playing nicely with other mods. ExtraBiomes' biomes, ores, sand and food now describe themselves in the shared "convention" tags that other mods read, so mobs, structures, machines and recipes from other mods treat them like the vanilla equivalents without needing any special support for ExtraBiomes.

# Changes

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
- Cows, pigs and chickens can now spawn with their cold coat in the cold ExtraBiomes biomes (Glacier, the Cold Mesas, the Taiga Spikes, Larch Forest and Volcanic Moss Tundra) and with their warm coat in the hot ones (the deserts, Grand Oasis, Charred Forest and the ocean and island biomes). The jungle and mesa biomes already got warm coats.
- Gold rabbits now spawn in the three desert biomes, and the zombie nautilus gets its coral look in the warm ocean biomes.
- Wolves in the ExtraBiomes taiga biomes now get their own coats instead of all being the default pale wolf: chestnut wolves in the Taiga Spikes, ashen wolves in the Shattered Taiga Spikes and snowy wolves in the Larch Forest.

## Fixes
- ExtraBiomes wooden fences are tagged as wooden fences again, so they connect to vanilla wooden fences.

## Notes
- No gameplay changes in ExtraBiomes itself: these are tags other mods read.
- Create and Farmer's Delight recipes (sawing, cutting board) aren't included yet because neither mod has a 26.4 release.
