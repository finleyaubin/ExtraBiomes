# Step 6: Report — synthesize findings, don't just list PR links

The user asked a question this whole backport was in service of (e.g. "at what version does this
change stop working") — answer it directly, up front, before the PR-link bookkeeping. Pull the per-
branch verification findings from [step 4](../4-per-branch-verification/README.md) into one
statement: which versions the feature fully works on, which it degrades or breaks on and the
concrete reason (missing piece, absent API, schema difference), and any branch where scope had to
be cut and what was cut.

Then list what actually happened per branch, compactly — PR number, whether the cherry-pick was
clean or needed real adaptation (name the adaptation, don't just say "conflicts resolved"), and
final CI state from [step 5](../5-ci-watch/README.md). Don't pad this with a paragraph per branch;
a line each is enough once the headline finding is stated.

If any PR still needs a human decision (a scope cut you're not fully sure about, a CI failure you
couldn't resolve without more context, a branch you skipped because it looked already caught up),
say so explicitly rather than letting it blend into an otherwise-green summary.
