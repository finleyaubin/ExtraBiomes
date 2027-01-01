# Step 9: Release: push the version branch, playtest, then PR main forward

1. Merge the latest `main` in, then push the version branch:
   ```
   git fetch origin
   git merge origin/main
   git push -u origin <targeted_mc_version>
   ```
   Confirm the `Build Mod` workflow run for that push is green before continuing — this is the
   real gate, not local test output (the runner catches things a local JDK/OS doesn't).

2. **Stop and wait for [step 10 — joint playtest](../10-joint-playtest/README.md) to finish.** The
   user needs to eyeball the bumped version in-game; don't advance until they confirm the release
   should proceed. A green CI build doesn't stand in for this; it doesn't catch things only
   visible in-game (rendering, worldgen, feature behavior).

3. Bring `main` forward via a **pull request from the version branch**, not a local merge — this
   is a visible/shared-state action and gives the user a normal review point before `main` (what
   CurseForge/MCPEDL and downstream players build from) moves:
   ```
   gh pr create --base main --head <targeted_mc_version> --title "Release <targeted_mc_version>" --body "..."
   ```
   Confirm with the user before opening the PR, and again before merging it — don't merge it
   yourself as a matter of course even though this workflow authorizes the sequence. If `main` has
   diverged in a way that would make the PR non-fast-forward (e.g. a docs/CI-only commit made
   directly on it), stop and reconcile explicitly rather than forcing.

   The repo auto-deletes a PR's head branch on merge, so after the merge recreate the version
   branch at the merged head: `git push origin <sha>:refs/heads/<targeted_mc_version>`.

Then: [step 11 — publish the beta and protect the branch](../11-publish-and-protect/README.md).

This gate stays on the main thread (see [step 0.6](../0.6-subagent-orchestration/README.md)).
