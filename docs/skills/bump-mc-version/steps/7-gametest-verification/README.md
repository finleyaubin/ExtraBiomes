# Step 7: GameTest verification mechanics (per loader — don't assume they're the same)

- **Forge (48.x at least)**: `/test runall` is broken (silent failure, no exception logged) and
  `/test run <name>` crashes the *whole server* after a passing test (a beacon-placement NPE) — so
  only one test can complete per server boot. Drive with a fresh `runGameTestServer` boot per test
  via a named pipe (`mkfifo`), sending `test run <name>` then `stop`, reading that one test's own
  `<name>: passed`/`<name>: failed` log line, treating the post-pass crash as expected/harmless.
- **Fabric**: `-Dfabric-api.gametest=true` auto-runs every registered test on boot and the process
  exits on its own — just `timeout N ./gradlew :fabric:runGameTestServer`.
- **NeoForge**: do NOT set `-Dneoforge.gameTestServer=true` on the `gameTestServer` run — that flag
  makes NeoForge's patched `net.minecraft.server.Main` branch into vanilla's
  `GameTestServer.create(...)`, whose `WorldDataSupplier` unconditionally bakes the test world from
  `WorldPresets.FLAT`, giving the overworld a single-biome `FixedBiomeSource` instead of the normal
  `MultiNoiseBiomeSource` — confirmed by tracing `patches/net/minecraft/server/Main.java.patch` in
  `/home/fin/Projects/Ref/NeoForge` (branch matching this bump's `neoforge_version`). Any mod (e.g.
  TerraBlender) that gates its overworld biome injection on `instanceof MultiNoiseBiomeSource`
  silently no-ops for the whole run, with no exception logged — looks like an upstream bug in that
  mod until you trace it this far. Only `enabledGameTestNamespaces` + `-Dneoforge.enableGameTest=true`
  are actually required (per `GameTestHooks#isGametestEnabled()`/`#registerGametests()`); dropping
  `gameTestServer=true` gets a normal `DedicatedServer` (real `server.properties` world) with
  gametests still registered — but it then behaves like Forge, not Fabric: it does NOT auto-run or
  auto-exit, so drive it the same way as Forge above (fifo, `test runall` + `stop`, watch for the
  summary line) rather than a bare `timeout N ./gradlew :neoforge:runGameTestServer`.

Always pin `run/server.properties` (`max-tick-time=1000000` and a fixed `level-seed`) before any
gametest boot — a persisted `run/world/` from data-gen or a prior run silently keeps its own seed
otherwise, making biome-placement tests flaky/non-deterministic. Use a separate `run-data` dir for
`runData` specifically, so its own throwaway world bootstrap doesn't clobber the pinned seed before
`runGameTestServer` starts.

If a gametest fails in a way that points at a dependency (e.g. TerraBlender not injecting its
overworld biome source on one loader), don't guess from memory — check out the real source per
`../../SKILL.md`'s "Reference source checkouts" section (`/home/fin/Projects/Ref/<library>`,
switched to the branch/tag matching this bump's target MC version) and trace it directly.

Next: [step 8 — CI](../8-ci/README.md).
