"""Add a History section to pages from content/history/<page>.json (researched from git and the changelogs)."""
import json
import re
import sys
from pathlib import Path

import item_links

WIKI = Path(__file__).resolve().parents[1]
HISTORY = WIKI / "content/history"
LOGS = WIKI.parent / "Changelogs"
COMMITS = "https://github.com/finleyaubin/ExtraBiomes/commit"
KINDS = {"added", "ported", "changed", "fixed", "removed"}
CHANGELOG = re.compile(r"(Java)-v([\d.]+)(?:-beta-?\d+)?|(Bedrock)-([\d.]+)(?:-beta-?\d+)?")


def fail(source, message):
    sys.exit(f"history: {source}: {message}")


def changelog_link(ctx, stem, source):
    if not (LOGS / f"{stem}.md").exists():
        fail(source, f"no changelog {stem}.md")
    edition, version = stem.split("-", 1)
    page = f"{edition} " + ".".join(version.removeprefix("v").split("-")[0].split(".")[:2])
    heading = version.removeprefix("v")
    return f"[{edition} {heading}]({ctx.link(page)}#{item_links.anchor(heading)})"


def uk_date(iso):
    year, month, day = iso.split("-")
    return f"{day}/{month}/{year}"


def row(ctx, event, source):
    if not re.fullmatch(r"\d{4}-\d\d-\d\d", event["date"]) or event["edition"] not in ("Java", "Bedrock") or event["kind"] not in KINDS:
        fail(source, f"bad event {event}")
    links = []
    if event.get("changelog"):
        links.append(changelog_link(ctx, event["changelog"], source))
    if event.get("commit"):
        links.append(f"[`{event['commit']}`]({COMMITS}/{event['commit']})")
    if not links or not event["text"].strip():
        fail(source, f"event needs text and a source: {event}")
    return f"| {uk_date(event['date'])} | {event['edition']} | {event['kind'].capitalize()}: {event['text'].strip()} | {' · '.join(links)} |"


def table(ctx, events, source):
    lines = ["| Date | Edition | Change | Source |", "|---|---|---|---|"]
    return lines + [row(ctx, e, source) for e in sorted(events, key=lambda e: e["date"])]


def insert_whole_page(lines, block):
    footer = len(lines)
    if len(lines) > 2 and lines[-2].startswith("---") or any(l == "---" for l in lines[-4:]):
        footer = max(i for i, l in enumerate(lines) if l == "---")
    return lines[:footer] + block + [""] + lines[footer:]


def insert_entry(lines, name, block, source):
    heading = re.compile(rf"^## {re.escape(name)}(?: `Beta`)?\s*$")
    start = next((i for i, l in enumerate(lines) if heading.match(l)), None)
    if start is None:
        fail(source, f"no '## {name}' heading on the page")
    end = next((i for i in range(start + 1, len(lines)) if lines[i].startswith("## ") or lines[i] == "---"), len(lines))
    while end > start and not lines[end - 1].strip():
        end -= 1
    return lines[:end] + [""] + block + [""] + lines[end:]


def apply(ctx, out):
    for data_file in sorted(HISTORY.glob("*.json")):
        page = out / f"{data_file.stem}.md"
        if not page.exists():
            fail(data_file.name, "no such page")
        lines = page.read_text().split("\n")
        for name, events in json.loads(data_file.read_text())["entries"].items():
            if not events:
                continue
            if name == "_page":
                lines = insert_whole_page(lines, ["## History", ""] + table(ctx, events, data_file.name))
            else:
                lines = insert_entry(lines, name, ["### History", ""] + table(ctx, events, data_file.name), data_file.name)
        page.write_text("\n".join(lines))
