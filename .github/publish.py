import hashlib
import json
import os
from pathlib import Path
import re
import subprocess
import sys
import tomllib
import zipfile

jar, = Path.cwd().glob("lanmei-*.jar")
with zipfile.ZipFile(jar) as z:
    if z.testzip() is not None:
        sys.exit("Damaged jar")
    meta = tomllib.loads(z.read("META-INF/neoforge.mods.toml").decode())
mod, = meta["mods"]
version = mod["version"]
if mod["modId"] != "lanmei" or not re.fullmatch(r"\d+\.\d+\.\d+", version) or jar.name != f"lanmei-{version}.jar":
    sys.exit("Wrong mod or version")
deps = {x["modId"]: x["versionRange"] for x in meta["dependencies"]["lanmei"]}
if deps.get("minecraft") != "[1.21.1]" or "neoforge" not in deps:
    sys.exit("Only NeoForge 1.21.1 is configured")
sha = hashlib.sha256(jar.read_bytes()).hexdigest()
if version == "1.0.0" and sha != "12df3728dd4ae9cc7fd0687ac78266471daf3b5ae7d5554d246be00e0a4c32d7":
    sys.exit("Wrong launch build")
print(jar.name, sha)
platform = sys.argv[1]
if platform == "check":
    sys.exit(0)

mr = platform == "modrinth"
project = os.environ["PROJECT" if mr else "CF_PROJECT"]
token = os.environ["MR_TOKEN" if mr else "CF_TOKEN"]
if not token or not re.fullmatch(r"[a-zA-Z0-9_-]+" if mr else r"\d+", project):
    sys.exit(f"Configure {platform} project ID and token in GitHub Actions settings")
title = f"Blueberry Tales {version} | NeoForge 1.21.1"
notes = Path("notes.md").read_text(encoding="utf-8")
base = "https://api.modrinth.com/v2/" if mr else "https://minecraft.curseforge.com/api/"

def request(path, payload=None):
    args = ["curl", "--silent", "--show-error", "--fail", "--max-time", "150",
            "-A", "kaze-114/lanmei (github.com/kaze-114/lanmei)", "-H", "@-"]
    if payload:
        Path("metadata.json").write_text(json.dumps(payload))
        args += ["-F", ("data" if mr else "metadata") + "=<metadata.json;type=application/json",
                 "-F", ("mod" if mr else "file") + "=@" + jar.name]
    header = ("Authorization: " if mr else "X-Api-Token: ") + token
    return json.loads(subprocess.check_output(args + [base + path], input=header.encode()))

if mr:
    for entry in request(f"project/{project}/version"):
        if entry["version_number"] == version:
            if any(f["hashes"]["sha512"] == hashlib.sha512(jar.read_bytes()).hexdigest() for f in entry["files"]):
                sys.exit(0)
            sys.exit("Version already exists with different contents")
    response = request("version", dict(project_id=project, name=title, version_number=version,
        changelog=notes, dependencies=[], game_versions=["1.21.1"], version_type="release",
        loaders=["neoforge"], featured=True, file_parts=["mod"], primary_file="mod"))
else:
    versions = request("game/versions")
    def find(name):
        result, = [v["id"] for v in versions if v["name"] == name]
        return result
    response = request(f"projects/{project}/upload-file", dict(displayName=title,
        changelog=notes, changelogType="markdown", releaseType="release",
        gameVersions=[find("1.21.1"), find("NeoForge")]))
print(platform, response["id"])

