# Wiki generator

Builds the wiki from the mod's own files. Python 3, no dependencies. Renders read Minecraft's block models from the client jar in the Gradle cache, so the mod needs to have been built once.

```sh
python3 docs/wiki/generator/extract.py                  # mod files -> build/data.json
python3 docs/wiki/generator/render_github.py --local    # preview: open build/github/Home.md in your editor
python3 docs/wiki/generator/render_github.py            # links in GitHub Wiki format, for publishing
```

## How it fits together

- `generator/extract.py` reads the mod's files into `build/data.json`.
- `generator/sections/*.py` each build one part of the wiki (biomes, structures, blocks, items, mobs, recipes, changelog). A section returns pages with a `parent`, and `render_github.py` builds the hierarchy, sidebar, breadcrumbs and link check from that.
- `content/` holds everything handwritten or curated: biome and mob descriptions, the home page, block page configs (`content/groups/`), and which structures to render and which side is the front (`content/structures.json`).
- The build also writes `build/viewer/`, the interactive 3D mob viewer (variant pickers, piranha size slider). A GitHub wiki can't run JavaScript, so this is published separately: its contents are the `gh-pages` branch, served by GitHub Pages, and the mob pages link to it.
- `build/` is generated and gitignored. Structure renders are cached in `build/structure-cache/` and mob and boat renders (drawn from Java model classes, see `generator/mob_models.py`) in `build/mob-cache/`; the first build takes a while, later ones are quick. Set `WIKI_SKIP_STRUCTURES=1` to skip both.

## Notes

- Features that generate from code are rendered from examples in `content/examples/`, grown by the game itself on small test plots (`TreeExampleGameTests` and `FeatureExampleScenes`). After changing how one generates, regrow them (about a minute), from `ExtraBiomes - Java/`: `EXTRABIOMES_EXAMPLES_OUT="$PWD/../wiki/content/examples" ./gradlew :fabric:runGameTestServer`

- Beta content is marked automatically: anything not named in `en_us.json` at the newest `Java-vX.Y.Z` tag. Needs git tags to be fetched.
- Spawns come from the biome JSON plus `ModBiomeModifiers.java` (NeoForge) and `MobSpawnWeightTuning.java`.
- To support another target (wiki.gg, GitHub Pages), add another `render_<target>.py`.
