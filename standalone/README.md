# Downloader Plus

Samostatná vývojová aplikace pro Android 10+ na ARM64. Český a anglický text se volí podle jazyka systému. Projekt se sestavuje bez původního APK. Výstup slouží k soukromému testování.

## Sestavení

V čistém adresáři použijte JDK 11, Android SDK 36, aapt2, d8, zipalign, apksigner a Python 3. Nastavte ANDROID_JAR, SIGNING_KEY a PASSWORD_FILE na místní cesty a spusťte sh build-source.sh. V Buddy lze použít bash assemble.sh v nové pracovní kopii. Výstupem je build/DownloaderPlus.apk. Klíče a hesla patří mimo projekt.

## Kontrola původu a licencí

package.py načte z Maven Central verzi 0.18.1 balíků io.github.junkfood02.youtubedl-android library a ffmpeg, ověří jejich SHA-256 a vybere samostatné nástroje ARM64. Nepřebírá třídy Androidu z těchto balíků.

- FFmpeg obsahuje --enable-gpl, --enable-version3 a --enable-libmp3lame. Pro distribuci tohoto sestavení vycházejte z GPLv3 nebo novější. https://ffmpeg.org/legal.html
- yt-dlp 2026.12.12 má vlastní kód pod Unlicense. U distribuovaného archivu prověřte také zahrnuté závislosti. https://github.com/yt-dlp/yt-dlp#license
- Python 3.12 má podmínky PSF a přibalené komponenty s dalšími licencemi. https://docs.python.org/3/license.html
- Zbývá dohledat přesný původ QuickJS, závislostí v obou archivech usr/lib, odpovídající zdroje, konfigurace sestavení a všechny povinné licenční texty. Archivy runtime neobsahují soubory pojmenované LICENSE. Před veřejným vydáním doplňte podklady a rozhodněte o licenci vlastních zdrojů.

## Testy

RulesTest.java spouštějte s povolenými assertions (-ea). Ověřuje pořadí a duplicity odkazů, odmítnutí lokálního URI a zachování přípony. Podpora jednotlivých služeb závisí na verzi yt-dlp. Ukončená fronta se automaticky neobnovuje po ukončení procesu. Náhled se načítá po zadání podporovaného HTTPS odkazu. Před odesláním odkazu službě FDown, Snapinsta či SaveIG se vyžaduje samostatný souhlas. Jejich dostupnost nebyla ověřena. Grafické prostředky v res/layout a res/drawable vycházejí z návrhu vlastníka projektu pro aplikaci Plus. V rozbalovacím menu Nabídka je první přepínač Stahovat pouze přes Wi-Fi; kvalita MP3 (128, 192, 320 kb/s) se vybírá v rozbalovacím menu tlačítka MP3. Po uložení souboru aplikace nabídne dialog pro jeho přejmenování, přípona zůstane zachována. Aplikace používá stejnou ikonu jako původní Downloader, tlačítko Nabídka má větší písmo a modré pozadí jako Cílová složka a spodní tlačítka jsou zarovnaná na stejnou výšku.
