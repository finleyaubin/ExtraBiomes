# Step 3: Bump common → forge → fabric (parallelizable once step 2 is committed)

- **common**: fix 1.x→1.y Mojang-mapping deltas. Verify: `:common:compileJava` then `:common:test`.
  Use `javap` against the target version's merged Minecraft jar
  (`.gradle/loom-cache/minecraftMaven/net/minecraft/minecraft-merged-*/`) as ground truth for any
  renamed/reshaped symbol rather than guessing from memory.
- **Known per-MC-version mapping gotchas** (check these explicitly, they don't always show up as
  compile errors):
  - **1.20.5+**: `ResourceLocation(String, String)` constructor is private —
    `ResourceLocation.fromNamespaceAndPath(ns, path)` / `.withDefaultNamespace(path)` instead.
  - **1.21+**: the datapack folder reorg renamed several data folders from plural to singular —
    `structures/`→`structure/`, `loot_tables/`→`loot_table/`, `advancements/`→`advancement/`,
    `recipes/`→`recipe/`, and **`tags/blocks/`→`tags/block/` (also `tags/items/`, `tags/fluids/`,
    `tags/entity_types/`, `tags/game_events/`, each losing their trailing `s`)**. The tags one is
    the most dangerous of the batch: a stale-path block/item tag doesn't error or warn at all — it
    just resolves as an *empty* tag at runtime, so any feature that gates placement on a custom tag
    (e.g. a `VegetationPatchConfiguration`'s `replaceable` tag) silently finds zero valid
    positions and places nothing, with no exception, no gametest failure, no CI signal — only
    visible by actually reading generated world data. This is **silent**: it doesn't fail compile,
    only shows up later as a gametest "Missing test structure" crash, a stale-generated-data test
    failure, or (for tags) a real in-game feature just not appearing. Rename any hand-authored
    resources under `common/src/main/resources/data/<modid>/` (and any `data/minecraft/tags/...`
    tag-extension files) to match (generated output under `src/generated/resources/` regenerates
    correctly on its own via `runData` — delete the whole `src/generated/resources/` dir once after
    the version bump so a stale mixed old+new-folder state doesn't linger from before this fix),
    and grep source/test code for hardcoded references to the old plural path. Confirm the correct
    modern folder name for a given registry by checking the target version's own merged Minecraft
    jar (`unzip -l ... | grep data/minecraft/tags/`) rather than assuming the same rename pattern
    applies to every registry.
  - If a reported bug is "a decoration/vegetation feature that depends on a custom block/item tag
    stopped generating" after a 1.21+ bump, suspect this tags-folder rename first — it's cheap to
    grep for (`find . -path '*/tags/blocks/*' -o -path '*/tags/items/*' -o -path '*/tags/entity_types/*'`)
    and explains a whole class of "silently missing content" bugs that are otherwise hard to
    diagnose without reading raw generated world data (see "Diagnosing a live worldgen regression"
    below).
  - **1.21+**: enchantments became a data-driven registry — loot functions/conditions that used to
    take a bare multiplier now take a `HolderLookup.Provider` too, and some were renamed
    (`LootingEnchantFunction`→`EnchantedCountIncreaseFunction`,
    `LootItemRandomChanceWithLootingCondition`→`LootItemRandomChanceWithEnchantedBonusCondition`).
    If a Bedrock-parity test compares against generated loot JSON, it needs the same id renames
    (and a reshape: Bedrock's flat `chance`/`looting_multiplier` maps to Java's
    `unenchanted_chance`/`enchanted_chance{base, per_level_above_first}` via `base = chance +
    multiplier`, `per_level_above_first = multiplier`).
  - **1.21.4+**: Minecraft added a required item-model indirection layer (snapshot 24w45a) — an
    item no longer resolves its rendered model directly from `models/item/<id>.json` by convention.
    It now needs an explicit `assets/<ns>/items/<id>.json` "client item" file pointing at that
    model (`{"model": {"type": "minecraft:model", "model": "<ns>:item/<id>"}}` for the simple case;
    check a vanilla item's own `items/*.json` in the merged jar for the shape of anything fancier —
    spawn eggs need a `tints` array on the model reference, trimmed armor needs a
    `minecraft:select` node keyed on `minecraft:trim_material` instead of the old model-file
    `overrides` array, which the new resolver no longer reads at all). There's no fallback deriving
    one from the old `models/item/` path — every item silently renders with **no model at all**
    (not even a purple/black missing-model placeholder) if this file is missing, with zero signal
    at datagen time; the only tell is a runtime `[ModelManager] No model loaded for default item ID
    <x> of <x>` warning per item, easy to miss in a wall of boot log. If a custom datagen provider
    (`ModBlockStateProvider`/`ModItemModelProvider` or equivalent) writes item models by hand rather
    than through vanilla's own `ItemModelOutput`-based generator classes, it needs an explicit
    second write for this file alongside the existing `models/item/*.json` one — same root cause,
    same fix, as [neoforged/NeoForge#1742](https://github.com/neoforged/NeoForge/issues/1742).
  - **NeoForge 21.4+, if `GatherDataEvent` fires as separate `.Client`/`.Server` events** (rather
    than one event with `includeClient()`/`includeServer()` booleans — check which shape the
    current NeoForge line uses before assuming): if both halves' Loom run configs point their
    `--output` at the same shared directory (e.g. `common/src/generated/resources`), each half's
    own `DataGenerator`/`HashCache` only knows about the providers *it* registered, and on
    completion deletes anything in that directory its own cache doesn't recognize as "stale" —
    including the *other* half's already-written files. Confirmed empirically: running the server
    half after the client half reports `removed stale: <N>`, deleting every asset the client half
    had just written; the reverse order deletes every `data/` file instead. Whichever half runs
    second always wins and silently wipes the other. Fix: route each half's `--output` to its own
    private temp directory (each keeping its own independent cache), then merge both into the real
    shared directory afterward with a `Sync` task (`Sync`, not `Copy`, so content actually removed
    from this mod's own datagen output between runs still gets cleaned up in the merged result).
- **forge**: the geckolib+mclib jar-in-jar merge (root build.gradle's `mergeJarInJarDependency`) is
  automatic — bumping `geckolib_version` is enough, nothing to hand-regenerate; resolve/gate
  Create+Registrate. Verify: `:forge:compileJava`.
- **fabric**: confirm GeckoLib-fabric resolves; re-check the sponge-mixin force. Verify:
  `:fabric:compileJava`.
- **`fabric/src/main/resources/fabric.mod.json`**: bump the **hardcoded, non-templated**
  `"depends":{"minecraft":"..."}` field — every other field in this file is templated from
  `gradle.properties`, this one is not, and it's easy to miss. `grep '"minecraft"'` to confirm.
- **`forge/src/main/resources/META-INF/accesstransformer.cfg`** (and NeoForge's equivalent under
  `neoforge/src/main/resources/META-INF/`): re-verify every entry against the new MC version's
  mapping data — a stale/wrong entry fails silently at AT-apply/runtime, not compile. Verify:
  `:forge:compileJava` **and** `:forge:runData` (boots FML fully, surfaces AT-apply problems
  compile alone won't) — same for `:neoforge:compileJava`/`:neoforge:runData`. **NeoForge 21.1
  (MC 1.21.1) changed AT syntax to take official Mojang names directly instead of SRG ids**
  (`public net.minecraft.client.model.WolfModel head` instead of `... f_104107_ # head`) — confirm
  which syntax the current NeoForge line expects by decompiling its own bundled AT file out of the
  userdev jar rather than assuming the old SRG format still applies.
- **Fabric mixins** (`extrabiomes.mixins.json` + `fabric/.../mixin/*`): confirm each
  `@Accessor`/`@Shadow` target still matches vanilla signatures. Verify: `:fabric:compileJava`
  then a smoke boot of `:fabric:runGameTestServer`, watching for `MixinApplicatorStandard` errors.
- **If `fabric/build.gradle`'s `fabricApi.configureDataGeneration { client = true }` is set**
  (needed from 1.21.4 on, since block/item model generation moved into a client-only package — see
  the items/*.json gotcha above) **do not also wire `runClient`/`runServer` to
  `dependsOn "runDatagen"`** in the same file, even though that dependency looks like the obvious
  fix for stale shared-generated-resources content between loaders (the same problem the NeoForge
  merge fix above solves). With `client = true`, Loom's generated datagen run config `.inherit()`s
  the exact same `client` `RunConfigSettings` object `runClient` itself uses — both launches then
  go through Architectury Transformer's single **project-scoped** handoff file
  (`fabric/.gradle/architectury/.main_class`) that tells `TransformerRuntime.main()` which real
  entrypoint to reflectively invoke after prepping the dev classpath. Chaining `runDatagen` into
  `runClient`'s own task graph runs both launches through that one file within a single Gradle
  invocation, and leaves it self-referencing `TransformerRuntime` instead of the real entrypoint
  (confirmed via `jstack` and by inspecting the file's contents mid-hang) — `TransformerRuntime.
  main()` then recursively invokes itself, redoing its full classpath-transform prep every level,
  until the JVM OOMs. Symptom: `./gradlew :fabric:runClient` (or `:fabric:runServer`) hangs pegging
  a CPU core, printing `[Architectury Transformer] Listening at .../common/build/devlibs/*.jar`
  over and over (same jar path every time) before eventually crashing with either
  `OutOfMemoryError: ... failed reallocation of scalar replaced objects` or a
  `java.lang.instrument ASSERTION FAILED` from the instrumentation agent. If you hit this, don't
  keep retrying the same command hoping it clears on its own (it doesn't, cache-clean or not — it's
  a code-level self-recursion bug, not stale state) — `pkill -9 -f
  dev.architectury.transformer.TransformerRuntime` to stop burning CPU, remove the
  `dependsOn "runDatagen"` wiring, and instead run `:fabric:runDatagen` standalone (fast, ~10s) any
  time you need fresh generated content before testing renders, rather than chaining it
  automatically. NeoForge's equivalent `runData`→`runClient` chain is unaffected — its
  `dataClient`/`dataServer` are separate userdev-launched JVMs with no shared handoff state.

See [step 0.6](../0.6-subagent-orchestration/README.md) for how to parallelize forge and fabric
across two subagents once `common` is green and committed.

## Diagnosing a live worldgen regression (e.g. "X no longer generates" from playtest feedback)

Gametests are not sufficient evidence that world generation actually works — they run against a
small, isolated test structure, and every one of them can pass while real, organically-generated
chunks are silently missing content (this happened for real during the 1.21.1 bump: existing
`BiomeModifierApplicationGameTests` all passed, but a tag-folder rename had silently zeroed out
two `VegetationPatchFeature`-based decorations in actual generated chunks). When a user reports
"a feature stopped generating" after a bump, don't trust a passing gametest suite to rule it out —
read real generated world data instead:

1. **Don't try to drive a live server boot for this.** Booting `runGameTestServer`/`runClient` and
   scripting interaction with it (fifos, waiting on log lines, forcing chunk generation via a
   custom debug gametest) is slow, flaky in this environment (NeoForge's gametest auto-run timing
   is inconsistent boot-to-boot for reasons unrelated to your bug), and easy to get stuck retrying
   for a long time without producing evidence — if you notice yourself re-booting the same server
   more than once or twice without a result, stop and switch to reading saved world files directly
   instead of debugging the boot.
2. **Read the user's actual playtest world**, not a synthetic one — it's already sitting on disk.
   Find the most-recently-played save (`<loader>/run/saves/*/level.dat`'s `LastPlayed` field, or
   `<loader>/run/saves/*/region/*.mca` mtimes) and confirm its `LastPlayed` timestamp is after this
   bump's changes were built, not a stale pre-bump save that would never retroactively regenerate.
3. Parse the save's `.mca` region files directly with a small Python script (`pip install
   anvil-parser2` into a scratch venv — `nbtlib` alone isn't enough, it doesn't decode the
   paletted-container chunk format). Two things matter:
   - **Only trust chunks at `Status: minecraft:full`** (read via `chunk.data.get('Status')`) — a
     chunk the player hasn't actually visited up close sits at an earlier status (e.g.
     `minecraft:biomes`) where features/decoration never ran, and will look "empty" for reasons
     that have nothing to do with your bug. Scan across all chunks in all region files first
     (`chunk.get_biome(...)` at a sample point) to find `full`-status chunks matching the biome you
     care about, then only inspect those.
   - Dump the block palette for the Y-range that actually matters (e.g. strictly underground, well
     below the biome's surface height, to avoid conflating surface-generated blocks like surface
     trees with the underground feature you're checking) via `chunk.get_block(x, y, z)` across the
     16×16 column, tallied with a `Counter`. Compare against a chunk of a biome/loader/version you
     believe *is* working, or against the feature's own known target blocks (read the feature's
     Java source for exactly which blocks it places, don't guess).
4. This is fast (seconds per chunk, no JVM boot) and gives unambiguous ground truth — real placed
   blocks in a real player world, not a test's self-report. It's also the right tool for narrowing
   down *which* specific feature/mechanism is broken when a bug report bundles multiple symptoms:
   compare an affected chunk against an unaffected one (e.g. in the 1.21.1 case, mesa ore turned
   out to still work fine — checking a real generated mesa chunk ruled that symptom out early and
   kept the investigation focused on the two features that actually shared a root cause).

Next: [step 4 — Milestone-A gate](../4-milestone-a-gate/README.md).
