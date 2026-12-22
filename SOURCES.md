# Downloader Plus – zdroje přibalených komponent

Tento dokument slouží k doložení původu a zdrojů přibalených součástí (GPLv3 § 6 a informace k dalším licencím). Rozbor licencí je v `THIRD_PARTY_NOTICES.md`.

## Co se přibaluje a odkud

`standalone/package.py` stahuje z Maven Central dva balíky `io.github.junkfood02.youtubedl-android` verze 0.18.1:

- `library-0.18.1.aar` SHA-256 `579b5fb480892b1abc2b218c2089699d52759cc8d7ba256bf876453f0365faef`
  - `jni/arm64-v8a/libpython.so` (spouštěč)
  - `jni/arm64-v8a/libpython.zip.so` (Python 3.12.11 + Termux knihovny + mutagen + PyCryptodome)
  - `jni/arm64-v8a/libqjs.so` (QuickJS 2025-04-26)
- `ffmpeg-0.18.1.aar` SHA-256 `0a87ffa6cf912b0fe76c1a99b9107f543ee2f247935fae2c71f0822eb7bc5f49`
  - `jni/arm64-v8a/libffmpeg.so` (ffmpeg 7.1.1)
  - `jni/arm64-v8a/libffmpeg.zip.so` (FFmpeg 7.1.1 + externí knihovny)
  - `jni/arm64-v8a/libffprobe.so` (ffprobe 7.1.1)

Dále `package.py` stahuje `yt-dlp` 2026.12.12 z GitHub Releases:

- https://github.com/yt-dlp/yt-dlp/releases/download/2026.12.12/yt-dlp
- SHA-256 `64dc23fcd1838b1c085d20b4e60c63add7d8847f93348f58f28dc91ddf9a07cf`
- zdrojový kód: https://github.com/yt-dlp/yt-dlp/tree/0a046790f7f0bbf3b8e8e5d518ed3e1d4f7beb2e (tag `2026.12.12`)

Java/Kotlin části obou AAR se nepoužívají – aplikace má vlastní zdrojový kód v `standalone/java`.

## Termux recepty a upstream zdroje

Nativní runtime v obou AAR byl sestaven z Termux balíčků. Odpovídající recepty odpovídají snímku repozitáře `termux/termux-packages` k commitu `beeaa5a6` (24. 9. 2025) a pro libexpat 2.7.3 commitu `c855a09b4c` (25. 9. 2025). V tomto snímku jsou ověřené verze:

- `packages/ffmpeg/build.sh` – FFmpeg 7.1.1, revision 6
- `packages/python/build.sh` – Python 3.12.11, revision 1
- `packages/openssl/build.sh` – OpenSSL 3.5.2
- `packages/glib/build.sh` – GLib 2.86.0
- `packages/libexpat/build.sh` – libexpat 2.7.3 (commit `c855a09b4c`)

Přesný strojově čitelný seznam všech zdrojových archivů, jejich SHA-256 a odpovídajících receptů je v `SOURCE_MANIFEST.tsv` (70 řádků, z toho 4 balíčky jsou přímo součástí `termux-packages` a u `libc++` je uveden jen odkaz na NDK r28c, protože jde o Apache-2.0 bez povinnosti přikládat zdroj).

Postup získání zdrojů:

```sh
git clone https://github.com/termux/termux-packages.git
cd termux-packages
git checkout beeaa5a6   # pro libexpat 2.7.3 pak c855a09b4c
```

Zdrojový balík k vydání lze připravit skriptem `tools/make-source-bundle.sh`, který ověří všechny archivy podle `SOURCE_MANIFEST.tsv` a vytvoří `Downloader-Plus-<verze>-sources.tar.gz`.

Konkrétní recepty a upstream tarbally (s SHA-256 v `TERMUX_PKG_SHA256`):

- FFmpeg: https://www.ffmpeg.org/releases/ffmpeg-7.1.1.tar.xz (SHA-256 `733984395e0dbbe5c046abda2dc49a5544e7e0e1e2366bba849222ae9e3a03b1`)
- Python: https://www.python.org/ftp/python/3.12.11/Python-3.12.11.tar.xz (SHA-256 `c30bb24b7f1e9a19b11b55a546434f74e739bb4c271a3e3a80ff4380d49f7adb`)
- OpenSSL: https://github.com/openssl/openssl/releases/download/openssl-3.5.2/openssl-3.5.2.tar.gz (SHA-256 `c53a47e5e441c930c3928cf7bf6fb00e5d129b630e0aa873b08258656e7345ec`)
- GLib: https://download.gnome.org/sources/glib/2.86/glib-2.86.0.tar.xz (SHA-256 `b5739972d737cfb0d6fd1e7f163dfe650e2e03740bb3b8d408e4d1faea580d6d`)

Další balíčky přítomné v runtime (jejich recepty a upstream URL jsou v `packages/*/build.sh` ve stejném snímku):

- FFmpeg závislosti: `fontconfig`, `freetype`, `fribidi`, `game-music-emu`, `harfbuzz`, `libaom`, `libandroid-glob`, `libandroid-stub`, `libass`, `libbluray`, `libbz2`, `libdav1d`, `libgnutls`, `libiconv`, `liblzma`, `libmp3lame`, `libopencore-amr`, `libopenmpt`, `libopus`, `librav1e`, `libsoxr`, `libsrt`, `libssh`, `libtheora`, `libv4l`, `libvidstab`, `libvmaf`, `libvo-amrwbenc`, `libvorbis`, `libvpx`, `libwebp`, `libx264`, `libx265`, `libxml2`, `libzimg`, `libzmq`, `littlecms`, `ocl-icd`, `rubberband`, `svt-av1`, `xvidcore`, `zlib`, `gmp`, `nettle`, `libidn2`, `libunistring`, `fftw`, `libpcre2`, `brotli`, `glib`, `libpng`, `graphite2`, `libsodium`, `mpg123`, `libogg`, `libsamplerate`, `libudfread`, `libffi`.
- Python runtime: `openssl`, `libffi`, `libexpat`, `libsqlite`, `zlib`, `bzip2`, `xz`, `libandroid-support`, `libandroid-posix-semaphore`, `libcrypt`, `gdbm`, `readline`, `ncurses`, `ncurses-ui-libs`, `liblzma`.
- Python balíčky: `mutagen` 1.47.0 (https://github.com/quodlibet/mutagen), `PyCryptodome` 3.23.0 (https://github.com/Legrandin/pycryptodome).
- QuickJS 2025-04-26: https://bellard.org/quickjs/ (`quickjs-2025-04-26.tar.xz`), sestavení a předbinárky `libqjs.so` pocházejí z projektu youtubedl-android (https://github.com/yausername/youtubedl-android, tag `0.18.1`).
- `yt-dlp-ejs` 0.9.0 je součástí oficiálního release archivu yt-dlp; zdrojový generátor je https://github.com/yt-dlp/ejs.

## Konfigurace sestavení FFmpeg (převzato z binárky)

FFmpeg 7.1.1 byl sestaven s NDK r28c (API 24) pro `aarch64`/Android s těmito volbami:

```
--arch=aarch64 --as=aarch64-linux-android-clang --cc=aarch64-linux-android-clang
--cxx=aarch64-linux-android-clang++ --nm=llvm-nm --ar=llvm-ar --ranlib=llvm-ranlib
--strip=llvm-strip --cross-prefix=aarch64-linux-android-
--disable-indevs --disable-outdevs --enable-indev=lavfi --disable-static
--disable-symver --enable-cross-compile --enable-gnutls --enable-gpl
--enable-version3 --enable-jni --enable-lcms2 --enable-libaom --enable-libass
--enable-libbluray --enable-libdav1d --enable-libfontconfig --enable-libfreetype
--enable-libfribidi --enable-libgme --enable-libharfbuzz --enable-libmp3lame
--enable-libopencore-amrnb --enable-libopencore-amrwb --enable-libopenmpt
--enable-libopus --enable-librav1e --enable-librubberband --enable-libsoxr
--enable-libsrt --enable-libssh --enable-libsvtav1 --enable-libtheora
--enable-libv4l2 --enable-libvidstab --enable-libvmaf --enable-libvo-amrwbenc
--enable-libvorbis --enable-libvpx --enable-libwebp --enable-libx264
--enable-libx265 --enable-libxml2 --enable-libxvid --enable-libzimg
--enable-libzmq --enable-mediacodec --enable-opencl --enable-shared
--prefix=/data/data/com.termux/files/usr --target-os=android
--extra-libs=-landroid-glob --disable-vulkan --enable-neon --disable-libfdk-aac
```

`--enable-gpl --enable-version3` a použití GPL knihoven (`x264`, `x265`, `xvidcore`, `vidstab`, `rubberband`, `fftw`) činí z kombinovaného díla FFmpeg celek pod GPL-3.0-or-later.

## Povinnosti při vydání APK

Při každém veřejném vydání APK s těmito součástmi je vhodné:

1. Přiložit k GitHub Release zdrojový balík s vlastním kódem (tento repozitář), recepty Termux (`termux-packages` snímek) a upstream tarbally / odkazy na ně.
2. Zachovat v repozitáři `LICENSE`, `THIRD_PARTY_NOTICES.md`, `SOURCES.md` a adresář `licenses/`.
3. Uvést v poznámkách k vydání, že aplikace obsahuje FFmpeg pod GPLv3 a odkud lze získat zdrojový kód.

Tento dokument a `THIRD_PARTY_NOTICES.md` jsou připraveny k doplnění do veřejného repozitáře před zveřejněním.
