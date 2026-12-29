Vanilla Minecraft textures used for recipe icons, copied from
https://github.com/YozakuraStudios/MCBVanillaResourcePack at commit d3107c994d7acb0a26d32f09d163356ae7fe3a45
and renamed to their Java ids. They belong to Mojang and aren't covered by this repo's licence.

If a new recipe uses a vanilla item that isn't here, the build will say which; add its texture as `<java_id>.png`.

`blocks/` holds the faces used to draw structures, as square `<java_id>_top.png` and `<java_id>_side.png`.
From the same pack; some are converted from TGA, cropped to their first animation frame, or assembled
(beds from the entity texture, potted plants from the flower and `flower_pot`). Leaves and `grass_block_top`
stay greyscale: `structures.py` tints them.

`chest_item.png` is the inventory icon from https://minecraft.wiki/w/Chest (the pack's chest.png is the entity texture).

`iron_chain.png` and `spectral_arrow.png` come from the Minecraft client jar, as the pack has no usable copy.
