# Step 10: Joint playtest: launch all three clients together

Once the Milestone-A gate ([step 4](../4-milestone-a-gate/README.md)) is green — don't wait on the
full [step 9](../9-release/README.md) release cut for this, the user will usually want to eyeball
the actual bumped version in-game as soon as it builds — launch every present loader's client so
the user can play-test them side by side:

```
./gradlew :forge:runClient
./gradlew :fabric:runClient
./gradlew :neoforge:runClient
```

Launch each as its own Bash call with `run_in_background: true` (three separate calls — don't
background them with a shared `&` inside one call, each needs to be independently monitorable/
stoppable). Stagger them: wait for one client's window before launching the next — two launches starting together race on the shared `common` dev jar and one dies with `ZipException: invalid stored block lengths`; just relaunch it. Only launch the loaders actually in scope for this bump (check `enabled_platforms` in
`gradle.properties`). Three simultaneous MC clients is heavy (three JVMs + three GPU contexts) —
if the machine looks resource-constrained, confirm with the user before launching all three at
once rather than assuming.

Watch each background task's own output for its window-open log line (not just process start)
before marking that loader's dashboard row done. Update `progress.json`'s final item to
"Playtesting — Forge/Fabric/NeoForge running" once all requested clients are up, and leave the
dashboard server running while the user plays so they can still check status from their phone;
stop it only when they're done (see [step 0.5](../0.5-progress-dashboard/README.md), step 6).

Launching clients for the user's own playtest stays on the main thread (see
[step 0.6](../0.6-subagent-orchestration/README.md)).

Once the user confirms the playtest looks good, return to [step 9](../9-release/README.md) to open
the PR bringing `main` forward — it is gated on this playtest finishing, not the other way around.
