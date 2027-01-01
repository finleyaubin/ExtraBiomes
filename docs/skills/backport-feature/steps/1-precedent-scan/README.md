# Step 1: Scan for the existing PR/branch convention

Don't invent a naming scheme — this repo already has one, and CI/reviewers expect it. Confirm it
fresh each time rather than trusting memory of a prior session, in case it's shifted:

```
gh pr list --state all --search "cherry-pick" --limit 20 --json number,title,baseRefName,headRefName,state
```

Read off:
- **Branch name pattern**: `cherry-pick/<short-feature-slug>-<version>` (e.g.
  `cherry-pick/beta6-worldgen-1.21.1`). Pick a slug that names the feature, not the ticket/task.
- **PR base**: the target *version branch* (`1.21.1`, `1.20.4`, ...), never `main` or the source
  branch.
- **PR body style**: `gh pr view <number>` on the most recent merged one for the *same target
  branch* if one exists (older MC versions accumulate more idiosyncratic porting notes worth
  matching in tone) — bullet list of what was ported, plus a dedicated finding section if the
  backport is verifying something specific (see [step
  4](../4-per-branch-verification/README.md)).

If the target branch already has a merged backport PR for a *different* prior feature, skim its
diff for the specific adaptations it made (API renames, file-layout differences) — that's free
signal for step 2's pilot before you've spent any of your own investigation budget.

Next: [step 2 — pilot branch](../2-pilot-branch/README.md).
