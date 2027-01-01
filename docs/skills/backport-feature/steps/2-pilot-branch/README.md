# Step 2: Pilot branch — port one version yourself first

This is the step that actually pays for itself: doing one branch before fanning out the rest turns
N independent rediscoveries of the same API renames into one. Skipping it under time pressure is a
false economy — it's exactly what makes the parallel fan-out in step 3 cheap instead of redundant.

**Pick the branch most likely to surface real differences**, not the easiest one — usually the
*oldest* target, or whichever spans the biggest MC-version gap from the source. That's the branch
where mapping/API drift is most likely to be dense, so its adaptation notes generalize best to the
others (a newer target's differences are typically a subset).

Do the port yourself (main thread) or via a single subagent you watch closely — either way, the
point is to *produce a reusable adaptations note*, not just a merged PR. Follow the same mechanics
step 3's agents will use (cherry-pick in order, resolve conflicts by adapting code to the target
version's real API rather than forcing the source version's shape, build, verify per [step
4](../4-per-branch-verification/README.md), push, open PR per [step 1](../1-precedent-scan/README.md)'s
convention). While doing it, keep a running list of every non-trivial thing you had to change that
wasn't a textual conflict — a silent API rename that only surfaced as a compile error, a
file-layout difference (e.g. a folder pluralization change between MC versions), a class/annotation
that doesn't exist yet on the older version. This list is the deliverable of this step, not just
the PR.

Before moving to step 3, also decide — from what you saw on this pilot — whether any candidate
commit from [step 0](../0-scope-and-targets/README.md) should be **dropped or narrowed** across the
board (e.g. a commit fixing a bug specific to the source version's own regression, confirmed absent
here) versus **kept but expect per-branch adaptation** (most worldgen/logic commits). Note this
explicitly for step 3's prompts.

Next: [step 3 — parallel fan-out](../3-parallel-fanout/README.md).
