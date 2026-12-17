# Wiki generator

Builds the wiki from the mod's own files. Python 3, no dependencies.

```sh
python3 wiki/generator/extract.py                  # mod files -> build/data.json
python3 wiki/generator/render_github.py --local    # preview: open build/github/Home.md in your editor
python3 wiki/generator/render_github.py            # links in GitHub Wiki format, for publishing
```

- **Descriptions and screenshots** are handwritten: edit `content/biomes/<biome_id>.md`. Keep it to plain Markdown.
- **Everything else** is generated. Don't edit `build/`; it's gitignored and wiped on each run.
- Spawns come from the biome JSON plus `ModBiomeModifiers.java` (NeoForge) and `MobSpawnWeightTuning.java`.
  The extractor exits with an error if it finds a modifier it can't parse.
- To support another target (wiki.gg, GitHub Pages), add a `render_<target>.py` that reads `build/data.json`.

- **Block pages** (Mushrooms etc.) are defined by a small config in `content/groups/`: a title, an intro, and a regex matching block ids.
- **Beta content** is kept off the wiki by `content/unreleased.txt`.
