#!/usr/bin/env bash
set -euo pipefail

ARCHIVE="${1:-Muvibe-source-v1.0.0-final.zip}"
ROOT="$(git rev-parse --show-toplevel 2>/dev/null)" || {
  echo "Run this script from inside the cloned Muvibe GitHub repository." >&2
  exit 1
}
BRANCH="$(git -C "$ROOT" branch --show-current)"
if [[ -z "$BRANCH" ]]; then
  echo "No active branch is checked out. Check out the branch you want to update first." >&2
  exit 1
fi
if [[ ! -f "$ROOT/$ARCHIVE" ]]; then
  echo "Cannot find $ARCHIVE in the repository root." >&2
  exit 1
fi

# Do not overwrite any user work. The source archive and this helper script are the only allowed untracked files.
while IFS= read -r -d '' entry; do
  status="${entry:0:2}"
  path="${entry:3}"
  if [[ "$path" == "$ARCHIVE" || "$path" == "integrate-muvibe-source.sh" ]]; then
    continue
  fi
  echo "Working tree contains another change ($status $path). Commit, stash or remove it before continuing." >&2
  exit 1
done < <(git -C "$ROOT" status --porcelain -z)

TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT
cp "$ROOT/$ARCHIVE" "$TMP/source.zip"
unzip -q "$TMP/source.zip" -d "$TMP/source"

for required in settings.gradle.kts gradle.properties androidApp/build.gradle.kts shared/src/commonMain/composeResources/values-in/strings.xml; do
  if [[ ! -f "$TMP/source/$required" ]]; then
    echo "The archive is missing required source file: $required" >&2
    exit 1
  fi
done

# Keep the repository's real Git submodule checkouts; their contents are tracked by gitlinks.
git -C "$ROOT" submodule update --init --recursive
rsync -a --delete \
  --exclude='.git/' \
  --exclude='metroproto/' \
  --exclude='opusDecoder/src/main/jni/libopus/' \
  --exclude='integrate-muvibe-source.sh' \
  "$TMP/source/" "$ROOT/"

git -C "$ROOT" add -A
if git -C "$ROOT" diff --cached --quiet; then
  echo "No source changes to commit."
  exit 0
fi

git -C "$ROOT" commit -m "Prepare Muvibe 1.0.0 Android source"
git -C "$ROOT" push origin "$BRANCH"
echo "Muvibe source was committed and pushed to branch: $BRANCH"
