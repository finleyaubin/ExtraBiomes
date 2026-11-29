# ExtraBiomes for Java Edition v3.20.0 Beta 2
This beta introduces some new desert temple structures in the 4 desert like biomes, as well as a redesign of the future desert
and adding some more vanilla features into the biomes added by the mod

## New Structures
4 New desert temple structures have been added to ExtraBiomes as shown below:

Each temple chest has the normal desert pyramid loot, plus 1-3 extra picks from that temple's own list. Suspicious sand also has each temple's themed finds.

### Volcanic Moss Tundra temple
<img width="100%" alt="Volcanic Moss Tundra temple" src="https://github.com/user-attachments/assets/f823dd9f-f126-4aba-aa15-24f5406517ac" />


- The VMT gets a black sandstone and moss structure with a moss carpet on the floor inside.
- Extra chest loot: blackstone, obsidian, flint, coal, magma cream, blaze powder, fire charges, moss blocks, pebbles, mossy pebbles, and rarely netherite scrap.
  
### Desert Bryce temple 
<img width="100%" alt="Desert Bryce temple" src="https://github.com/user-attachments/assets/a61928ed-6d51-4deb-84a7-d3983164f908" />


- The Desert Bryce temple has 4 towers as opposed to vanilla's 2, and is covered in dripstone spikes.
- Extra chest loot: pointed dripstone, dripstone blocks, packed mud, mud bricks, clay balls, bricks, raw copper, amethyst shards, and Archer, Miner and Prize pottery sherds.

### Grand Oasis temple
<img width="100%" alt="Grand Oasis temple" src="https://github.com/user-attachments/assets/89fac9a3-b582-41e3-8474-d55926751e2b" />


- The grand oasis temple is made of red sandstone, on the inside is a water pool at the back.
- Extra chest loot: palm saplings, melon seeds, sugar cane, cactus, lily pads, sea pickles, pufferfish, lapis lazuli, nautilus shells, and rarely a Heart of the Sea.

### Future Desert temple
<img width="100%" alt="Future Desert temple" src="https://github.com/user-attachments/assets/c1d048d5-5159-4058-868b-e0cc2e61041c" />


- The future desert has a quartz and light grey vibe, lit with sea lanterns.
- Extra chest loot: redstone dust, repeaters, comparators, nether quartz, glowstone dust, copper ingots, iron nuggets, amethyst shards, clocks, spyglasses, Bottles o' Enchanting, ender pearls, and rarely netherite scrap.


## Vanilla Structure Placement 
More vanilla structures can now generate in ExtraBiomes biomes:
<img width="100%" alt="" src="https://github.com/user-attachments/assets/ab9110cb-caea-4266-82d6-2ed349661670" />

- **Trial Chambers:** every ExtraBiomes biome except Deep Dark Forest and Deep Dark Green.
- **Ancient Cities:** Deep Dark Green (this is a bug fix, but I hadn't caught it as the deep dark green often spawns next to the deep dark so ancient cities can spill into the deep dark green).
- **Swamp Huts:** Shattered Swamp and Mystic Forest.
- **Jungle Temples:** Jungle Marsh, Jungle Pillars and Fungle Jungle.
- **Igloos:** Taiga Spikes, Shattered Taiga Spikes and Glacier.
- **Warm Ocean Ruins:** Jellyfish Fields and Tropical Island.
- **Pillager Outposts:** Moorlands and Larch Forest.
- **Abandoned Camps:** Larch Forest (taiga style) and Shattered Swamp (swamp style).
- **Trail Ruins:** Larch Forest, as well as Deep Dark Forest which already had them.
- **Plains Villages:** The Netherlands and The Netherlands Mutated.
- **Strongholds:** Volcanic Moss Tundra, which was missing them before.

Windmills now keep clear of village spots, so the two don't overlap.

## Biomes
### The Future Desert
The Future Desert has had some improvements to try make it more interesting.
<img width="100%" alt="Future Desert Circuit Board" src="https://github.com/user-attachments/assets/dc2f8e2f-c9e6-431c-86a2-92b38b8056c1" />


**Circuit Board**
- The future desert now has a circuit board design on the surface.
- Each board has chips sitting above the ground and traces embedded in the surface.
- The chips have deepslate housings and quartz pins which sit on copper pads, as well as centres filled randomly with: redstone, gold, honey, glowstone, sea lantern or slime blocks.
- Each circuit has two or three chips joined by bundles of copper traces.
- Loose traces end in copper or sea lantern pads.

**Future Tree Structure**
- Fixed a bug where they would be embedded one block in the ground.
- Made them slightly more common, and they no longer generate in water.

**Terrain** 
- White concrete replaces white concrete powder at or below water level, this stops block updates to concrete powder blocks in water from causing huge conversions from powder to concrete.

## Blocks
- Leaves and saplings can now be composted.

## Textures
<img width="100%" alt="All blocks added by the mod with shaders" src="https://github.com/user-attachments/assets/80bdc6ab-e236-4059-ad84-fece110bf6f3" />


- Improved Normal and height maps (the textures that shaders will use to determine material and height properties) by using a python script that called an ollama vision model for each texture and generated a json mapping file, then used the mappings to programmatically generate height and normal maps (I also did some cleanup by hand)
- This also added support for entities too which were missing before.
- Gilded Sky gold now shines evenly without looking like a mirror.

## Fixes
- Reduced the sky saplings growth check area as it was way too large and made it hard to farm.
- Fixed leaves not being quicker to break with a hoe on 1.21.4 and older.
- Grand Oasis bones generate again.
- Fixed stone pillars, Bryce pillars and underground jungle grass reaching too far during world generation, which logged errors.
