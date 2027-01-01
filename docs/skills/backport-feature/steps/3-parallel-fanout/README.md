# Step 3: Parallel fan-out for the rest

The remaining target branches are independent of each other (disjoint git refs, disjoint
worktrees), so they parallelize cleanly — unlike `bump-mc-version`'s single active branch, there's
no shared-file race to protect against here. Dispatch one `general-purpose` agent per remaining
branch, each with `isolation: "worktree"`.

**Every agent's prompt must include, verbatim, not by reference:**
- The exact commit list and order from [step 0](../0-scope-and-targets/README.md).
- The branch-name/PR-base convention and PR-body style from [step
  1](../1-precedent-scan/README.md), including a real `gh pr view <n>` reference number to model.
- **The full adaptations note from [step 2](../2-pilot-branch/README.md)** — every API rename,
  file-layout difference, and dropped/narrowed commit decision it surfaced. This is the entire
  point of doing the pilot first: an agent handed this list fixes the same rename in thirty seconds
  instead of re-deriving it from a compiler error, across every branch that shares it. Don't make
  agents rediscover what step 2 already paid for.
- Which candidate commits to skip or double-check applicability on, and why (from step 2's
  decision), with an explicit instruction to *verify* rather than blindly trust the pilot's call —
  a fix that doesn't apply on the pilot's MC version might still apply on a different one.
- The verification instructions from [step 4](../4-per-branch-verification/README.md).
- Attribution footer text for commits and the PR body (pull the exact text from the system
  reminder / CLAUDE.md in force for this session — don't hardcode stale text into the skill file
  itself, it changes per session).
- An explicit instruction not to push to `main`, the source branch, or any branch but its own, and
  not to force-push.

**Pacing — the real lesson from doing this without it:** launching every remaining branch at once
in a single burst can blow through the session's rate limit mid-cherry-pick, leaving agents
half-done and requiring resume messages later (`SendMessage` to the same agent id/name continues it
from where it stopped — cheaper than restarting, but still wasted the burst). If there are more
than ~3-4 remaining branches, consider staggering the dispatch into two waves rather than firing
all of them in one message, or explicitly accept the resume risk if the user wants maximum wall-clock
speed regardless. Either way, don't be surprised by a `rate_limit`/429 failure notification — when
one arrives, `SendMessage` the same agent id telling it the limit has reset and to continue from its
current worktree state (`git status`/`git log` first) rather than restarting the port from scratch.

Next: [step 5 — watch CI](../5-ci-watch/README.md) once agents start reporting PR URLs back (step 4
is folded into each agent's own work, not a separate coordinator pass).
