import re
from pathlib import Path
from site_model import Page

LOGS = Path(__file__).resolve().parents[3] / "Changelogs"


def version_key(match):
    beta = int(match[2]) if match[2] else 10_000  # a full release sorts above its betas
    return (*map(int, match[1].split(".")), beta)


def pages(ctx):
    out = [Page("Changelog", "Release notes for each version of ExtraBiomes, newest first. Built from the `docs/Changelogs/` folder in the repository.")]
    for edition, pattern in [("Java", r"Java-v([\d.]+)(?:-beta-?(\d+))?\.md"), ("Bedrock", r"Bedrock-([\d.]+)(?:-beta-?(\d+))?\.md")]:
        lines = {}
        for f in LOGS.iterdir():
            m = re.fullmatch(pattern, f.name)
            if m:
                lines.setdefault(".".join(m[1].split(".")[:2]), []).append((version_key(m), f))
        out.append(Page(f"{edition} Changelog", f"Release notes for {edition} Edition.", "Changelog", order=0 if edition == "Java" else 1))
        ordered = sorted(lines, key=lambda v: tuple(map(int, v.split("."))), reverse=True)
        for i, line in enumerate(ordered):
            body = []
            for _, f in sorted(lines[line], reverse=True):
                text = f.read_text().strip()
                # A fixed height distorts images once GitHub shrinks them to fit the page.
                text = re.sub(r"<img\b[^>]*>", lambda m: re.sub(r'\s+(?:height|width)="[^"]*"', "", m[0]).replace("<img", '<img width="100%"', 1), text)
                text = re.sub(r"^(#{1,4}) ", r"##\1 ", text, flags=re.M)  # nest under the version heading
                body += [f"## {f.stem.split('-', 1)[1].removeprefix('v')}", "", text, ""]
            out.append(Page(f"{edition} {line}", "\n".join(body), f"{edition} Changelog", order=i))
    return out
