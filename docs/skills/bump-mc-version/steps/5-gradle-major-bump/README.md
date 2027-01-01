# Step 5: If the Loom/plugin line doesn't support the target version (or a new loader)

This may force a **Gradle 8→9 major bump** — confirm with the user before committing to it, it's
higher-risk (can re-break already-green loaders) and needs re-verifying everything from
[step 4](../4-milestone-a-gate/README.md) afterward. If undertaken:

- `gradle/wrapper/gradle-wrapper.properties`: bump `distributionUrl`.
- Bump `architectury_loom_version`/`architectury_plugin_version` together (they're a matched
  pair) to a line that supports the target MC version / loader.
- **Shadow plugin**: `com.github.johnrengelman.shadow` breaks on Gradle 9
  (`Could not get unknown property 'convention'`) — switch to the maintained fork
  `com.gradleup.shadow` across every loader's `build.gradle`.
- **JUnit**: Gradle 9 stops auto-adding the platform launcher —
  `testRuntimeOnly 'org.junit.platform:junit-platform-launcher'` in the root `allprojects` block.

This step stays on the main thread — too cross-cutting and risky to hand off blind (see
[step 0.6](../0.6-subagent-orchestration/README.md)).

Next: back to [step 4](../4-milestone-a-gate/README.md) to re-verify, then
[step 6](../6-neoforge-port/README.md) if adding NeoForge.
