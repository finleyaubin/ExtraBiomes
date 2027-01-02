# Step 6: Adding a NeoForge module (once step 4 is green and committed)

See `../../SKILL.md`'s "Reference source checkouts" section if you need to trace behavior in a
dependency (TerraBlender, GeckoLib, Architectury API, ...) rather than guessing from memory — clone
lives at `/home/fin/Projects/Ref/<library>`, `git switch` it to the branch/tag matching this bump's
target MC version first.

Copy `forge/` as the template. Confirm first whether the target MC version is still
**obfuscated** (early NeoForge versions are — check for an explicit Loom error mentioning
`loom-no-remap` vs regular `dev.architectury.loom` if unsure) — that decides which Loom plugin and
which dependency-configuration prefix (`modApi`/`modImplementation` vs plain `api`/
`implementation`) apply.

Known, verified gotchas (all hit and fixed during the 1.20.2 port — check these first before
re-deriving from scratch):

- **`neoForge()` DSL / dependency configuration won't register** unless
  `neoforge/gradle.properties` sets the literal Gradle property `loom.platform=neoforge` — this is
  *in addition to*, not instead of, the `architectury { neoForge() }` build.gradle call.
- **Missing repo**: `net.neoforged:neoforge:...` needs `maven.neoforged.net/releases/` in the
  *project* `repositories {}` block (root `build.gradle`) — separate from
  `settings.gradle`'s `pluginManagement.repositories`, which is a different list.
- **AT registration is explicit** on NeoForge (unlike Forge's automatic pickup):
  `loom { neoForge { accessTransformer(file("src/main/resources/META-INF/accesstransformer.cfg")) } }`.
  If specific members *still* stay private after this (confirmed via a real build showing new AT
  processing activity but no actual widening) — don't burn more time chasing it; fall back to
  targeted reflection (`Field`/`Method.setAccessible(true)`, `sun.misc.Unsafe` for a `final` field
  write) at the 2-3 call sites, with a comment noting it's a workaround, not a fix.
- **`data { clientData(); ... }` fails** with `Could not find Forge run template with name
  'dataClient'` on 1.20.2-era NeoForge — its userdev `config.json` only has one `data` template at
  this point (not split client/server yet). Use `data()` instead. (Check
  `unzip -p <neoforge-userdev.jar> config.json | python3 -m json.tool` to see what templates and
  `props` actually exist for a given NeoForge version before guessing DSL method names —
  `RunConfigSettings` only exposes `client()`/`server()`/`data()`/`clientData()`/`serverData()`;
  anything else needs `forgeTemplate("<name>")`.)
- **`/test` command silently unregistered** (`Unknown or incomplete command` on `/test list` too,
  not just a bad test name) — NeoForge's `GameTestHooks` gates registration on its own system
  properties, not Forge's: needs `-Dneoforge.enabledGameTestNamespaces=<mod_id>` and
  `-Dneoforge.enableGameTest=true` as `vmArgs` on the `gameTestServer` run block (Forge only needs
  the namespaces one). Any app code checking `System.getProperty("forge.enabledGameTestNamespaces")`
  (e.g. a datagen/gametest exit watchdog ported from forge/) needs the same rename.
  **Do NOT also add `-Dneoforge.gameTestServer=true`** even though it looks like the natural third
  flag to complete the set — it makes NeoForge's patched `net.minecraft.server.Main` branch into
  vanilla's `GameTestServer.create(...)`, whose `WorldDataSupplier` unconditionally bakes the test
  world from `WorldPresets.FLAT` (single-biome `FixedBiomeSource` overworld, not the normal
  `MultiNoiseBiomeSource`) — silently breaks any mod (e.g. TerraBlender) that gates overworld biome
  injection on `instanceof MultiNoiseBiomeSource`, with no exception logged. See
  [step 7](../7-gametest-verification/README.md) for the driving mechanics this implies once that
  flag is dropped.
- **`NeoForge.EVENT_BUS.register(this)`** in the mod's main class throws
  `IllegalArgumentException` if that class has zero instance `@SubscribeEvent` methods — Forge's
  bus tolerates this, NeoForge's doesn't. If forge/'s equivalent call is dead code (check for
  `@SubscribeEvent` on instance methods of that exact class), just delete it for neoforge/.
- **`Item#toString()` isn't a reliable resource-path source** — it happens to work by coincidence
  on Forge, but NeoForge threw a `ResourceLocationException` for one datagen call site that built a
  path via string-concatenating an `Item` directly. Use the registry object's own id
  (`RegistrySupplier<Item>#getId()`, not `.get().toString()`) wherever a path is being built from a
  registered object.
- **NeoForge does not auto-run/auto-exit its GameTestServer** once `-Dneoforge.gameTestServer=true`
  is correctly left off (see the flag gotcha above and [step 7](../7-gametest-verification/README.md)
  for why that flag can't be used) — with it dropped you get a normal `DedicatedServer`, which
  behaves like Forge's driving model (fifo, `test runall` + `stop`, watch for the summary line), not
  Fabric's bare `timeout N ./gradlew :neoforge:runGameTestServer`. Don't assume the auto-exit
  behavior without checking — it doesn't have Forge 48.x's two specific framework bugs, but it's
  not Fabric-like either.
- Verified rename table (package/class level, from real javap/jar inspection — re-verify per MC
  version rather than trusting this list blindly, but it's a fast starting point):
  `net.minecraftforge.*` → `net.neoforged.*`, `ForgeConfigSpec` → `ModConfigSpec`,
  `RegistryObject<T>` → `DeferredHolder<T,T>` (two type params), `ForgeFlowingFluid` →
  `BaseFlowingFluid`, `ForgeBiomeModifiers`/`ForgeRegistries` → `BiomeModifiers`/
  `NeoForgeRegistries`, `ForgeSpawnEggItem` → `DeferredSpawnEggItem` (no public
  `fromEntityType()` equivalent — drop that specific regression check rather than guessing a
  replacement), `IClientFluidTypeExtensions`/`IClientItemExtensions` package moves,
  `GameTestDontPrefix`/`@GameTestDontPrefix` → `PrefixGameTestTemplate`/
  `@PrefixGameTestTemplate(false)`, vanilla `RecipeProvider`'s constructor needs
  `(PackOutput, CompletableFuture<HolderLookup.Provider>)` (Forge's convenience single-arg
  constructor doesn't exist on NeoForge — thread `lookupProvider` through from the datagen event).

Dispatch this whole step as its own subagent — see
[step 0.6](../0.6-subagent-orchestration/README.md) for the handoff details (hand it this entire
gotcha list plus [step 7](../7-gametest-verification/README.md)'s NeoForge mechanics verbatim).

Next: [step 7 — GameTest verification](../7-gametest-verification/README.md).
