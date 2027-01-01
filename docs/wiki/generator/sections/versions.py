"""Versions: what differs between Java and Bedrock, and between the Minecraft versions Java supports.

Everything here is derived: Bedrock content from the add-on's JSON, older Minecraft versions from the
origin/<version> branches, and release numbers from the git tags.
"""
import functools
import json
import re
import subprocess
import sys
from pathlib import Path

from site_model import Page

ROOT = Path(__file__).resolve().parents[4]
JAVA = "ExtraBiomes - Java/common/src/main/resources/assets/extrabiomes/lang/en_us.json"
BEDROCK = ROOT / "ExtraBiomes - Bedrock/packs/BP"
STALE = {"air_block", "mystic_stripped_log", "hopping_spore"}
JAVA_EQUIVALENT_IS_VANILLA = {"nether_gold_ore": "Java uses vanilla's Nether Gold Ore instead"}


def git(*args):
    return subprocess.run(["git", "-C", str(ROOT), *args], capture_output=True, text=True, check=True).stdout


def canonical(block_or_item):
    """One id for things the two editions split or name differently."""
    i = re.sub(r"_door_(top|bottom)(_flipped)?$", "_door", block_or_item)
    i = re.sub(r"_sapling_block$", "_sapling", i)
    i = re.sub(r"_mushroom_placed$", "_mushroom", i)
    i = re.sub(r"^(?:small_|medium_|large_)?((?:mossy_)?pebble)(?:_block)?$", r"\1", i)
    return {"goo": "goo_block"}.get(i, i)


def lang_ids(lang, *kinds):
    out = {}
    for key, name in lang.items():
        m = re.fullmatch(rf"(?:{'|'.join(kinds)})\.extrabiomes\.(\w+)", key)
        if m and m[1] not in STALE and not m[1].endswith("_spawn_egg"):
            out.setdefault(canonical(m[1]), re.sub("§.", "", name))
    return out


def bedrock_ids(*folders):
    out = set()
    for folder in folders:
        for f in (BEDROCK / folder).rglob("*.json"):
            text = re.sub(r'("(?:\\.|[^"\\])*")|//[^\n]*|/\*.*?\*/', lambda m: m[1] or "",
                          f.read_text(encoding="utf-8-sig"), flags=re.S)
            body = next(v for k, v in json.loads(text).items() if k.startswith("minecraft:"))
            namespace, _, name = body["description"]["identifier"].partition(":")
            if namespace == "extrabiomes":
                out.add(canonical(name))
    return out


def version_key(v):
    return [int(n) for n in re.findall(r"\d+", v)]


@functools.cache
def compare():
    lang = json.loads((ROOT / JAVA).read_text())
    java = lang_ids(lang, "block", "item")
    bedrock = bedrock_ids("blocks", "items")
    biomes, mobs = lang_ids(lang, "biome"), lang_ids(lang, "entity")

    refs = git("for-each-ref", "--format=%(refname:short)", "refs/remotes/origin").split()
    versions = sorted((r[7:] for r in refs if re.fullmatch(r"origin/\d+(\.\d+)+", r)), key=version_key)
    if not versions:
        print("warning: no origin/<minecraft version> branches, so older versions can't be compared", file=sys.stderr)
    tags = git("tag", "-l", "Java-v*+mc*").split()
    branches = []
    for v in versions:
        ref = f"origin/{v}"
        old = lang_ids(json.loads(git("show", f"{ref}:{JAVA}")), "block", "item")
        settings = git("show", f"{ref}:ExtraBiomes - Java/settings.gradle")
        loaders = [name for key, name in [("fabric", "Fabric"), ("neoforge", "NeoForge"), ("forge", "Forge")]
                   if re.search(rf"""^\s*include\s*\(?\s*['"]:?{key}['"]""", settings, re.M)]
        mine = [t[6:].split("+mc") for t in tags if t.endswith(f"+mc{v}")]
        def newest(beta):
            found = [m for m, _ in mine if ("beta" in m) == beta]
            return max(found, key=version_key) if found else None
        release, beta = newest(False), newest(True)
        if release and beta and version_key(beta.split("-")[0]) <= version_key(release):
            beta = None
        branches.append({"mc": v, "loaders": loaders, "release": release, "beta": beta,
                         "missing": {i: java[i] for i in java.keys() - old.keys()}})

    return {
        "java": java, "bedrock": bedrock,
        "java_only": {i: java[i] for i in java.keys() - bedrock},
        "bedrock_only": sorted(bedrock - java.keys()),
        "java_only_biomes": {i: biomes[i] for i in biomes.keys() - bedrock_ids("biomes")},
        "bedrock_only_biomes": sorted(bedrock_ids("biomes") - biomes.keys()),
        "mobs": mobs,
        "java_only_mobs": {i: mobs[i] for i in mobs.keys() - bedrock_ids("entities")
                           if not re.search(r"boat|projectile|bait", i)},
        "branches": branches,
    }


def title_case(name):
    return " ".join(w if w in ("of", "and") else w[:1].upper() + w[1:] for w in name.split())


def java_vs_bedrock(ctx, c):
    out = ["ExtraBiomes is a mod on Java and an add-on on Bedrock. Most of it is the same on both; this page lists what isn't.",
           "", "This compares the current code of each, so it includes things that are still in beta.", "",
           "## Biomes", ""]
    if c["java_only_biomes"]:
        out += ["Only on Java:", ""]
        for name in sorted(c["java_only_biomes"].values()):
            beta = any(b["name"] == name and b.get("beta") for b in ctx.data["biomes"]) if isinstance(ctx.data["biomes"], list) else False
            out.append(f"- [{name}]({ctx.link(name)})" + (" `Beta`" if beta else ""))
    else:
        out.append("Both editions have the same biomes.")
    if c["bedrock_only_biomes"]:
        out += ["", "Only on Bedrock:", ""] + [f"- `extrabiomes:{i}`" for i in c["bedrock_only_biomes"]]

    out += ["", "## Mobs", ""]
    if c["java_only_mobs"]:
        out += ["Only on Java:", ""] + [f"- {n}" for n in sorted(c["java_only_mobs"].values())]
    else:
        out.append("Both editions have the same mobs.")

    out += ["", "## Blocks and items only on Java", ""]
    left = dict(c["java_only"])
    categories = [("Larch wood set", r"(^|_)larch_"), ("Shelves", r"_shelf$"), ("Hanging signs", r"_hanging_sign$"),
                  ("Signs", r"_sign$"), ("Buttons", r"_button$"), ("Pressure plates", r"_pressure_plate$"), ("Other", r"")]
    out += ["<table>", "<tr><th>Category</th><th>Blocks and items</th></tr>"]
    for label, pattern in categories:
        ids = sorted((i for i in left if re.search(pattern, i)), key=lambda i: left[i])
        if ids:
            icons_ = " ".join(ctx.icon(f"extrabiomes:{i}", title_case(left[i])) for i in ids)
            names = ", ".join(title_case(left[i]) for i in ids)
            out.append(f"<tr><td><b>{label}</b></td><td>{icons_}<br><sub>{names}</sub></td></tr>")
        for i in ids:
            del left[i]
    out += ["</table>", "", "## Blocks and items only on Bedrock", ""]
    if c["bedrock_only"]:
        for i in c["bedrock_only"]:
            note = JAVA_EQUIVALENT_IS_VANILLA.get(i)
            out.append(f"- `extrabiomes:{i}`" + (f" ({note})" if note else ""))
    else:
        out.append("None.")
    out += ["", "## Release history", "",
            f"The editions are versioned separately. See the [Java changelog]({ctx.link('Java Changelog')}) "
            f"and the [Bedrock changelog]({ctx.link('Bedrock Changelog')})."]
    return "\n".join(out)


def version_notes_from_changelogs():
    found = []
    mc = r"(?:1\.2\d(?:\.\d+)?|26\.\d(?:\.\d+)?)"
    files = sorted((ROOT / "docs/Changelogs").glob("Java-*.md"), key=lambda p: version_key(p.stem))
    for f in files:
        for line in f.read_text().splitlines():
            if re.match(r"\s*[-*] (?!Fabric \()", line) and re.search(rf"\b(?:on|in|for) (?:Minecraft )?{mc}|\b{mc} and (?:older|newer|below|above|up)", line):
                found.append((f.stem.removeprefix("Java-"), re.sub(r"^\s*[-*] ", "", line)))
    return found


def minecraft_versions(ctx, c):
    out = ["The Java mod is built separately for each Minecraft version. This is what you get on each one, newest first.", "",
           "| Minecraft | Loaders | Latest release | Newer beta | Differences from the newest version |",
           "|---|---|---|---|---|"]
    for b in reversed(c["branches"]):
        missing = b["missing"]
        if not missing:
            diff = "Same blocks and items"
        elif all(i.endswith("_shelf") for i in missing):
            diff = "No shelves"
        else:
            diff = "Missing: " + ", ".join(sorted(map(title_case, missing.values())))
        out.append(f"| **{b['mc']}** | {', '.join(b['loaders'])} | {b['release'] or 'None yet'} | {b['beta'] or ''} | {diff} |")
    out += ["", "The differences column compares the blocks and items in each version's code. "
                "A version can have something in its code that has only shipped in a beta so far."]
    notes = version_notes_from_changelogs()
    if notes:
        out += ["", "## Version-specific changes", "",
                "Changes from the changelogs that only applied to some Minecraft versions.", ""]
        out += [f"- **{release}:** {text}" for release, text in notes]
    return "\n".join(out)


def page_notes(ctx):
    """Callouts for the top of pages in other sections."""
    c = compare()
    out = {}
    for name in c["java_only_biomes"].values():
        out[name] = ["**Java only.** This biome isn't in the Bedrock add-on."]
    for g in ctx.data["groups"]:
        blocks = {canonical(b["id"].split(":")[-1]): b["name"] for s in g["sections"] for b in s["blocks"]}
        only = [i for i in blocks if i in c["java_only"]]
        lines = []
        if only and len(only) == len(blocks):
            lines.append("**Java only.** None of these are in the Bedrock add-on.")
        elif only:
            lines.append("**Java only:** " + ", ".join(sorted(title_case(blocks[i]) for i in only)) + ".")
        without = {}
        for b in c["branches"]:
            for i in blocks.keys() & b["missing"].keys():
                without.setdefault(i, []).append(b["mc"])
        by_versions = {}
        for i, vs in without.items():
            by_versions.setdefault(tuple(vs), []).append(title_case(blocks[i]))
        for vs, names in by_versions.items():
            where = f"Minecraft {vs[-1]} or older" if list(vs) == [b["mc"] for b in c["branches"][:len(vs)]] else "Minecraft " + ", ".join(vs)
            lines.append(f"**Not on {where}:** " + ", ".join(sorted(names)) + ".")
        if lines:
            out[g["title"]] = lines
    return out


def pages(ctx):
    c = compare()
    body = ["ExtraBiomes is available for both editions of Minecraft, and for a range of Java versions. "
            "Pages elsewhere on the wiki describe the newest Java version, and say at the top if something is different on another.", "",
            f"- **[Java vs Bedrock]({ctx.link('Java vs Bedrock')})**: what each edition has that the other doesn't",
            f"- **[Minecraft versions]({ctx.link('Minecraft Versions')})**: loaders, latest release and differences for each Java version"]
    return [Page("Versions", "\n".join(body)),
            Page("Java vs Bedrock", java_vs_bedrock(ctx, c), "Versions", order=1),
            Page("Minecraft Versions", minecraft_versions(ctx, c), "Versions", order=2)]
