---
name: backport-feature
description: "Backport a set of commits (a beta/feature branch, or a range of commits) from ExtraBiomes' newest supported Minecraft version onto its older per-version branches, via cherry-pick PRs. Use when asked to backport/port a beta/feature/fix to older versions, or to bring older version branches up to date with a newer one."
---

# Backport a feature to older ExtraBiomes version branches

Distilled from porting "beta 7" (1.21.4) back to 1.21.3/1.21.1/1.20.6/1.20.4/1.20.2/1.20.1 in one
session. Optimized around the two failure modes that actually cost time last time: fanning out
identical rediscovery work across every branch instead of once, and bursting past the session's
rate limit by launching everything at once with no pacing.

The mod now goes back to 1.18.2; see step 0 for what differs on the oldest branches.

Each step lives in its own file under `steps/`. Read one step's `README.md` only when you're about
to work on it, for the same context-budget reason as `bump-mc-version`.

## Steps

1. [Step 0 — Scope the commits and the target branches](steps/0-scope-and-targets/README.md)
2. [Step 1 — Scan for the existing PR/branch convention](steps/1-precedent-scan/README.md)
3. [Step 2 — Pilot branch: port one version yourself first](steps/2-pilot-branch/README.md)
4. [Step 3 — Parallel fan-out for the rest](steps/3-parallel-fanout/README.md)
5. [Step 4 — Per-branch verification of the actual feature](steps/4-per-branch-verification/README.md)
6. [Step 5 — Watch CI across all opened PRs](steps/5-ci-watch/README.md)
7. [Step 6 — Report: synthesize findings, don't just list PR links](steps/6-report/README.md)

Steps are sequential: 0 → 1 → 2 → 3 → 4 (folded into step 3's agents) → 5 → 6. Step 2 is not
optional even under time pressure — it's what step 3 buys its efficiency from.
