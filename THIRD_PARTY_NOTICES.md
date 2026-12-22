# Downloader Plus – oznámení o komponentách třetích stran

Tento soubor shrnuje komponenty přibalené v sestavení aplikace Downloader Plus 1.1 (balíček `com.buddyapps.downloaderplus`). Vychází z rozboru souborů `library.aar` a `ffmpeg.aar` (verze 0.18.1, Maven Central), archivu `yt-dlp` 2026.12.12 a výsledného APK. Texty licencí jsou v adresáři `licenses/`.

Aplikace sama (zdrojový kód v `standalone/java`, prostředky v `standalone/res` včetně ikony a grafického návrhu) je dílem vlastníka projektu a je zveřejněna pod licencí **GPL-3.0-or-later** (viz `LICENSE`). Přibalené nativní knihovny a nástroje jsou šířeny pod licencemi uvedenými níže; všechny jsou slučitelné s GPLv3.

Z balíků `library.aar` a `ffmpeg.aar` se do APK vkládají pouze nativní soubory pro `arm64-v8a` a spustitelný `yt-dlp`. Java/Kotlin třídy těchto balíků se nepoužívají ani nepřibalují.

## Hlavní komponenty

| Komponenta | Verze | Licence | Zdroj |
|---|---|---|---|
| youtubedl-android (library + ffmpeg AAR) | 0.18.1 | GPL-3.0 | https://github.com/yausername/youtubedl-android (tag `0.18.1`), `io.github.junkfood02.youtubedl-android` na Maven Central |
| yt-dlp | 2026.12.12 (commit `0a046790f7f0bbf3b8e8e5d518ed3e1d4f7beb2e`) | Unlicense | https://github.com/yt-dlp/yt-dlp/releases/tag/2026.12.12 |
| yt-dlp-ejs | 0.9.0 | Unlicense | součást yt-dlp; obsahuje `astring` 1.9.0 (MIT) a `meriyah` 7.4.2 (ISC) |
| Python (runtime) | 3.12.11 | PSF-2.0 | https://www.python.org/ ; sestaveno z Termux receptu `packages/python` (commit `4661b33dee`) |
| FFmpeg (knihovny, `ffmpeg`, `ffprobe`) | 7.1.1 | GPL-3.0-or-later | https://ffmpeg.org/ ; sestaveno z Termux receptu `packages/ffmpeg` (7.1.1 revision 6, commit `de5f604e60`) s `--enable-gpl --enable-version3 --enable-libmp3lame` a dalšími volbami (viz `SOURCES.md`) |
| QuickJS (`libqjs.so`, `libquickjs.a`) | 2025-04-26 | MIT | https://bellard.org/quickjs/ |
| OpenSSL (`libssl.so.3`, `libcrypto.so.3`, `ossl-modules/legacy.so`) | 3.5.2 | Apache-2.0 | https://www.openssl.org/ |
| mutagen | 1.47.0 | GPL-2.0-or-later | https://github.com/quodlibet/mutagen |
| PyCryptodome (`Cryptodome`) | 3.23.0 | BSD-2-Clause a Public Domain | https://github.com/Legrandin/pycryptodome |

## Runtime Pythonu (soubor `libpython.zip.so`)

Python 3.12.11 (PSF-2.0) a standardní knihovna. V `site-packages` jsou pouze `mutagen` a `Cryptodome` uvedené výše. Systémové knihovny přibalené z Termux balíčků:

| Knihovna | Verze | Licence |
|---|---|---|
| libpython3.12.so | 3.12.11 | PSF-2.0 |
| libc++_shared.so | NDK r28c | Apache-2.0 WITH LLVM-exception |
| libandroid-support.so | 29 | Apache-2.0, MIT |
| libandroid-posix-semaphore.so | 0.1 | MIT |
| libffi.so | 3.4.7 | MIT |
| libexpat.so.1.11.1 | 2.7.3 | MIT |
| liblzma.so.5.8.1 | 5.8.1 | LGPL-2.1-or-later / GPL-2.0-or-later / GPL-3.0-or-later |
| libsqlite3.so.3.50.4 | 3.50.4 | Public Domain |
| libz.so.1.3.1 | 1.3.1 | Zlib |
| libbz2.so.1.0.8 | 1.0.8 | bzip2-1.0.6 |
| libncursesw.so.6.5, libtinfo, libtic, libtermcap, libmenu, libpanel, libform | 6.5 | MIT |
| libreadline.so.8.3, libhistory.so.8.3 | 8.3 | GPL-3.0-or-later |
| libgdbm.so, libgdbm_compat.so | 1.26 | GPL-3.0-or-later |
| libcrypt.so | 0.2 (Termux) | BSD-2-Clause |
| libquickjs.a (QuickJS) | 2025-04-26 | MIT |

## FFmpeg a přibalené knihovny (soubor `libffmpeg.zip.so`)

FFmpeg 7.1.1 je sestaven s `--enable-gpl --enable-version3`, proto jsou hlavní knihovny a nástroje pod **GPL-3.0-or-later**:

- libavcodec.so.61.19.101, libavdevice.so.61.3.100, libavfilter.so.10.4.100, libavformat.so.61.7.100, libavutil.so.59.39.100, libpostproc.so.58.3.100, libswresample.so.5.3.100, libswscale.so.8.3.100, `ffmpeg`, `ffprobe` – FFmpeg 7.1.1 (GPL-3.0-or-later)

Externí knihovny přibalené pro FFmpeg:

| Knihovna | Verze | Licence |
|---|---|---|
| libaom | 3.13.1 | BSD-2-Clause |
| libass | 0.17.4 | ISC |
| libbluray | 1.3.4 | LGPL-2.1-or-later |
| libbrotli (common, dec, enc) | 1.1.0 | MIT |
| libbz2 | 1.0.8 | bzip2-1.0.6 |
| libcharset (libiconv) | 1.18 | LGPL-2.1-or-later |
| libdav1d | 1.5.1 | BSD-2-Clause |
| libffi | 3.4.7 | MIT |
| libfftw3, libfftw3f, libfftw3l, libfftw3_threads, libfftw3f_threads, libfftw3l_threads | 3.3.10 | GPL-2.0-or-later |
| libfontconfig | 2.17.1 | MIT |
| libfreetype | 2.14.1 | FTL nebo GPL-2.0-or-later |
| libfribidi | 1.0.16 | LGPL-2.1-or-later |
| libgirepository-2.0, libgio-2.0, libglib-2.0, libgmodule-2.0, libgobject-2.0, libgthread-2.0 + typeliby | 2.86.0 | LGPL-2.1-or-later |
| libgme (game-music-emu) | 0.6.4 | LGPL-2.1-or-later |
| libgmp, libgmpxx | 6.3.0 | LGPL-3.0-or-later nebo GPL-2.0-or-later |
| libgnutls, libgnutls-dane, libgnutlsxx | 3.8.10 | LGPL-2.1-or-later |
| libgraphite2 | 1.3.14 | LGPL-2.1-or-later nebo MPL-2.0 nebo GPL-2.0-only |
| libharfbuzz, libharfbuzz-cairo, libharfbuzz-gobject, libharfbuzz-subset | 11.5.1 | MIT |
| libhogweed, libnettle | 3.10.2 | LGPL-3.0-or-later nebo GPL-2.0-or-later |
| libiconv | 1.18 | LGPL-2.1-or-later |
| libidn2 | 2.3.8 | LGPL-3.0-or-later nebo GPL-2.0-or-later |
| liblcms2 | 2.17 | MIT |
| liblzma | 5.8.1 | LGPL-2.1-or-later / GPL-2.0-or-later / GPL-3.0-or-later |
| libmp3lame | 3.100 | LGPL-2.0-or-later |
| libmpg123, libout123, libsyn123 | 1.33.2 | LGPL-2.1-or-later |
| libogg | 1.3.6 | BSD-3-Clause |
| libopencore-amrnb, libopencore-amrwb | 0.1.6 | Apache-2.0 |
| libopenmpt | 0.8.3 | BSD-3-Clause |
| libopus | 1.5.2 | BSD-3-Clause |
| libpcre2-8, libpcre2-16, libpcre2-32, libpcre2-posix | 10.46 | BSD-3-Clause |
| libpng16 | 1.6.50 | libpng-2.0 |
| librav1e | 0.8.1 | BSD-2-Clause |
| librubberband, librubberband-jni | 4.0.0 | GPL-2.0-or-later |
| libsamplerate | 0.2.2 | BSD-2-Clause |
| libsodium | 1.0.20 | ISC |
| libsoxr, libsoxr-lsr | 0.1.3 | LGPL-2.1-or-later |
| libsrt | 1.5.4 | MPL-2.0 |
| libssh | 0.11.3 | LGPL-2.1-or-later |
| libSvtAv1Enc (SVT-AV1) | 3.1.2 | BSD-3-Clause-Clear |
| libtheora, libtheoradec, libtheoraenc | 1.2.0 | BSD-3-Clause |
| libudfread | 1.1.2 | LGPL-2.1-or-later |
| libunistring | 1.3 | LGPL-3.0-or-later nebo GPL-2.0-or-later |
| libv4l1, libv4l2, libv4l2rds, libv4lconvert, libv4l/plugins, ov511-decomp, ov518-decomp, v4l1compat, v4l2convert | 1.24.1 | LGPL-2.1-or-later |
| libvidstab | 1.1.1 | GPL-2.0-or-later |
| libvmaf | 3.0.0 | BSD-2-Clause-Patent |
| libvo-amrwbenc | 0.1.3 | Apache-2.0 |
| libvorbis, libvorbisenc, libvorbisfile | 1.3.7 | BSD-3-Clause |
| libvpx | 1.15.2 | BSD-3-Clause |
| libwebp, libwebpdecoder, libwebpdemux, libwebpmux, libsharpyuv | 1.6.0 | BSD-3-Clause |
| libx264 | 0.164.3191 | GPL-2.0-or-later |
| libx265 | 4.1 | GPL-2.0-or-later |
| libxml2 | 2.14.6 | MIT |
| libxvidcore | 1.3.7 | GPL-2.0-or-later |
| libz | 1.3.1 | Zlib |
| libzimg | 3.0.6 | WTFPL |
| libzmq | 4.3.5 | MPL-2.0 |
| libandroid-glob | 0.6 | BSD-3-Clause |
| libOpenCL (ocl-icd) | 2.3.4 | BSD-2-Clause |
| libandroid.so, libmediandk.so, libOpenSLES.so | libandroid-stub 28c (Termux) | NCSA |

Poznámky:

- Verze byly zjištěny z názvů souborů, řetězců v binárkách a Termux receptů k datu sestavení (září 2025). Tam, kde binárka verzi neuvádí (např. libgraphite2, libmpg123, libpcre2, libhogweed), je uvedena řada odpovídající Termux balíčkům z daného období.
- Systémové knihovny Androidu (libc, libm, liblog apod.) nejsou v archivu přibalené.
- Knihovny `libffmpeg.so` a `libffprobe.so` jsou spustitelné soubory FFmpeg/ffprobe pro Android (ne JS wrappery).

## Licence a texty

Texty licencí jsou v adresáři `licenses/`:

`0BSD.txt`, `Apache-2.0.txt`, `BSD-2-Clause.txt`, `BSD-2-Clause-Patent.txt`, `BSD-3-Clause.txt`, `BSD-3-Clause-Clear.txt`, `FTL.txt`, `GPL-2.0-or-later.txt`, `GPL-3.0-or-later.txt`, `ISC.txt`, `LGPL-2.0-or-later.txt`, `LGPL-2.1-or-later.txt`, `LGPL-3.0-or-later.txt`, `LLVM-exception.txt`, `MIT.txt`, `MPL-2.0.txt`, `NCSA.txt`, `PSF-2.0.txt`, `Unlicense.txt`, `WTFPL.txt`, `Zlib.txt`, `bzip2-1.0.6.txt`, `libpng-2.0.txt`.

Licence Public Domain (SQLite, část PyCryptodome) nemá závazný text; zdrojové soubory obsahují vlastní prohlášení autorů.

## Zdroje a sestavení

Seznam přesných zdrojových archivů, receptů a voleb sestavení je v `SOURCES.md`. Při šíření APK s GPL komponentami je nutné nabídnout odpovídající zdrojový kód (GPLv3 § 6); zdroje je vhodné přiložit ke každému vydání na GitHubu.
