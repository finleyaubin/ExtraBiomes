# Step 0.6: Subagent orchestration — default to delegating, stay the coordinator

This bump has real parallelism in it (independent version lookups, independent per-loader ports).
Run yourself as the coordinator and nothing else: dispatch subagents for the actual research and
per-loader grind so their file reads, compiler output, and error logs fill *their* context, not
yours. Never read a whole loader's source tree, a full research page, or a raw build log into the
main thread just to "double check" — that's the fastest way to blow out the orchestrator's context
mid-bump. Take a subagent's reported pass/fail plus the tail of its verify command as the source of
truth; re-run the command yourself only if the report looks inconsistent.

Reserve the main thread only for things that must stay single-writer — `gradle.properties` edits
([step 2](../2-apply-versions/README.md)), `progress.json` edits, git commits/merges/pushes, and
gating between phases (don't let a subagent decide a gate in
[step 4](../4-milestone-a-gate/README.md)/[step 9](../9-release/README.md) is green; look at the
command's own output before advancing the gate, don't re-derive it by re-reading source).

- **[Step 1](../1-research-versions/README.md) research**: fan out across parallel
  `general-purpose` (or fresh, since this is read-only lookup work with no shared-context need)
  subagents — group the bullets by independent source (e.g. one agent for Forge+mappings, one for
  Architectury+Loom, one for NeoForge, one for Fabric+GeckoLib+TerraBlender+Create) rather than
  one-agent-per-bullet, since several bullets share a source page. Each agent's prompt must demand
  a cited URL + exact value per item, matching the format in step 1 — refuse a result with no
  citation rather than accepting a guess. Collect all results yourself and apply them to
  `gradle.properties` in one pass ([step 2](../2-apply-versions/README.md)) — don't let agents edit
  that file directly, their lookups can race and silently overwrite each other's pins.
- **[Step 3](../3-bump-loaders/README.md) forge/fabric bump**: `common` must land and be committed
  first (both loaders compile against it). Once it is, dispatch forge and fabric as two parallel
  subagents — their file sets are disjoint (`forge/**` vs `fabric/**`) so they won't conflict. Use
  `general-purpose` (fresh), since each only needs its own scoped instructions (the relevant
  bullets from step 3 plus the `gradle.properties` values already pinned), not this whole
  conversation's history. Give each agent its exact verify command and tell it to report pass/fail
  plus any error output, not just "done" — you still need to gate step 4 on real command output,
  not the subagent's self-report. If a verify step boots a real game server (`runData`,
  `runGameTestServer`), explicitly tell the agent to stop/kill that process before it finishes —
  an agent that ends its turn with a server still running leaves it orphaned in the background,
  and it silently squats on port 25565, breaking the *next* gametest boot (yours, at the step 4
  gate, or another subagent's) with a confusing "Address already in use" crash that looks unrelated
  to the real cause. If you hit that error, `ss -ltnp | grep 25565` to find and kill the leftover
  process rather than debugging the wrong thing.
- **[Step 6](../6-neoforge-port/README.md) NeoForge port**: dispatch as its own subagent once step
  4 is green and committed (the module depends on a proven-green `forge/` to copy from). This is
  the highest-context single chunk of work — hand it the entire step 6 gotcha list verbatim in the
  prompt (a fresh agent has no memory of discovering these the hard way) plus
  [step 7](../7-gametest-verification/README.md)'s NeoForge-specific gametest mechanics, and have
  it stop and report rather than guess if it hits something not already listed there.
- **Post-bump regression investigation** (a user reports "X stopped working" after playtesting):
  don't dispatch an agent that tries to *live-boot and drive a server* to gather evidence for this
  — a real run of this exact scenario burned nearly an hour and multiple resumes with an agent
  stuck alternately booting `runGameTestServer`, waiting on its own background monitor, timing out,
  and rebooting, without ever producing concrete evidence. Two compounding problems: (a) your own
  resume/nudge messages can cause the agent to abandon an in-flight boot and restart from scratch,
  resetting progress each time — if you must check on a long-running agent, inspect the actual
  process/log state yourself first (`ss -ltnp | grep 25565`, log file mtime, `ps` CPU%) before
  messaging it, and only message if that shows real signs of a stall (near-zero CPU, no new log
  lines for minutes), not just "no result yet"; (b) NeoForge's gametest auto-run timing is
  genuinely inconsistent in this environment boot-to-boot, so a live-boot verification strategy is
  inherently flaky here regardless of how carefully it's driven. Instead, point the investigation
  at **reading real generated world data directly** (see [step 3](../3-bump-loaders/README.md)'s
  "Diagnosing a live worldgen regression" section) — it's faster, deterministic, and doesn't depend
  on successfully driving a live server at all. If an agent you dispatched for this is >2-3 boot
  attempts in without a result, stop it and either redirect it explicitly to the region-file-reading
  approach or take over directly rather than letting it keep retrying the same strategy.
- **Dashboard writes across parallel subagents**: don't let two subagents `Edit` the same
  `progress.json` concurrently — that races and can corrupt the JSON. Subagents never touch
  `progress.json` directly; they report status back to you in their final message and *you* apply
  all dashboard edits from the coordinator thread. This also keeps `progress.json` edits cheap
  enough (a small JSON patch, not a file you need to re-read first) that doing them at fine
  granularity doesn't cost meaningful context.
- Sequential-by-nature steps stay on the main thread rather than being delegated:
  [step 0](../0-branch-and-scope/README.md) (branch setup),
  [step 2](../2-apply-versions/README.md) (apply pins), the
  [step 4](../4-milestone-a-gate/README.md)/[step 9](../9-release/README.md) gates (must observe
  real command output to advance), [step 5](../5-gradle-major-bump/README.md) (Gradle major bump —
  too cross-cutting and risky to hand off blind), [step 8](../8-ci/README.md) (CI YAML, small and
  mirrors already-proven local commands), [step 10](../10-joint-playtest/README.md) (launching
  clients for the user's own playtest).

Next: [step 1 — research real version numbers](../1-research-versions/README.md).
