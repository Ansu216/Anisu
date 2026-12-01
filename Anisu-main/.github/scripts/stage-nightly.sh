#!/usr/bin/env bash
#
# Stage the nightly build onto a fresh directory, ready to be pushed to the
# `apk-nightly` branch by `push-nightly.sh`.
#
# Used by `.github/workflows/apk-nightly.yml`. The release and the debug APK are
# built in parallel and published **together**: the single `publish` job downloads both
# artifacts (`artifacts/apk-release/` and `artifacts/apk-debug/`) and this script puts
# whichever of them exist on the branch in one commit. If one build failed, only the
# other APK is staged, and nightly.json lists exactly what is there.
#
# Usage: stage-nightly.sh <output-directory>
#
# Reads these from the environment (set by the workflow):
#
#   VARIANT            both | release | debug (informational)
#   VERSION_NAME, VERSION_CODE, ISO   the version computed by the `plan` job
#   GITHUB_SHA, GITHUB_RUN_ID         written into nightly.json
#

set -euo pipefail

STAGE="${1:?usage: stage-nightly.sh <output-directory>}"
: "${VERSION_NAME:?VERSION_NAME is required}"
: "${VERSION_CODE:?VERSION_CODE is required}"
: "${ISO:?ISO is required}"

mkdir -p "$STAGE"

# `download-artifact@v4` puts each artifact in a folder named after it.
RELEASE_APK="$(find artifacts -type f -path '*apk-release*' -name '*.apk' | head -1 || true)"
DEBUG_APK="$(find artifacts -type f -path '*apk-debug*' -name '*.apk' | head -1 || true)"
if [ -z "$RELEASE_APK" ] && [ -z "$DEBUG_APK" ]; then
  echo "::error::No APK artifact was found."
  exit 1
fi
if [ -n "$RELEASE_APK" ]; then cp "$RELEASE_APK" "$STAGE/Ansu-nightly.apk"; fi
if [ -n "$DEBUG_APK" ]; then cp "$DEBUG_APK" "$STAGE/Ansu-nightly-debug.apk"; fi

# nightly.json lists exactly the APKs the branch now carries. The in-app updater
# reads `apk`, which is always the release build; `apkDebug` is informational.
python3 - "$STAGE" "$VERSION_NAME" "$VERSION_CODE" "$ISO" "$GITHUB_SHA" "$GITHUB_RUN_ID" <<'PY'
import json
import os
import sys

stage, name, code, iso, sha, run = sys.argv[1:7]
manifest = {
    "app": "Anisu",
    "package": "com.ansu.anime",
    "versionName": name,
    "versionCode": int(code),
    "builtAt": iso,
    "commit": sha,
    "runId": run,
}
if os.path.exists(os.path.join(stage, "Ansu-nightly.apk")):
    manifest["apk"] = "Ansu-nightly.apk"
if os.path.exists(os.path.join(stage, "Ansu-nightly-debug.apk")):
    manifest["apkDebug"] = "Ansu-nightly-debug.apk"

with open(os.path.join(stage, "nightly.json"), "w", encoding="utf-8", newline="\n") as handle:
    handle.write(json.dumps(manifest, indent=2) + "\n")
PY

# The changelog and the base version ship with every nightly, so anyone downloading
# the branch can see exactly what changed and which release this build came from.
cp CHANGELOG.md "$STAGE/CHANGELOG.md"
cp version.txt "$STAGE/version.txt"

cat > "$STAGE/README.md" <<'MD'
# Anisu — nightly APK

[![Download the release APK](https://img.shields.io/badge/Download-Ansu--nightly.apk-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://raw.githubusercontent.com/Ansu216/Anisu/apk-nightly/Ansu-nightly.apk)
[![Download the debug APK](https://img.shields.io/badge/Download-Ansu--nightly--debug.apk-FF6D00?style=for-the-badge&logo=android&logoColor=white)](https://raw.githubusercontent.com/Ansu216/Anisu/apk-nightly/Ansu-nightly-debug.apk)

This branch is **generated automatically** by the
[`Anisu Nightly APK`](../actions/workflows/apk-nightly.yml) workflow.
Every run replaces the branch with the newest build. The release and the debug
APK are published together, in one commit, once both builds are done.

| File | Description |
|---|---|
| `Ansu-nightly.apk` | Signed **release** build (smaller, minified, R8). |
| `Ansu-nightly-debug.apk` | Signed **debug** build (easier to read stack traces). |
| `nightly.json` | Version / build metadata for this run. |
| `CHANGELOG.md` | The changelog at this build's commit — what changed, newest first. |
| `version.txt` | The version, version code and channel this nightly was cut from. |
| `fix-report.json` | What the last `fix.zip` changed (commit, author, files). |
| `fix-report.md` | The same report, readable on this page. |

The `fix-report.*` files are written when a `fix.zip` was extracted into
the project and this build was made from the commit it produced. A build
that is not an extraction keeps the previous report, so it describes the
last fix that landed rather than disappearing on the next hourly build.

**Do not commit to this branch by hand — it is overwritten on every run.**

## Install

Download `Ansu-nightly.apk` on your phone and open it. Android will ask
you to allow installing unknown apps for your browser/file manager.

Both APKs are signed with the same key, so each nightly installs as a
normal upgrade over the previous one (no uninstall needed).
MD

ls -la "$STAGE"
