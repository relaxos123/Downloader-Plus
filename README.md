# Downloader Plus

Jednoduchá česká/anglická aplikace pro Android na stahování videí a převod do MP3. Balíček `com.buddyapps.downloaderplus`, minimální verze Android 10 (API 29), ARM64.

**English version below.**

## Ukázky / Screenshots

Ukázky českého rozhraní (testovací video „Me at the zoo“). / Czech UI screenshots (using the public “Me at the zoo” test video).

<p>
<img src="docs/screenshots/main.jpg" width="200" alt="Hlavní obrazovka / Main screen">
<img src="docs/screenshots/preview.jpg" width="200" alt="Náhled videa / Video preview">
<img src="docs/screenshots/quality.jpg" width="200" alt="Výběr kvality videa / Video quality menu">
<img src="docs/screenshots/menu.jpg" width="200" alt="Nabídka / Menu">
</p>

## Funkce

- Stahování videa a zvuku (MP3) ze služeb podporovaných nástrojem yt-dlp.
- Výběr kvality videa v nabídce (Automaticky, 720p, 1080p, 4K) a kvality MP3 (128, 192, 320 kb/s).
- Náhled videa (název, délka) po vložení podporovaného odkazu.
- Fronta stahování, průběh, rychlost, zbývající čas, pozastavení a zrušení.
- Stahování na pozadí s oznámením, volba „Stahovat pouze přes Wi-Fi“.
- Kontrola duplicit, přejmenování souboru po stažení, historie stažených souborů.
- Předání odkazu záložním službám (FDown, Snapinsta, SaveIG) jen s výslovným jednorázovým souhlasem uživatele.
- Bez reklam, bez sledování a bez telemetrie. České a anglické rozhraní podle jazyka systému.

## Instalace

Stáhněte APK z vydání (Releases). APK je podepsané vlastním podpisovým klíčem; pro instalaci musí Android povolit instalaci z daného zdroje. Zdrojové kódy a postup sestavení jsou v [`standalone/README.md`](standalone/README.md).

## Oprávnění a soukromí

- Internet a přístup k síti – stahování a kontrola připojení.
- Oznámení – průběh stahování na pozadí (Android 13+ vyžaduje povolení).
- Uložení do vybrané cílové složky přes systémový výběr složky.
- Aplikace neodesílá analytické ani osobní údaje. Odkaz opustí zařízení pouze při stahování a – po výslovném souhlasu – při předání záložní službě.

## Licence a zdroje

- Vlastní kód a grafika (včetně ikony): **GPL-3.0-or-later** – viz [`LICENSE`](LICENSE).
- Přibalené komponenty: [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md) a texty licencí v [`licenses/`](licenses/).
- Zdroje a konfigurace sestavení: [`SOURCES.md`](SOURCES.md) a [`SOURCE_MANIFEST.tsv`](SOURCE_MANIFEST.tsv).
- Zdrojový balík k vydání APK sestaví [`tools/make-source-bundle.sh`](tools/make-source-bundle.sh) (ověřuje SHA-256 všech archivů).

APK obsahuje mj. FFmpeg 7.1.1 pod GPL-3.0-or-later, Python 3.12.11, yt-dlp 2026.12.12 a další knihovny; všechny použité licence jsou slučitelné s GPLv3.

## Upozornění

Aplikace je určena pro stahování obsahu, k jehož uložení má uživatel oprávnění. Odpovědnost za dodržování autorských práv a podmínek jednotlivých služeb nese uživatel. Projekt není spojen s YouTube ani jinými platformami.

---

# Downloader Plus (English)

A simple Czech/English Android app for downloading videos and converting them to MP3. Package `com.buddyapps.downloaderplus`, minimum Android 10 (API 29), ARM64.

## Features

- Video and audio (MP3) downloads from services supported by yt-dlp.
- Video quality menu (Auto, 720p, 1080p, 4K) and MP3 bitrate menu (128, 192, 320 kb/s).
- Video preview (title, duration) for supported links.
- Download queue, progress, speed, remaining time, pause and cancel.
- Background downloads with a notification and a Wi-Fi-only switch.
- Duplicate detection, rename after download, download history.
- Fallback services (FDown, Snapinsta, SaveIG) are used only after explicit one-time consent.
- No ads, no tracking, no telemetry. Czech and English UI based on the system language.

## Install

Download the APK from Releases. The APK is signed with the project's own key; Android must allow installing from the app you open it with. Sources and build steps are in [`standalone/README.md`](standalone/README.md).

## Permissions and privacy

Internet access for downloads and network checks, notification permission for background progress (Android 13+), and access to the target folder chosen through the system folder picker. The app sends no analytics or personal data; a link leaves the device only to download it, or – after explicit consent – to a fallback service.

## License and sources

Own code and graphics (including the icon): **GPL-3.0-or-later** – see [`LICENSE`](LICENSE). Third-party components are listed in [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md) with license texts in [`licenses/`](licenses/). Build configuration and upstream sources are in [`SOURCES.md`](SOURCES.md) and [`SOURCE_MANIFEST.tsv`](SOURCE_MANIFEST.tsv). [`tools/make-source-bundle.sh`](tools/make-source-bundle.sh) builds the corresponding source archive for an APK release.

The APK bundles FFmpeg 7.1.1 under GPL-3.0-or-later, Python 3.12.11, yt-dlp 2026.12.12 and other libraries; all bundled licenses are compatible with GPLv3.

## Disclaimer

Use the app only for content you are allowed to save. Users are responsible for complying with copyright law and the terms of service of each platform. This project is not affiliated with YouTube or any other platform.
