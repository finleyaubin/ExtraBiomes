# Step 4: Per-branch verification of the actual feature

A clean cherry-pick and a green build prove the port *compiles* — they don't prove the feature
still *works* on that MC version, and that gap is usually the actual question being asked (e.g.
"check at what point a structure-scale change no longer works"). Every pilot and fan-out agent
should verify the feature itself, not just the build, using whichever of these actually applies:

- **Data-reference completeness**: if the change is data-driven (a structure/loot table/tag/recipe
  whose behavior depends on other files it references — jigsaw pieces, tag entries, model
  references), extract every reference the changed file makes and confirm each resolves to a real
  file on the target branch. A reference that resolved on the source version because a *later,
  unported* commit added the file it points to is exactly the kind of silent breakage a build
  won't catch. This was the actual finding mechanism for the sky-city jigsaw-size backport: audit
  every `template_pool` piece reference against the `.nbt` files actually present on disk per
  branch, rather than assuming the pool is complete because the JSON merged cleanly.
- **Schema/API identity check**: confirm the relevant schema (structure JSON fields, datapack
  format version, annotation availability like GameTest's `manualOnly`) is actually unchanged
  between the source and target MC version — don't assume it, some fields and mechanisms are
  version-gated even when the file format looks superficially similar.
- **Live verification, if genuinely practical**: a real GameTest/world-boot run is stronger
  evidence than a static audit, but only run one if it's fast and reliable in this environment —
  see `bump-mc-version`'s step 0.6 note on NeoForge gametest boots being flaky and expensive to
  drive live. If a live run isn't practical, say so plainly in the PR body rather than implying a
  live test passed when only a static audit did. Never fabricate or imply a test result you didn't
  actually observe.
- **Honest scope cuts**: if some part of the source commit set depends on an API that genuinely
  doesn't exist yet on the target version (not just renamed — actually absent), don't force a fake
  equivalent. Port what can be correctly ported, drop the rest, and say exactly what was dropped
  and why in the PR/changelog rather than silently omitting it or claiming full parity.

Record the verification finding per branch clearly enough that step 6 can synthesize an answer like
"works through version X, degrades starting at version Y because Z" — that's usually the point of
doing the audit at all, not just a pass/fail checkbox.

- **Changelogs are identical on every branch.** One canonical file, byte-for-byte the same on all
  version branches. A change that doesn't apply everywhere says which versions it affects inside the
  line, in the repo's existing style: "(1.21.3 and up)", "(1.21.4 and older)", "(26.4 only)", or
  "on NeoForge (1.21.10 and up)". Work the limits out from each branch's code (base vs PR branch
  diff), not from what an agent wrote in its branch's changelog. After pushing, diff the file
  across all branches to confirm they match.

Next: [step 5 — watch CI](../5-ci-watch/README.md).
