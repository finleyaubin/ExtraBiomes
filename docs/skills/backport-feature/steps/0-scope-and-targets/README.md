# Step 0: Scope the commits and the target branches

Before touching git, answer two questions precisely — don't guess either from the request text
alone:

1. **Which commits, exactly?** Find the source branch's merge-base against the version branch it
   was built on top of, then list what's unique to it, oldest first:
   ```
   git merge-base <source-branch> <source-branch's-base-version-branch>
   git log --reverse --oneline <source-branch> --not <source-branch's-base-version-branch>
   ```
   This is the candidate list. Not every commit in it belongs on every older branch — a commit
   whose message references the newest version by name (e.g. "Fix X lost on 1.21.4") is a signal
   it may be fixing a regression that only exists on that version; flag it for a per-branch
   applicability check rather than assuming it universally applies or universally doesn't. Keep
   changelog-only commits in the list, but don't drop them just because they're not code. The
   changelog file itself must end up identical on every branch (see step 4).

2. **Which branches actually need it?** List the repo's version branches (`git branch -a` /
   `gh api repos/:owner/:repo/branches`) and check each candidate target with:
   ```
   git log <source-branch> --not <target-version-branch> --oneline | wc -l
   ```
   A branch already caught up (0 commits, or only unrelated ones) doesn't need a PR — don't open
   one just to complete a set. If the user named specific versions, use those; otherwise default to
   every older active version branch the repo currently maintains (check recent PR/CI activity per
   branch, not just its existence — a long-abandoned branch may be intentionally frozen).

**The mod goes back to 1.18.2**, so "every older version branch" ends there, not at 1.20.1.
1.19.2 and 1.18.2 differ a lot from the rest, so port them last, 1.19.2 first and 1.18.2 from its
result:

- Worldgen is hand-kept JSON in `common/src/main/resources/data` (no bootstrap Java), so a worldgen
  change means editing or copying JSON.
- GeckoLib 3, not 4, so entity renderer and animation changes need rewriting.
- TerraBlender has no `VanillaParameterOverlayBuilder`; the mod carries its own copy.
- Forge game tests only start when `test runall` is piped to the server console, as CI does.
- 1.18.2 has no deep dark or frogs.

Java sources live under `ExtraBiomes - Java/`, so a `git diff -- common` matches nothing and looks
like "no changes".

Write down the final commit list (with hashes, in order) and the final target-branch list before
moving on — step 3's parallel agents all get handed this exact list verbatim, so getting it right
once here is what keeps them from re-deriving it independently and inconsistently.

Next: [step 1 — scan for the existing convention](../1-precedent-scan/README.md).
