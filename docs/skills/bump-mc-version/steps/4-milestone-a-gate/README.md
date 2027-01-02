# Step 4: Milestone-A gate (full pass, in order)

Run this for **whichever loaders `gradle.properties`' `enabled_platforms` actually lists** —
Forge has been excluded from this project's build for several versions now (no Architectury API
build past 1.20.4), so in practice this is usually just fabric/neoforge; don't assume Forge is in
scope just because these examples name it:

```
:common:test → :<loader>:runData (or :fabric:runDatagen if Fabric is the only enabled loader)
→ :common:test (generated JSON may have changed shape)
→ :<loader>:runGameTestServer for each enabled loader → ./gradlew build
```

All green → commit. See [step 7](../7-gametest-verification/README.md) for the gametest-driving
mechanics, which differ per loader (Forge needs per-test driving; NeoForge needs `test runall`
driven via a fifo but in one boot; Fabric auto-runs and auto-exits, no driving needed).

This gate must be observed on the main thread from real command output — don't let a subagent
self-report it green (see [step 0.6](../0.6-subagent-orchestration/README.md)).

Once green: [step 10 — joint playtest](../10-joint-playtest/README.md) can start immediately
(don't wait on the full release cut). Continue the release track at
[step 5](../5-gradle-major-bump/README.md) (only if needed) or
[step 6](../6-neoforge-port/README.md) (if NeoForge is in scope), otherwise skip ahead to
[step 8 — CI](../8-ci/README.md).
