# Step 2: Apply the version table, verify cheaply

Edit root `gradle.properties` with the pins researched in
[step 1](../1-research-versions/README.md). Verify with a pure dependency-resolution check before
compiling anything:

```
./gradlew dependencies --configuration compileClasspath -p common
```

This edit stays on the main thread — see [step 0.6](../0.6-subagent-orchestration/README.md) for
why it's a single-writer step.

Next: [step 3 — bump common → forge → fabric](../3-bump-loaders/README.md).
