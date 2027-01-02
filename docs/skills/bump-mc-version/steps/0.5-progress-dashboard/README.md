# Step 0.5: Progress dashboard (phone-viewable, live)

Stand this up before any other step.

The bump takes long enough (research → per-loader ports → gametest gates → release) that it's
worth being able to check status from another device (phone) without babysitting the terminal, and
without the phone needing to manually refresh.

The skill root (`../../`) already ships the dashboard app — `server.py` (FastAPI), `progress.html`
(polls a JSON endpoint every 2s and re-renders live, including a progress bar), and a committed
template `progress.template.json` (the todo list shape, one object per checklist item). You
maintain the run's actual `progress.json` (gitignored — a run artifact, not source); the page
updates itself from it.

1. Copy `progress.template.json` to `progress.json` and edit it for this run: one item per
   checklist step (steps 0-10 in `../`, expand per-loader items from
   [step 1](../1-research-versions/README.md), [step 3](../3-bump-loaders/README.md), and
   [step 6](../6-neoforge-port/README.md) into their own rows once you know which loaders are in
   scope). Each item is `{"id", "label", "status": "pending|active|done"}`. Set `title` to
   something like `"ExtraBiomes <from> → <to>"`.
2. Use a local venv in the skill root rather than touching system/user Python (this repo's
   `.gitignore` already reserves `.venv/` and `__pycache__/` there for exactly this):
   ```
   cd "<repo>/ExtraBiomes - Java/.claude/skills/bump-mc-version"
   [ -d .venv ] || python3 -m venv .venv --system-site-packages
   .venv/bin/pip install --quiet fastapi uvicorn
   .venv/bin/python -m uvicorn server:app --host 0.0.0.0 --port 8420
   ```
   Run the `uvicorn` line via Bash with `run_in_background: true` — it needs to keep running for
   the whole bump. Use `.venv/bin/python -m uvicorn`, not a bare `uvicorn`, since the venv may not
   populate `.venv/bin/uvicorn` when `--system-site-packages` already satisfies the dependency.
3. Get the LAN IP and hand the user the URL:
   ```
   hostname -I | awk '{print $1}'
   ```
   → `http://<that-ip>:8420/`. Tell the user this URL once, right after starting the server — don't
   make them ask. They don't need to refresh it again; it polls itself.
4. As each checklist item starts/finishes, edit `progress.json` — flip that item's `status`, update
   `current_step` and `updated` (ISO-ish timestamp is fine). The page picks it up within 2 seconds,
   no reload needed. Do this at real granularity (per loader, per verify command in
   [step 3](../3-bump-loaders/README.md), [step 4](../4-milestone-a-gate/README.md),
   [step 7](../7-gametest-verification/README.md)) — a dashboard that only updates at step
   boundaries defeats the point on a step like step 3 that takes a while per loader.
5. `progress.json` is gitignored (a run artifact); `progress.template.json`, `progress.html`, and
   `server.py` are part of the skill and stay committed.
6. Stop the server (kill the background bash task) once [step 10](../10-joint-playtest/README.md)
   is done and confirmed with the user — don't leave a LAN-bound HTTP server running after the
   session ends.

Do the full common → forge → fabric pass first ([step 3](../3-bump-loaders/README.md)) and get it
fully green and committed *before* touching NeoForge (if present/needed) or any other loader. A
NeoForge compile failure on top of an unstable base is ambiguous ("is this NeoForge-specific or did
the bump break something else"). NeoForge's module is mechanically forge/'s files copied and
adapted — copy from a proven-green forge/, not a moving target.

Next: [step 0.6 — subagent orchestration](../0.6-subagent-orchestration/README.md).
