# Muvibe

**All Your Music. One Vibe.**

Muvibe is an Android music player distribution based on the open-source [Metrolist](https://github.com/MetrolistGroup/Metrolist) project. This repository contains the Muvibe branding and Android-specific modifications while preserving the upstream source notices and GPL-3.0 license.

## Muvibe 1.0.2 — Glassy V5 Live Blur

| Item | Value |
| --- | --- |
| Android application ID | `com.muvibe.app` |
| Version name | `1.0.2` |
| Android version code | `157` |
| Minimum Android version | Android 7 (API 24) |
| Primary language | Bahasa Indonesia |
| Brand color | `#8055E8` |

**Release status:** the 1.0.0 debug build was installed and user-tested. Version 1.0.2 adds Haze 2 live blur to the top app bar and floating navigation while preserving the existing playback and navigation flows. It still requires a fresh Android build and device regression test before release. When the release is ready, the asset will be named `Muvibe.apk` on the [GitHub Releases page](https://github.com/muarif240721-ship-it/Metrolist/releases).

## Features inherited from the upstream codebase

- Online music streaming through the existing YouTube Music playback implementation.
- Background playback and Android media controls.
- Music library, playlists, search, favorites and listening history.
- Lyrics and music metadata features.
- Song downloads and offline playback.
- Material 3 Expressive interface with Muvibe's purple visual identity and V5 glass-style surfaces.

These capabilities are inherited from the upstream source. They must be verified on supported Android devices before the Muvibe 1.0.2 release is considered production-ready.

## Build Android

The project uses the Gradle wrapper and requires JDK 25 plus an installed Android SDK.

```bash
./gradlew :androidApp:assembleRelease
```

The release build uses `com.muvibe.app`. Configure a private Android signing keystore before distributing release builds. Do not commit keystore files, passwords, API credentials or signing secrets to this repository.

## Muvibe channels

- [WhatsApp Channel](https://whatsapp.com/channel/0029VbDoMIpF6smzQQyBMU29)
- [TikTok](https://www.tiktok.com/@ariff53738)
- [GitHub repository](https://github.com/muarif240721-ship-it/Metrolist)

## Upstream source, license and notices

Muvibe is a modified distribution of Metrolist. The inherited source code remains licensed under **GNU GPL version 3.0**. Original source-file copyright and license headers are intentionally preserved. See [`LICENSE`](LICENSE) and [`MUVIBE-NOTICE.md`](MUVIBE-NOTICE.md) before modifying or distributing the application.

Muvibe is not affiliated with, funded, authorized or endorsed by YouTube, Google LLC or their affiliates. Access to YouTube Music may be subject to YouTube's terms and regional availability. Use the application at your own discretion.
