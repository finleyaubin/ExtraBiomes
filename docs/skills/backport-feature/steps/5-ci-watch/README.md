# Step 5: Watch CI across all opened PRs

This stays on the coordinator thread — it's the same "must observe real command output" principle
as `bump-mc-version`'s gates, applied across N PRs instead of one branch. Don't accept an agent's
self-reported "build passed locally" as the final word; the CI runner catches things local
JDK/OS/toolchain differences don't.

```
for pr in <pr-numbers>; do gh pr checks $pr; done
```

- Some check suites (CodeQL `Analyze (*)`, `build`) take several minutes and report `pending`
  immediately after push — don't treat pending as failure, and don't busy-poll. Use
  `ScheduleWakeup` with a delay sized to the job's typical runtime (this repo's `build` job runs
  ~6-7 minutes) rather than a tight loop.
- On a genuine failure, pull the failing job's log (`gh run view <run-id> --log-failed` or the job
  URL from `gh pr checks`) before deciding whether to fix it yourself or send the finding back to
  the agent that opened the PR (`SendMessage` to its agent id/name — it still has full context on
  what it ported and why, cheaper than a fresh agent re-deriving the diff).
- Track pass/fail per PR number against the target-branch list from [step
  0](../0-scope-and-targets/README.md) so nothing silently falls off your tracking as
  notifications interleave with other work.

Next: [step 6 — report](../6-report/README.md), once every PR's CI has resolved (pass or a fix
applied) or you're explicitly reporting an unresolved failure back to the user.
