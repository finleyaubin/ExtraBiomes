# ExtraBiomes for Java Edition v3.20.0 Beta 3
This beta adds Minecraft 26.4 support and also adds lots of improved functionality with other mods in areas that were previously lacking. ExtraBiomes' biomes, ores, sand and food now describe themselves in more shared convention tags that other mods read, so mobs, structures, machines and recipes from other mods treat them like the vanilla equivalents without needing any special support for ExtraBiomes.

# Changes

## Minecraft 26.4
ExtraBiomes now runs on Minecraft 26.4, on Fabric and NeoForge, and puts 26.4's new icy blocks and mob to use. These additions are for 26.4 only.

### Taiga Spikes and Shattered Taiga Spikes (26.4 only)
<img width="100%" alt="2026-12-13_18 58 34" src="https://github.com/user-attachments/assets/1ce0cf15-c12b-454d-a843-823cfbdff046" />

- ice crystals are scattered across the ground.
- icicles between 1 and 5 blocks tall now generate on the surface.
- Icicles now hang from overhangs.

### Glacier (26.4 only)
<img width="100%" alt="shattered Taiga spikes with icicles and Ice Crystals on the ground" src="https://github.com/user-attachments/assets/c46bae75-b8fd-4ab8-b4ba-e01ec7ab2c07" />

- The glacier's caves now have clusters of icicles and ice crystals.
- The frostbite now spawns in the Glacier, both on the surface and in its caves.

## Mod Compatibility
### Biome Tags
All biomes are now listed with more biome tags like:
- **Climate:** hot, cold, temperate, wet and dry
- **Plants:** dense or sparse vegetation, coniferous and jungle trees
- **Terrain:** desert, sandy, plains, snowy, icy, plateau, lush
- **Mood:** magical, rare, spooky, dead, aquatic, floral

Mods that spawn mobs, or place structures/features based on these tags can now do so in the biomes added by ExtraBiomes.
an example is this road runner from alex's mobs spawning natually in the grand oasis:
<img width="100%" alt="A road runner in a grand oasis" src="https://github.com/user-attachments/assets/8749d70e-24e1-492d-b225-d136821d1ae6" />

### Block Tags
<img width="50%" alt="Recipes using black sand via the sands tag" src="https://github.com/user-attachments/assets/86a052cb-1f44-457a-986f-a6f19f7fb70c" />

- The Nether ores now count as the matching coal, copper, diamond, emerald, iron, lapis and redstone ores, and as ores found in netherrack, so other mods' machines and recipes accept them.
- Black sand is now a "#sand", and the black sandstone blocks, slabs and stairs are now "#sandstone", so they work in other mods sand and sandstone recipes as shown above.
- when used with stable (the backend for create aeronautics), dense cloud blocks will now all be treated as lighter than air and will float 

### Food
<img width="50%" alt="Farmers delight recipes using raw piranha " src="https://github.com/user-attachments/assets/a8616479-6199-43c9-b5a4-b2937d7a5c1b" />

- Frog's legs and piranha (raw and cooked) are now tagged as raw/cooked meat and raw/cooked fish, so cooking mods and food mods treat them as such.
- Piranha (raw and cooked) now also count as fish. Piranha and frog's legs (raw and cooked) now count as food for wolves and as animal food. Raw piranha is also a safe raw fish, since it has no bad effects.

### Mob variants
<img width="100%" alt="cold mobs spawned in a larch forest" src="https://github.com/user-attachments/assets/a68cf957-9931-4ff9-a4b3-06b951afba50" />

- Cows, pigs and chickens can now spawn with their cold coat in the cold ExtraBiomes biomes (Glacier, the Taiga Spikes, Larch Forest and Volcanic Moss Tundra) and with their warm coat in the hot ones (the deserts, Grand Oasis, Charred Forest and the ocean and island biomes). The jungle and mesa biomes already got warm coats, so the Cold Mesas and Deep Dark Green have a mix of cold and warm.
- rabbits now spawn in Desert Bryce, and the zombie nautilus gets its coral look in the warm ocean biomes.
- Wolves in the ExtraBiomes taiga biomes now get their own coats instead of all being the default pale wolf: chestnut wolves in the Taiga Spikes, ashen wolves in the Shattered Taiga Spikes and snowy wolves in the Larch Forest.

## Fixes
- ExtraBiomes wooden fences are tagged as wooden fences again, so they connect to vanilla wooden fences.
