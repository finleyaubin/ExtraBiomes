# Step 0: Branch and scope

Do the whole bump directly on the new version branch, named exactly after the **targeted
Minecraft version** (`26.4`, `1.21.11`, ...), since CurseForge publishing points at that name.
Create it from the previous version's branch, then bring in whatever `main` has on top:

```
git fetch origin
git switch --no-track -c <targeted_mc_version> origin/<previous_mc_version>
git merge origin/main
```

If `<targeted_mc_version>` already exists (resuming a bump), just switch to it and pull.

Next: [step 0.5 — progress dashboard](../0.5-progress-dashboard/README.md) (stand it up before any
other step), then [step 0.6 — subagent orchestration](../0.6-subagent-orchestration/README.md).
