"""Tiny LAN-servable dashboard for the bump-mc-version skill.

The orchestrator (main Claude thread) is the only writer of progress.json.
This server just reads it fresh on every request and serves progress.html +
a JSON endpoint the page polls, so a phone browser updates live without a
manual refresh. Run from this directory:

    uvicorn server:app --host 0.0.0.0 --port 8420
"""

import json
from pathlib import Path

from fastapi import FastAPI
from fastapi.responses import FileResponse, JSONResponse

DIR = Path(__file__).parent
PROGRESS_FILE = DIR / "progress.json"

app = FastAPI()


@app.get("/")
def index():
    return FileResponse(DIR / "progress.html")


@app.get("/api/progress")
def progress():
    if not PROGRESS_FILE.exists():
        return JSONResponse({"current_step": "", "updated": "", "items": []})
    return JSONResponse(json.loads(PROGRESS_FILE.read_text()))
