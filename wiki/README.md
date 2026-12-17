# Wiki generator

Builds the wiki from the mod's own files. Python 3, no dependencies.

```sh
python3 wiki/generator/extract.py                  # mod files -> build/data.json
python3 wiki/generator/render_github.py --local    # preview: open build/github/Home.md in your editor
python3 wiki/generator/render_github.py            # links in GitHub Wiki format, for publishing
```

## How it fits together

- `generator/extract.py` reads the mod's files into `build/data.json`.
- `generator/sections/*.py` each build one part of the wiki (biomes, structures, blocks, items, mobs, recipes, changelog). A section returns pages with a `parent`, and `render_github.py` builds the hierarchy, sidebar, breadcrumbs and link check from that.
- `content/` holds everything handwritten or curated: biome and mob descriptions, the home page, block page configs (`content/groups/`), and which structures to render and which side is the front (`content/structures.json`).
- `build/` is generated and gitignored. Structure renders are cached in `build/structure-cache/`; the first build takes a while, later ones are quick. Set `WIKI_SKIP_STRUCTURES=1` to skip them.

## Notes

- Beta content is marked automatically: anything not named in `en_us.json` at the newest `Java-vX.Y.Z` tag. Needs git tags to be fetched.
- Spawns come from the biome JSON plus `ModBiomeModifiers.java` (NeoForge) and `MobSpawnWeightTuning.java`.
- To support another target (wiki.gg, GitHub Pages), add another `render_<target>.py`.
