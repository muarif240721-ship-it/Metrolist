#!/usr/bin/env bash
set -euo pipefail

ROOT="$(git rev-parse --show-toplevel 2>/dev/null)" || {
  echo "ERROR: Buka terminal di dalam GitHub Codespaces repository Muvibe."
  exit 1
}
cd "$ROOT"

PATCH_NAME="muvibe-v5-glassy-update.zip"
PATCH_FILE="$ROOT/$PATCH_NAME"
SCRIPT_FILE="$ROOT/$(basename "$0")"
BRANCH="$(git branch --show-current)"

if [[ -z "$BRANCH" ]]; then
  echo "ERROR: Tidak berada pada branch Git."
  exit 1
fi
if [[ ! -f "$PATCH_FILE" ]]; then
  echo "ERROR: File $PATCH_NAME tidak ditemukan di root repository."
  exit 1
fi
if ! command -v unzip >/dev/null 2>&1; then
  echo "ERROR: Perintah unzip tidak tersedia di Codespaces."
  exit 1
fi

# Pull the upload commit made in the GitHub browser before applying the patch.
git pull --ff-only origin "$BRANCH"

if [[ -n "$(git status --porcelain)" ]]; then
  echo "ERROR: Repository memiliki perubahan lokal yang belum di-commit."
  echo "Simpan/commit perubahan tersebut terlebih dahulu, lalu jalankan script ini lagi."
  git status --short
  exit 1
fi

TMP_DIR="$(mktemp -d)"
trap 'rm -rf "$TMP_DIR"' EXIT
unzip -q "$PATCH_FILE" -d "$TMP_DIR"

if [[ ! -f "$TMP_DIR/shared/src/commonMain/kotlin/com/metrolist/shared/ui/theme/MuvibeGlassTheme.kt" ||
      ! -f "$TMP_DIR/shared/src/commonMain/composeResources/drawable/muvibe_qris.png" ]]; then
  echo "ERROR: Isi ZIP bukan paket pembaruan Muvibe V5 yang benar."
  exit 1
fi

# Copy only the versioned patch paths. Git keeps the previous state in history.
cp -a "$TMP_DIR/." "$ROOT/"
rm -f "$PATCH_FILE" "$SCRIPT_FILE"

git add -A
git diff --cached --check
git commit -m "feat: apply Muvibe V5 glass UI and QRIS support"
git push origin "$BRANCH"

echo
printf 'SUKSES: Pembaruan Muvibe V5 sudah dikirim ke branch %s.\n' "$BRANCH"
echo "Selanjutnya buka GitHub Actions dan jalankan Build Android dengan variant debug."
