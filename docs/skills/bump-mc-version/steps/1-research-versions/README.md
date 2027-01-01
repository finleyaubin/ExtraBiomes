# Step 1: Research real version numbers — never guess

Wrong-but-plausible pins are the expensive failure mode: they resolve and often compile, then fail
subtly at runtime. Cite a URL + exact value for each, before editing anything:

- `forge_version` + `forge_version_range`/`loader_version_range` (files.minecraftforge.net) — the
  major number can change between MC versions. **Look this up even when Forge itself is excluded
  from `enabled_platforms`**: `common/build.gradle` has an ungated `compileOnly
  "net.minecraftforge:forge:${minecraft_version}-${forge_version}:universal"` (currently for
  `IForgeShearable`) that's a plain Forge-maven artifact, unrelated to whether Architectury API has
  a Forge build — leaving `forge_version` stale here fails `:common:compileJava` with a "could not
  find" error that looks unrelated to the real cause. Confirm this dependency still exists in
  `common/build.gradle` before skipping this lookup.
- `mapping_version` (official channel) — confirm official Mojang mappings are published.
- `architectury_api_version` for the target MC version (maven.architectury.dev).
- `architectury_loom_version`/`architectury_plugin_version` — check whether the currently-pinned
  line even supports the target MC version and (if adding NeoForge) exposes a `neoForge()` DSL
  method. If not, this becomes a **Gradle major-version bump** (see
  [step 5](../5-gradle-major-bump/README.md)) — a bigger, riskier task; surface that to the user
  rather than silently forcing it.
- `neoforge_version` (maven.neoforged.net/releases/net/neoforged/neoforge/), if targeting a
  NeoForge-supported MC version.
- `fabric_loader_version`/`fabric_api_version` (maven.fabricmc.net).
- GeckoLib builds per loader (Cloudsmith `geckolib3/geckolib`) — confirm whether a native
  `geckolib-neoforge-<mc>` artifact exists yet. Either way, root build.gradle's
  `mergeJarInJarDependency` auto-merges GeckoLib's bundled mclib jar-in-jar at configure time
  (reads it straight from GeckoLib's own `META-INF/jarjar/metadata.json`) — no manual regeneration
  needed on a version bump, just confirm `:forge:compileJava`/`:neoforge:compileJava` still resolve.
- TerraBlender builds per loader + Modrinth file IDs.
- Create + Registrate availability per loader — optional/`compileOnly`, droppable per-loader
  without blocking on it (comment out with a dated note, don't delete the compat code).
- Whether `fabric/build.gradle`'s `sponge-mixin` force still applies against the new
  `fabric_loader_version`.

See [step 0.6](../0.6-subagent-orchestration/README.md) for how to fan this research out across
parallel subagents.

Next: [step 2 — apply the version table](../2-apply-versions/README.md).
