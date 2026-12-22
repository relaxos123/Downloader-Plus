#!/bin/bash
# Vytvoří zdrojový balík k vydání APK (GPLv3 § 6).
# Použití: bash tools/make-source-bundle.sh [vystupni.tar.gz]
# Archivy se stahují do .source-cache (lze změnit proměnnou SOURCE_CACHE)
# a ověřují se podle SOURCE_MANIFEST.tsv a pevně zadaných SHA-256 níže.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
VER="$(sed -n 's/^versionName=//p' "$ROOT/standalone/app.properties" | head -1)"
VER="${VER:-1.1}"
OUT="${1:-$ROOT/../Downloader-Plus-${VER}-sources.tar.gz}"
CACHE="${SOURCE_CACHE:-$ROOT/.source-cache}"
mkdir -p "$CACHE"

WORK="$(mktemp -d)"
trap 'rm -rf "$WORK"' EXIT
NAME="Downloader-Plus-${VER}-sources"
STAGE="$WORK/$NAME"
mkdir -p "$STAGE/app" "$STAGE/upstream" "$STAGE/extra"

fetch() {
    local url="$1" out="$2" sha="${3:-}"
    if [ ! -s "$out" ]; then
        echo "Stahuji: $url"
        curl -fLsS --retry 3 --connect-timeout 20 --max-time 900 -o "$out.part" "$url"
        mv "$out.part" "$out"
    fi
    if [ -n "$sha" ]; then
        local got
        got="$(sha256sum "$out" | cut -d' ' -f1)"
        if [ "$got" != "$sha" ]; then
            echo "CHYBA SHA-256: $out (získáno $got, očekáváno $sha)" >&2
            exit 1
        fi
    fi
}

# 1. Upstream archivy Termux balíčků podle manifestu
{
    read -r _header
    while IFS=$'\t' read -r pkg ver lic url sha recipe; do
        [ -z "${pkg:-}" ] && continue
        case "$url" in
            http*) ;;
            *) continue ;;
        esac
        case "$pkg" in
            libc++) continue ;;
        esac
        dir="$STAGE/upstream/$pkg"
        mkdir -p "$dir"
        fn="$(printf '%s' "$url" | sed 's|?.*||; s|/$||; s|.*/||')"
        case "$url" in
            */download) fn="$pkg-${ver}.tar.gz" ;;
        esac
        cf="$CACHE/$pkg--$fn"
        fetch "$url" "$cf" "$sha"
        cp "$cf" "$dir/$fn"
    done
} < "$ROOT/SOURCE_MANIFEST.tsv"

# 2. Ostatní zdroje (pevné SHA-256)
fetch_extra() {
    local name="$1" url="$2" sha="$3"
    fetch "$url" "$CACHE/$name" "$sha"
    cp "$CACHE/$name" "$STAGE/extra/$name"
}
fetch_extra termux-beeaa5a6.tar.gz https://github.com/termux/termux-packages/archive/beeaa5a6f73d66891198bbd8ac22a5105d42461f.tar.gz d3f4c71781a3cda649f1e528f0a668729bfe0c1d5ecd0f3db4759259b11d181a
fetch_extra termux-c855a09b4c.tar.gz https://github.com/termux/termux-packages/archive/c855a09b4c.tar.gz 52f29e955cc7026058926eb1686af21581d7e6d6e2b03fae45a4a916f8dc83c7
fetch_extra yt-dlp-2026.12.12.tar.gz https://github.com/yt-dlp/yt-dlp/archive/refs/tags/2026.12.12.tar.gz 9f25064286484d81800b326fce0487eff004a2442fef15b353beb1bcdbcb4fec
fetch_extra yt-dlp-2026.12.12 https://github.com/yt-dlp/yt-dlp/releases/download/2026.12.12/yt-dlp 64dc23fcd1838b1c085d20b4e60c63add7d8847f93348f58f28dc91ddf9a07cf
fetch_extra mutagen-1.47.0.tar.gz https://files.pythonhosted.org/packages/source/m/mutagen/mutagen-1.47.0.tar.gz 719fadef0a978c31b4cf3c956261b3c58b6948b32023078a2117b1de09f0fc99
fetch_extra pycryptodome-3.23.0.tar.gz https://files.pythonhosted.org/packages/source/p/pycryptodome/pycryptodome-3.23.0.tar.gz 447700a657182d60338bab09fdb27518f8856aecd80ae4c6bdddb67ff5da44ef
fetch_extra quickjs-2025-04-26.tar.xz https://bellard.org/quickjs/quickjs-2025-04-26.tar.xz 2f20074c25166ef6f781f381c50d57b502cb85d470d639abccebbef7954c83bf
# youtubedl-android: do balíku jen zdrojový kód a návody bez předbinárních jniLibs
fetch https://github.com/yausername/youtubedl-android/archive/refs/tags/0.18.1.tar.gz "$CACHE/youtubedl-android-0.18.1.tar.gz" 08833449d671142c34325203cbfcca31c4fa668a0c4b8c0c31a2e4354ce11b98
mkdir -p "$STAGE/extra/youtubedl-android-0.18.1"
python3 -I - "$CACHE/youtubedl-android-0.18.1.tar.gz" "$STAGE/extra/youtubedl-android-0.18.1" <<'PYEOF'
import sys, tarfile
src, dst = sys.argv[1], sys.argv[2]
with tarfile.open(src) as archive:
    keep = []
    for member in archive.getmembers():
        parts = member.name.split('/')
        if len(parts) <= 1 or 'jniLibs' in parts:
            continue
        member.name = '/'.join(parts[1:])
        keep.append(member)
    archive.extractall(dst, members=keep, filter='data')
PYEOF

# 3. Zdrojový kód aplikace (bez .git, sestavení, APK a závislostí)
( cd "$ROOT" && tar -cf - \
    --exclude 'standalone/build' --exclude 'standalone/build/*' --exclude 'standalone/build-*/*' \
    --exclude '*.apk' --exclude '*.idsig' --exclude '*.jks' --exclude '*.aar' \
    standalone licenses tools SOURCE_MANIFEST.tsv SOURCES.md THIRD_PARTY_NOTICES.md LICENSE README.md ) \
  | ( cd "$STAGE/app" && tar -xf - )

cat > "$STAGE/README-SOURCES.md" <<EOF
# Downloader Plus ${VER} – zdrojový balík

Tento archiv obsahuje zdroje k vydání APK Downloader Plus ${VER} (balíček \`com.buddyapps.downloaderplus\`) pro splnění povinností GPLv3 a dalších licencí.

- \`app/\` – vlastní zdrojový kód aplikace a dokumentace (licence GPL-3.0-or-later, viz \`app/LICENSE\`, \`app/THIRD_PARTY_NOTICES.md\`, \`app/SOURCES.md\`).
- \`upstream/\` – upstream archivy jednotlivých knihoven podle \`app/SOURCE_MANIFEST.tsv\` (FFmpeg 7.1.1, Python 3.12.11, OpenSSL 3.5.2, knihovny pro FFmpeg a Python).
- \`extra/\` – recepty Termux (\`termux-packages\` commity \`beeaa5a6\` a \`c855a09b4c\`), zdrojový kód a návody \`youtubedl-android\` 0.18.1 (bez předbinárních \`jniLibs\`), \`yt-dlp\` 2026.12.12 včetně release archivu s \`yt_dlp_ejs\`, QuickJS 2025-04-26, mutagen 1.47.0, PyCryptodome 3.23.0.

Sestavení aplikace je popsané v \`app/standalone/README.md\` (skript \`build-source.sh\`, případně \`tools/make-source-bundle.sh\`). Nativní runtime se staví pomocí Termux receptů z archivů v \`extra/\` (postup \`BUILD_FFMPEG.md\` a \`BUILD_PYTHON.md\` v \`youtubedl-android-0.18.1\`), konfigurační volby FFmpeg jsou v \`app/SOURCES.md\`.

\`libc++_shared.so\` pochází z Android NDK r28c (Apache-2.0 WITH LLVM-exception); jeho zdrojový archiv se nepřikládá, protože licence nevyžaduje dodání zdrojů. Odkaz: https://dl.google.com/android/repository/android-ndk-r28c-linux.zip

Kontrolní součty všech souborů v tomto balíku jsou v \`checksums.sha256\`.
EOF

# 4. Kontrolní součty
(
    cd "$STAGE"
    find . -type f ! -name checksums.sha256 -exec sha256sum {} + | sort -k2 > checksums.sha256
)

# 5. Zabaleni
mkdir -p "$(dirname "$OUT")"
tar -czf "$OUT" -C "$WORK" "$NAME"
echo "Hotovo: $OUT ($(du -h "$OUT" | cut -f1))"
