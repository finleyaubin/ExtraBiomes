# Step 8: CI

Update `.github/workflows/gradle-build.yml` only after the equivalent local commands are proven
green: mirror the per-loader steps in [step 3](../3-bump-loaders/README.md) (EULA/seed setup →
downloadAssets → runData → unit tests → GameTest step, loader-appropriate driving per
[step 7](../7-gametest-verification/README.md) → final `./gradlew build` → artifact upload), and
recompute the job's `timeout-minutes` comment as the literal sum of the new step timeouts.

This step is small and mirrors already-proven local commands, so it stays on the main thread (see
[step 0.6](../0.6-subagent-orchestration/README.md)).

Next: [step 9 — release](../9-release/README.md).
