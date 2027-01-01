# ExtraBiomes for Java Edition v3.20.0
The second big release of ExtraBiomes for Java Edition! It brings a brand new Larch Forest biome with its own wood set, four desert temples, shelves for ExtraBiomes' wood types, a reworked Desert Bryce and Future Desert, Minecraft 26.4 support, much better compatibility with other mods, Welsh translations and a lot of bug fixes :)

## Supported versions and Requirements
- Minecraft 1.20.1, 1.20.2, 1.20.4, 1.20.6, 1.21.1, 1.21.3, 1.21.4, 1.21.5, 1.21.8, 1.21.10, 1.21.11, 26.1.2, 26.2, 26.3, 26.4 or 26.4.1.
- Fabric (every version), NeoForge (1.20.2 and up) or Forge (1.20.1 and 1.20.2).
- Required mods: [TerraBlender](https://modrinth.com/mod/terrablender), [Architectury API](https://modrinth.com/mod/architectury-api) and [GeckoLib](https://modrinth.com/mod/geckolib), plus [Fabric API](https://modrinth.com/mod/fabric-api) on Fabric.

# Changes

## World Generation
### Larch Forest
<img width="100%" alt="Larch Forest" src="https://github.com/user-attachments/assets/4f81362d-56f7-42a0-a5ca-6d918fa20420" />

- New biome: the **Larch Forest**. It generates in the frozen TerraBlender region, on the same cold climate as vanilla Groves, but without being frozen.
- Larch trees have their own custom shape: a pointed spire on top, branches that widen as you go down, and drooping tips. There are tall and young variants too.
- Larch leaves change colour depending on where they are. The biome's temperature decides whether they're gold or green, and their position in the world picks the exact shade, so a forest blends from one colour into the other.
- The forest mixes larches with spruce and pine, opens up into meadow clearings, and is scattered with young conifers, dry grass, mossy rocks, snow patches and patches of podzol and coarse dirt.
- Features you'd find left behind by a glacier: big erratic boulders and meltwater erosion.

### Desert Bryce
<img width="100%" alt="Desert Bryce" src="https://github.com/user-attachments/assets/6e75e1ad-5828-4bab-a946-150c39155acd" />

- Desert Bryce has been reworked. The pillars are now smooth sandstone with occasional bands of sandstone, dripstone and white terracotta, a sand cap on top, and they're taller.
- The biome now has the vanilla desert mobs, desert music and a dusty fog.
- The ground has patches of packed mud and exposed sandstone, and pointed dripstone spikes grow out of the packed mud.

### The Future Desert
<img width="100%" alt="The circuit board design on the floor of the Future Desert" src="https://github.com/user-attachments/assets/11223dd3-8997-4a0b-8913-a66fb9fa315e" />

- The Future Desert now has a circuit board design on the surface.
- Each board has chips sitting above the ground and traces embedded in the surface.
- The chips have deepslate housings and quartz pins which sit on copper pads, as well as centres filled randomly with: redstone, gold, honey, glowstone, sea lantern or slime blocks.
- Each circuit has two or three chips joined by bundles of copper traces.
- Loose traces end in copper or sea lantern pads.
- Future trees are slightly more common, no longer generate in water, and are no longer embedded one block in the ground.
- White concrete replaces white concrete powder at or below water level, which stops block updates from turning huge amounts of powder into concrete.

### Taiga Spikes and Shattered Taiga Spikes (26.4 only)
<img width="100%" alt="Shattered Taiga Spikes with icicles and ice crystals on the ground" src="https://github.com/user-attachments/assets/1ce0cf15-c12b-454d-a843-823cfbdff046" />

- Ice crystals are scattered across the ground.
- Icicles between 1 and 5 blocks tall now generate on the surface.
- Icicles now hang from overhangs.

### Glacier (26.4 only)
<img width="100%" alt="A Glacier cave with icicles and ice crystals" src="https://github.com/user-attachments/assets/c46bae75-b8fd-4ab8-b4ba-e01ec7ab2c07" />

- The glacier's caves now have clusters of icicles and ice crystals.
- The frostbite now spawns in the Glacier, both on the surface and in its caves.

### Fungle Jungle
<img width="100%" alt="Hoppleshrooms in a Fungle Jungle" src="https://github.com/user-attachments/assets/1183bcbf-1e92-4cc3-8c74-92e85858339e" />

- Fungle Jungles now have patches of mycelium with mushrooms on the surface. ([#571](https://github.com/finleyaubin/ExtraBiomes/issues/571))
- Hoppleshrooms are now the most common animal in Fungle Jungles.
- To match mushroom islands not spawning monsters, Giant Tortoises are now the only monster that spawns in the Fungle Jungle, and no more than a couple at a time.

### Biome Placement
Biome sizes and placement have been rebalanced. These changes only show up in newly generated chunks.

- Rivers now flow through ExtraBiomes biomes instead of being painted over. Moorlands is the exception, so it stays vast.
- Fixed some biomes generating as blocky, chunk shaped patches when contested with some vanilla biomes, most noticeably Jellyfish Fields and Moorlands, as shown here:

<img width="100%" alt="Patchy Jellyfish Fields before the fix" src="https://github.com/user-attachments/assets/f8968977-e59f-470f-b6d0-25c23c433ec6" />

- Fixed Lush Mesa and Mystic Forest barely generating, both are now much more common.
- Glacier, The Netherlands, Tropical Island and Deep Dark Forest are about a quarter smaller.
- Several biomes are bigger or easier to find, including Desert Bryce, Cold Mesa Bryce, Lush Mesa Bryce, Jungle Pillars, Shattered Swamp, Taiga Spikes, Fungle Jungle, Charred Forest, the Future Desert, Moorlands and Jellyfish Fields.
- Grand Oasis, The Netherlands Mutated and Jungle Marsh are slightly smaller.

## New Structures
4 new desert temples have been added. Each temple chest has the normal desert pyramid loot, plus 1-3 extra picks from that temple's own list. Suspicious sand also has each temple's themed finds.

### Volcanic Moss Tundra temple
<img width="100%" alt="The Volcanic Moss Tundra temple" src="https://github.com/user-attachments/assets/d89b432f-4e2d-4917-b81f-e28501427d54" />

- A black sandstone and moss structure with a moss carpet on the floor inside.
- Extra chest loot: blackstone, obsidian, flint, coal, magma cream, blaze powder, fire charges, moss blocks, pebbles, mossy pebbles, and rarely netherite scrap.

### Desert Bryce temple
<img width="100%" alt="The Desert Bryce temple" src="https://github.com/user-attachments/assets/5e96d710-0b3a-4993-b621-9a269adce460" />

- 4 towers as opposed to vanilla's 2, and covered in dripstone spikes.
- Extra chest loot: pointed dripstone, dripstone blocks, packed mud, mud bricks, clay balls, bricks, raw copper, amethyst shards, and Archer, Miner and Prize pottery sherds.

### Grand Oasis temple
<img width="100%" alt="The Grand Oasis temple" src="https://github.com/user-attachments/assets/fde6b914-ce63-4ed8-8359-86c3fe0a6aa0" />

- Made of red sandstone, with a water pool at the back.
- Extra chest loot: palm saplings, melon seeds, sugar cane, cactus, lily pads, sea pickles, pufferfish, lapis lazuli, nautilus shells, and rarely a Heart of the Sea.

### Future Desert temple
<img width="100%" alt="The Future Desert temple" src="https://github.com/user-attachments/assets/0c5d120c-84ec-4dcb-9421-c8631486a003" />

- A quartz and light grey vibe, lit with sea lanterns.
- Extra chest loot: redstone dust, repeaters, comparators, nether quartz, glowstone dust, copper ingots, iron nuggets, amethyst shards, clocks, spyglasses, Bottles o' Enchanting, ender pearls, and rarely netherite scrap.

## Vanilla Structure Placement
More vanilla structures can now generate in ExtraBiomes biomes:

<img width="100%" alt="Vanilla structures in ExtraBiomes biomes" src="https://github.com/user-attachments/assets/d9c32f29-4e44-4efc-a0ef-60741abb37e6" />

- **Trial Chambers:** every ExtraBiomes biome except Deep Dark Forest and Deep Dark Green.
- **Ancient Cities:** Deep Dark Green.
- **Swamp Huts:** Shattered Swamp and Mystic Forest.
- **Jungle Temples:** Jungle Marsh, Jungle Pillars and Fungle Jungle.
- **Igloos:** Taiga Spikes, Shattered Taiga Spikes and Glacier.
- **Warm Ocean Ruins:** Jellyfish Fields and Tropical Island.
- **Pillager Outposts:** Moorlands and Larch Forest.
- **Abandoned Camps:** Larch Forest (taiga style) and Shattered Swamp (swamp style).
- **Trail Ruins:** Larch Forest, as well as Deep Dark Forest which already had them.
- **Plains Villages:** The Netherlands and The Netherlands Mutated.
- **Strongholds:** Volcanic Moss Tundra, which was missing them before.

## Blocks
### Larch Wood
<img width="100%" alt="Larch wood set" src="https://github.com/user-attachments/assets/81343f3b-f3a7-4434-83ef-a3242b644f40" />

- A full new wood set for larch: logs, wood, stripped logs and wood, planks, stairs, slabs, fences, gates, doors, trapdoors, buttons, pressure plates, signs, hanging signs, boats, chest boats, a shelf, and larch leaves and saplings so you can grow your own.

<img width="50%" alt="Larch leaves" src="https://github.com/user-attachments/assets/d0944548-0b72-4893-8307-1b169f816c38" />

### Shelves
<img width="100%" alt="Shelves" src="https://github.com/user-attachments/assets/492dcf03-bcd9-41f8-870a-639d1bdf770c" />

- Added wooden shelves for Mystic, Sky, Palm and Gilded Sky wood. They work just like the vanilla shelves.

### Other
- Leaves and saplings can now be composted.
- Added crafting recipes for hanging signs. ([#566](https://github.com/finleyaubin/ExtraBiomes/issues/566))
- Gilded Sky logs and wood, including stripped ones, can now be crafted into Gilded Sky Planks. ([#567](https://github.com/finleyaubin/ExtraBiomes/issues/567))

## Textures
<img width="100%" alt="Updated sky textures" src="https://github.com/user-attachments/assets/91c04221-474a-4d05-bc35-f6a9d3931116" />

- Sky and Gilded Sky wood textures have more contrast so the grain stands out better.

<img width="100%" alt="All blocks with PBR on" src="https://github.com/user-attachments/assets/5d783b4a-d686-446d-b344-99206eeef1d3" />

- Improved normal and height maps (the textures shaders use to determine material and height) using a python script that asked an ollama vision model about each texture and generated a json mapping file, then generated the maps from those mappings (I also did some cleanup by hand).
- Entities now have these maps too.
- Gilded Sky gold now shines evenly without looking like a mirror.

## Mobs
### Treefrogs
- Treefrogs now swim properly with a breaststroke, surging forward each time they kick, instead of leaping off the surface of the water.
- Treefrogs can now hop out of water, rather than bobbing in place.
- The jump animation now plays at the same speed as on Bedrock.

### Jellyfish
- Jellyfish now have a 30 second cooldown after being milked, matching Bedrock.

### Worms
- Updated the worm breeding easter egg... I'll let you find out what it does ;)

### Mob variants
<img width="100%" alt="Cold mobs spawned in a Larch Forest" src="https://github.com/user-attachments/assets/a68cf957-9931-4ff9-a4b3-06b951afba50" />

- Cows, pigs and chickens can now spawn with their cold coat in the cold ExtraBiomes biomes (Glacier, the Taiga Spikes, Larch Forest and Volcanic Moss Tundra) and with their warm coat in the hot ones (the deserts, Grand Oasis, Charred Forest and the ocean and island biomes). The jungle and mesa biomes already got warm coats, so the Cold Mesas and Deep Dark Green have a mix of cold and warm.
- Rabbits now spawn in Desert Bryce, and the zombie nautilus gets its coral look in the warm ocean biomes.
- Wolves in the ExtraBiomes taiga biomes now get their own coats instead of all being the default pale wolf: chestnut wolves in the Taiga Spikes, ashen wolves in the Shattered Taiga Spikes and snowy wolves in the Larch Forest.

## Food
- Food stats now match the Bedrock version:
  - Frog's Legs and Cooked Frog's Legs are a bit more filling.
  - Piranha and Cooked Piranha restore more hunger.
  - Jellyfish Jam is now a filling drink, and it **cures** poison instead of giving it to you.

## Mod Compatibility
### Biome Tags
All biomes are now listed with more biome tags like:
- **Climate:** hot, cold, temperate, wet and dry
- **Plants:** dense or sparse vegetation, coniferous and jungle trees
- **Terrain:** desert, sandy, plains, snowy, icy, plateau, lush
- **Mood:** magical, rare, spooky, dead, aquatic, floral

Mods that spawn mobs, or place structures and features based on these tags can now do so in the biomes added by ExtraBiomes. For example, this road runner from Alex's Mobs spawning naturally in the Grand Oasis:

<img width="100%" alt="A road runner in a Grand Oasis" src="https://github.com/user-attachments/assets/8749d70e-24e1-492d-b225-d136821d1ae6" />

### Block Tags
<img width="50%" alt="Recipes using black sand via the sands tag" src="https://github.com/user-attachments/assets/86a052cb-1f44-457a-986f-a6f19f7fb70c" />

- The Nether ores now count as the matching coal, copper, diamond, emerald, iron, lapis and redstone ores, and as ores found in netherrack, so other mods' machines and recipes accept them.
- Black sand is now a "#sand", and the black sandstone blocks, slabs and stairs are now "#sandstone", so they work in other mods' sand and sandstone recipes as shown above.
- When used with Sable (the backend for Create Aeronautics), dense cloud blocks are all treated as lighter than air and will float.

### Food Tags
<img width="50%" alt="Farmer's Delight recipes using raw piranha" src="https://github.com/user-attachments/assets/a8616479-6199-43c9-b5a4-b2937d7a5c1b" />

- Frog's legs and piranha (raw and cooked) are now tagged as raw/cooked meat and raw/cooked fish, so cooking mods and food mods treat them as such.
- Piranha (raw and cooked) now also count as fish. Piranha and frog's legs (raw and cooked) now count as food for wolves and as animal food. Raw piranha is also a safe raw fish, since it has no bad effects.

## Languages
- Added Welsh language support 🏴󠁧󠁢󠁷󠁬󠁳󠁿!
- Every missing translation has been filled in. 211 block, item, biome and advancement names only existed in English, and they're now translated into all 26 other languages.
- Fixed the British English lang file's name, it was named `en_uk` rather than `en_gb`.
- Goo now has its name, and leaf names are capitalised like other blocks. ([#561](https://github.com/finleyaubin/ExtraBiomes/issues/561), [#568](https://github.com/finleyaubin/ExtraBiomes/issues/568))
- Removed unused entries from the language files. ([#569](https://github.com/finleyaubin/ExtraBiomes/issues/569))

## Fixes
### Mobs
- Tamed Puckoos can now be bred again with mossy pebbles. ([#564](https://github.com/finleyaubin/ExtraBiomes/issues/564))
- Riders now sit on the Puckoo's back instead of floating above it.
- Piranhas no longer heal to full health when the world is reloaded. ([#558](https://github.com/finleyaubin/ExtraBiomes/issues/558))
- Worm names are no longer case sensitive. ([#565](https://github.com/finleyaubin/ExtraBiomes/issues/565))
- Removed extra bat spawning in the Charred Forest. ([#570](https://github.com/finleyaubin/ExtraBiomes/issues/570))

### Items and blocks
- Placing a pebble in Creative no longer uses it up. ([#559](https://github.com/finleyaubin/ExtraBiomes/issues/559))
- Thrown mossy pebbles are now their own projectile instead of a regular pebble. ([#560](https://github.com/finleyaubin/ExtraBiomes/issues/560))
- The Frog Helmet now has its intended durability of 325, up from 55 (1.21.3 and up). ([#562](https://github.com/finleyaubin/ExtraBiomes/issues/562))
- The Frog Helmet now gives Water Breathing and Jump Boost when worn (1.21.4 and older, where it gave neither), and gives Jump Boost even if you already have Water Breathing. ([#563](https://github.com/finleyaubin/ExtraBiomes/issues/563))
- Fixed some stripped woods not burning. ([#556](https://github.com/finleyaubin/ExtraBiomes/issues/556))
- Fixed shelves not burning on NeoForge (1.21.10 and up). ([#557](https://github.com/finleyaubin/ExtraBiomes/issues/557))
- ExtraBiomes wooden fences are tagged as wooden fences again, so they connect to vanilla wooden fences.
- Fixed leaves not being quicker to break with a hoe on 1.21.4 and older.
- Fixed a bug in door generation that could make door textures appear inverted.
- Reduced the sky sapling's growth check area as it was way too large and made it hard to farm.

### World generation
- On 26.3, Moorlands tall grass wasn't generating, and structures weren't treating grass, podzol and mud as soil. Minecraft 26.3 changed what counts as dirt, and it's now fixed.
- Emerald ore now generates in The Netherlands. ([#573](https://github.com/finleyaubin/ExtraBiomes/issues/573))
- The largest stone pillar now generates again, and the other two appear more often. ([#574](https://github.com/finleyaubin/ExtraBiomes/issues/574))
- Grand Oasis bones generate again.
- Fixed stone pillars, Bryce pillars and underground jungle grass reaching too far during world generation, which logged errors.
- Fixed grass generating underwater at the edges of Lush Mesas, the floor there is now gravel.
- Fixed podzol, mud, coarse dirt and mycelium patches generating underwater in Moorlands and Fungle Jungle.
- Fixed Moorlands generating grass underground.

## Build tools and security
- Updated the mod loaders and library versions that ExtraBiomes is built against.
- **Gradle** updated to 9.9.4 (8.14.9 on 1.20.1), fixing several published [Gradle security advisories](https://github.com/gradle/gradle/security/advisories), including [CVE-2026-22865](https://github.com/gradle/gradle/security/advisories/GHSA-mqwm-5m85-gmcv) and [CVE-2026-22816](https://github.com/gradle/gradle/security/advisories/GHSA-w78c-w6vf-rw82) on 1.20.1. ([#497](https://github.com/finleyaubin/ExtraBiomes/issues/497))
- **Pillow** (used by our Python tools) now requires 13.0.0, fixing [CVE-2026-112902](https://osv.dev/vulnerability/PYSEC-2026-4363), [CVE-2026-128067](https://osv.dev/vulnerability/GHSA-xcvg-w56q-r89m), [CVE-2026-128066](https://github.com/python-pillow/Pillow/security/advisories/GHSA-wqgw-9xfh-qf2g) and [GHSA-78g4-xqwv-q3g8](https://github.com/python-pillow/Pillow/security/advisories/GHSA-78g4-xqwv-q3g8). ([#499](https://github.com/finleyaubin/ExtraBiomes/issues/499))
- **NeoForge** builds now use a patched version where one is available, for [GHSA-w776-qpv9-86xq](https://github.com/neoforged/NeoForge/security/advisories/GHSA-w776-qpv9-86xq), [GHSA-cpm9-qrxg-6x27](https://github.com/neoforged/NeoForge/security/advisories/GHSA-cpm9-qrxg-6x27) and [GHSA-xmvj-vxj4-4846](https://github.com/neoforged/NeoForge/security/advisories/GHSA-xmvj-vxj4-4846). No patched version is listed yet for 1.20.2, 1.21.10 or 26.4. ([#498](https://github.com/finleyaubin/ExtraBiomes/issues/498))

**Running a NeoForge server?** Updating ExtraBiomes doesn't update NeoForge, so make sure you update NeoForge itself to get these fixes.
