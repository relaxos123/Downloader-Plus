# Downloader Plus

Samostatná aplikace pro Android 10+ na ARM64. Český a anglický text se volí podle jazyka systému. Projekt se sestavuje bez původního APK.

## Sestavení

V čistém adresáři použijte JDK 11, Android SDK 36, aapt2, d8, zipalign, apksigner a Python 3. Nastavte ANDROID_JAR, SIGNING_KEY a PASSWORD_FILE na místní cesty a spusťte sh build-source.sh. Zkratka sh assemble.sh volá build-source.sh se stejnými proměnnými prostředí. Výstupem je build/DownloaderPlus.apk. Klíče a hesla patří mimo projekt.

## Licence a původ

Vlastní kód a grafika (včetně ikony podle návrhu vlastníka projektu) jsou pod licencí GPL-3.0-or-later – viz `../LICENSE`. Kompletní seznam přibalených komponent, jejich licencí a textů licencí je v `../THIRD_PARTY_NOTICES.md` a `../licenses/`; zdroje a konfigurace sestavení v `../SOURCES.md`.

Stručně: `package.py` načte z Maven Central verzi 0.18.1 balíků `io.github.junkfood02.youtubedl-android` (`library` a `ffmpeg`), ověří jejich SHA-256 a vybere nativní soubory ARM64 a `yt-dlp`. Java třídy těchto balíků se nepoužívají. Přibalený runtime obsahuje Python 3.12.11 (PSF-2.0), mutagen 1.47.0 (GPL-2.0-or-later), PyCryptodome 3.23.0 (BSD-2-Clause/Public Domain), QuickJS 2025-04-26 (MIT), OpenSSL 3.5.2 (Apache-2.0), FFmpeg 7.1.1 s `--enable-gpl --enable-version3` (GPL-3.0-or-later) a řadu knihoven včetně GPL/LGPL/BSD/MIT (podrobně v oznámení). `yt-dlp` 2026.12.12 a `yt-dlp-ejs` 0.9.0 jsou pod Unlicense. Všechny použité licence jsou slučitelné s GPLv3.

## Testy

RulesTest.java spouštějte s povolenými assertions (-ea). Ověřuje pořadí a duplicity odkazů, odmítnutí lokálního URI a zachování přípony. Podpora jednotlivých služeb závisí na verzi yt-dlp. Ukončená fronta se automaticky neobnovuje po ukončení procesu. Náhled se načítá po zadání podporovaného HTTPS odkazu. Před odesláním odkazu službě FDown, Snapinsta či SaveIG se vyžaduje samostatný souhlas. Jejich dostupnost nebyla ověřena. Grafické prostředky v res/layout a res/drawable vycházejí z návrhu vlastníka projektu pro aplikaci Plus. V rozbalovacím menu Nabídka je první přepínač Stahovat pouze přes Wi-Fi; kvalita MP3 (128, 192, 320 kb/s) se vybírá v rozbalovacím menu tlačítka MP3. Po uložení souboru aplikace nabídne dialog pro jeho přejmenování, přípona zůstane zachována. Aplikace používá stejnou ikonu jako původní Downloader, tlačítko Nabídka má větší písmo a modré pozadí jako Cílová složka a spodní tlačítka jsou zarovnaná na stejnou výšku.
