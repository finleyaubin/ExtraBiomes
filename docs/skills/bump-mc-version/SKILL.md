---
name: bump-mc-version
description: "Bump ExtraBiomes (this Architectury multi-loader mod: common/forge/fabric/neoforge) to a new Minecraft version efficiently. Use when asked to update/port/bump ExtraBiomes to a new Minecraft version, or to add a new loader."
---

# Bump ExtraBiomes to a new Minecraft version

A distilled, repeatable playbook from the 1.20.1 → 1.20.2 port (which also added the NeoForge
module). Optimized to avoid re-discovering the same gotchas: pin real versions before touching
code, bump in dependency order, and verify with the cheapest check that would actually catch each
class of failure.

Each step lives in its own file under `steps/`. Read one step's `README.md` only when you're about
to work on it — don't read the whole tree up front. This keeps the orchestrator's own context
small across a bump that can span hours; the actual research and per-loader grind belongs in
subagents anyway (see step 0.6 below).

## Reference source checkouts

Local clones of this mod's dependencies (TerraBlender, GeckoLib, Architectury API, etc.) live
under `/home/fin/Projects/Ref/` — reach for one of these instead of guessing at a library's
behavior from memory or decompiled jars, especially when debugging a version-specific regression
(e.g. tracing a hook that fires on one loader but not another). Each is a real git checkout, not
pinned to any particular MC version by default, so before reading or debugging against one:

```
cd /home/fin/Projects/Ref/<library>
git fetch
git switch <branch-or-tag-matching-this-bump's-target-mc-version>
```

Match the branch/tag to the MC version currently being targeted, not the version ExtraBiomes was
previously on — a stale checkout silently answers questions about the wrong version. If unsure
which branch corresponds to the target version, check the repo's own branch/tag list rather than
assuming a naming pattern.

## Steps

1. [Step 0 — Branch and scope](steps/0-branch-and-scope/README.md)
2. [Step 0.5 — Progress dashboard (phone-viewable, live)](steps/0.5-progress-dashboard/README.md)
   — stand this up before any other step
3. [Step 0.6 — Subagent orchestration: default to delegating, stay the coordinator](steps/0.6-subagent-orchestration/README.md)
4. [Step 1 — Research real version numbers, never guess](steps/1-research-versions/README.md)
5. [Step 2 — Apply the version table, verify cheaply](steps/2-apply-versions/README.md)
6. [Step 3 — Bump common → forge → fabric](steps/3-bump-loaders/README.md)
7. [Step 4 — Milestone-A gate](steps/4-milestone-a-gate/README.md)
8. [Step 5 — Gradle major-version bump](steps/5-gradle-major-bump/README.md) (only if the
   Loom/plugin line doesn't support the target version or a new loader)
9. [Step 6 — Adding a NeoForge module](steps/6-neoforge-port/README.md)
10. [Step 7 — GameTest verification mechanics per loader](steps/7-gametest-verification/README.md)
11. [Step 8 — CI](steps/8-ci/README.md)
12. [Step 9 — Release: push the version branch, playtest, then PR main forward](steps/9-release/README.md)
13. [Step 10 — Joint playtest: launch all clients](steps/10-joint-playtest/README.md)
14. [Step 11 — Publish the beta and protect the version branch](steps/11-publish-and-protect/README.md)

Steps are mostly sequential (0 → 0.5 → 0.6 → 1 → 2 → 3 → 4), then branch: step 5 only if step 1
surfaces a Loom/plugin gap, step 6+7 only if NeoForge (or another new loader) is in scope. Step 10
can start as soon as step 4 is green, and step 9 splits around it: push the version branch and confirm CI
green, then wait for step 10's playtest to be confirmed good before
opening the PR that brings `main` forward. Step 11 (publish the beta tag and protect the new
version branch) comes last, after that PR merges. Each step file links forward to what's next and
cross-references the others it depends on.
