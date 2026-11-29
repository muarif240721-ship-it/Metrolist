#!/usr/bin/env bash
set -euo pipefail

ROOT="$(git rev-parse --show-toplevel 2>/dev/null)" || {
  echo "ERROR: Jalankan script ini dari dalam GitHub Codespace repository Muvibe." >&2
  exit 1
}
BRANCH="$(git -C "$ROOT" branch --show-current)"
if [[ -z "$BRANCH" ]]; then
  echo "ERROR: Tidak ada branch aktif. Buka branch main terlebih dahulu." >&2
  exit 1
fi

ABOUT="$ROOT/shared/src/commonMain/kotlin/com/metrolist/shared/ui/screens/AboutContent.kt"
DISCORD="$ROOT/shared/src/commonMain/kotlin/com/metrolist/shared/ui/settings/DiscordRpcEditing.kt"
if [[ ! -f "$ABOUT" || ! -f "$DISCORD" ]]; then
  echo "ERROR: Source Muvibe tidak ditemukan. Pastikan Codespace dibuka dari repository Metrolist/Muvibe." >&2
  exit 1
fi

# Avoid mixing the build fix with changes the user has already staged.
if ! git -C "$ROOT" diff --cached --quiet; then
  echo "ERROR: Ada perubahan yang sudah di-stage. Commit atau unstaging dulu agar tidak tercampur." >&2
  exit 1
fi

python3 - "$ABOUT" "$DISCORD" <<'PY'
from pathlib import Path
import sys

about = Path(sys.argv[1])
discord = Path(sys.argv[2])
a = about.read_text()
d = discord.read_text()

# Fix 1: define the contributor avatar shape helper used by AboutContent and SupportPrompt.
if "internal fun contributorShape(" not in a:
    material_import = "import androidx.compose.material3.MaterialTheme\n"
    if material_import not in a:
        raise SystemExit("Tidak menemukan titik import MaterialTheme di AboutContent.kt")
    a = a.replace(material_import, material_import + "import androidx.compose.material3.MaterialShapes\n", 1)

    icons_import = "import com.metrolist.shared.ui.icons.MetrolistIconsBrand\n"
    if icons_import not in a:
        raise SystemExit("Tidak menemukan titik import ikon di AboutContent.kt")
    a = a.replace(icons_import, icons_import + "import com.metrolist.shared.ui.utils.toPolygonShape\n", 1)

    marker = "enum class AboutCommunityLinkKind {\n"
    if marker not in a:
        raise SystemExit("Tidak menemukan lokasi untuk menambahkan contributorShape")
    helper = '''/** Material Expressive avatar shape used by contributor cards and the support prompt. */
@Composable
internal fun contributorShape(contributor: AboutContributor) =
    when (contributor.avatarShape) {
        AboutAvatarShape.COOKIE_4_SIDED -> MaterialShapes.Cookie4Sided
        AboutAvatarShape.COOKIE_6_SIDED -> MaterialShapes.Cookie6Sided
        AboutAvatarShape.COOKIE_9_SIDED -> MaterialShapes.Cookie9Sided
        AboutAvatarShape.BURST -> MaterialShapes.Sunny
        AboutAvatarShape.PUFFY_DIAMOND -> MaterialShapes.Puffy
        AboutAvatarShape.SUNNY -> MaterialShapes.Bun
        AboutAvatarShape.GEM -> MaterialShapes.Cookie7Sided
    }.toPolygonShape()

'''
    a = a.replace(marker, helper + marker, 1)

# Fix 2: the Indonesian rebrand renamed the generated resource key to *_muvibe.
d = d.replace("discord_listen_to_metrolist", "discord_listen_to_muvibe")

if "internal fun contributorShape(" not in a:
    raise SystemExit("Gagal menambahkan contributorShape")
if "discord_listen_to_metrolist" in d:
    raise SystemExit("Masih ada referensi resource lama di DiscordRpcEditing.kt")

about.write_text(a)
discord.write_text(d)
print("OK: contributorShape ditambahkan dan resource Discord disesuaikan ke Muvibe.")
PY

# Verify the renamed resource exists before committing.
if ! grep -q 'name="discord_listen_to_muvibe"' "$ROOT/shared/src/commonMain/composeResources/values/strings.xml"; then
  echo "ERROR: Resource discord_listen_to_muvibe tidak ditemukan di values/strings.xml." >&2
  exit 1
fi

git -C "$ROOT" add \
  shared/src/commonMain/kotlin/com/metrolist/shared/ui/screens/AboutContent.kt \
  shared/src/commonMain/kotlin/com/metrolist/shared/ui/settings/DiscordRpcEditing.kt

if git -C "$ROOT" diff --cached --quiet; then
  echo "Tidak ada perubahan baru untuk di-commit. Mungkin perbaikan sudah diterapkan." 
  exit 0
fi

git -C "$ROOT" commit -m "Fix Muvibe Android compile references"
git -C "$ROOT" push origin "$BRANCH"
echo "SUKSES: Perbaikan sudah dikirim ke branch $BRANCH. Periksa GitHub Actions untuk build berikutnya."
