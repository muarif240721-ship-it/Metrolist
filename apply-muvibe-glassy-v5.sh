#!/usr/bin/env bash
set -euo pipefail

ROOT="$(git rev-parse --show-toplevel 2>/dev/null)" || {
  echo "ERROR: Buka terminal dari dalam repository Muvibe di GitHub Codespaces." >&2
  exit 1
}
PATCH_NAME="muvibe-glassy-v5-update.zip"
SCRIPT_NAME="$(basename "$0")"
PATCH_FILE="$ROOT/$PATCH_NAME"
BRANCH="$(git -C "$ROOT" branch --show-current)"

if [[ -z "$BRANCH" ]]; then
  echo "ERROR: Tidak ada branch Git aktif." >&2
  exit 1
fi
if [[ ! -f "$PATCH_FILE" ]]; then
  echo "ERROR: $PATCH_NAME tidak ditemukan di root repository." >&2
  exit 1
fi
if ! command -v unzip >/dev/null 2>&1; then
  echo "ERROR: Perintah unzip tidak tersedia." >&2
  exit 1
fi

# Ambil commit terbaru terlebih dahulu. File patch dan script yang baru diunggah
# diizinkan tetap untracked; perubahan lain tidak akan ditimpa.
git -C "$ROOT" pull --ff-only origin "$BRANCH"
while IFS= read -r -d '' entry; do
  path="${entry:3}"
  if [[ "$path" == "$PATCH_NAME" || "$path" == "$SCRIPT_NAME" ]]; then
    continue
  fi
  echo "ERROR: Ada perubahan lain di working tree: $path" >&2
  echo "Commit atau simpan perubahan itu dahulu, lalu jalankan script kembali." >&2
  git -C "$ROOT" status --short
  exit 1
done < <(git -C "$ROOT" status --porcelain -z)

TMP_DIR="$(mktemp -d)"
trap 'rm -rf "$TMP_DIR"' EXIT
unzip -q "$PATCH_FILE" -d "$TMP_DIR"

for required in \
  "shared/src/commonMain/kotlin/com/metrolist/shared/ui/glass/GlassyV5Core.kt" \
  "shared/src/commonMain/kotlin/com/metrolist/shared/ui/glass/GlassyV5Player.kt" \
  "shared/src/commonMain/kotlin/com/metrolist/shared/ui/glass/GlassyV5Screens.kt" \
  "shared/src/commonMain/kotlin/com/metrolist/shared/ui/glass/GlassyV5Sheets.kt" \
  "shared/build.gradle.kts" \
  "gradle.properties"; do
  if [[ ! -f "$TMP_DIR/$required" ]]; then
    echo "ERROR: Paket pembaruan tidak lengkap; file tidak ditemukan: $required" >&2
    exit 1
  fi
done

cp -a "$TMP_DIR/." "$ROOT/"
rm -f "$PATCH_FILE" "$ROOT/$SCRIPT_NAME"

git -C "$ROOT" add -A
git -C "$ROOT" diff --cached --check
if git -C "$ROOT" diff --cached --quiet; then
  echo "Tidak ada perubahan baru. Source kemungkinan sudah diperbarui."
  exit 0
fi

git -C "$ROOT" commit -m "feat: integrate Muvibe Glassy V5 live blur"
git -C "$ROOT" push origin "$BRANCH"

echo
echo "SUKSES: Integrasi Glassy V5 sudah dikirim ke branch $BRANCH."
echo "Selanjutnya jalankan workflow Android Debug di GitHub Actions."
