# Muvibe 1.0.2 — Glassy V5 live blur integration

## Glassy V5 integration
- Added the four Glassy V5 source modules under `shared/src/commonMain/kotlin/com/metrolist/shared/ui/glass/`.
- Ported the Glassy V5 core from Haze 1 APIs to Haze 2.1.0 typed Blur APIs.
- Added Haze 2.1.0 and the Compose Material extended icon dependency.
- Connected live Haze blur to the existing mobile top app bar and floating navigation.
- Kept the existing production Home, Search, Library, queue, lyrics, downloads, settings, and playback routes; demo screens remain reusable components and are not substituted for live data-backed routes.
- Kept the Glassy V5 performance profile at Balanced by default in the shared module to avoid Android-only platform APIs in common code.

## Verification status
- Source-level integration and archive structure checked.
- A local APK build was not run: this workspace has JDK 21 and no Android SDK, while the project requires JDK 25 and an installed Android SDK.
- Run the Android debug build in GitHub Actions and regression-test streaming, background playback, search, library, downloads, lyrics, queue, equalizer, and navigation on the target device before treating 1.0.2 as release-ready.

---

## Muvibe 1.0.1 — Android source preparation and V5 Glass UI

## Product identity
- Product name: Muvibe.
- Android application ID: `com.muvibe.app`.
- Version name: `1.0.1`; Android version code: `156`.
- Default brand color: `#8055E8`.
- Product branding and Muvibe-specific UI: MURK.DEV.

## Indonesian localization
- Added 340 Indonesian translations to the shared Compose resource catalog.
- Added the Indonesian plural form for day counts.
- Kept brand names, service names, file names, URL examples, and format tokens unchanged where translation would be incorrect.
- Verified that translated string placeholders match the source placeholders.

## Android distribution
- Release APK output name: `Muvibe.apk`.
- Izzy build output name: `Muvibe-izzy.apk`.
- Debug APK output name: `muvibe-android-<version>-debug.apk`.
- Updated Android collection tests and release/nightly workflow asset names.
- Kept the upstream package namespace and source attribution while setting the installed application ID to `com.muvibe.app`.
- Changed the default Discord profile link, service identification headers and exported media folders to Muvibe branding.
- Disabled the inherited in-app update checker; updates are distributed manually.

## Privacy and licensing
- Muvibe's Android build disables inherited Sentry reporting and does not reuse the upstream Sentry project; the Android release workflow also skips Sentry uploads.
- Last.fm and Lyprio credentials are optional for an Android APK build; those integrations remain unconfigured when credentials are not supplied.
- The inherited source remains licensed under GPL-3.0. Original source-file copyright and license headers are preserved.
- See `MUVIBE-NOTICE.md` for distribution obligations.


## Muvibe V5 — Glassy Modern UI
- Added a deep violet backdrop and translucent lavender-tinted surface palette for the Android/mobile interface.
- Restyled floating and compact navigation bars with glass-like fills, thin highlight borders, and softer elevation.
- Restyled both mini-player variants with translucent surfaces and subtle gradient borders.
- Updated the About screen with the MURK.DEV brand image, QRIS support card, and glass-style panels.
- Refined the Muvibe monogram with a lavender gradient and bevel highlight; retained the existing M mark silhouette.
- Added a quiet-zone margin to the QRIS image and verified that the embedded QR code still decodes to the supplied MURK.DEV merchant payload.
- Preserved existing playback, navigation, library, download, and settings logic; these visual changes do not intentionally change feature behavior.

## Verification status
- Indonesian XML parses successfully.
- All 340 added strings and the plural resource are present; 88 remaining untranslated entries are brand names, service identifiers, file/URL examples, format tokens, or placeholder-only strings.
- Placeholder validation passed.
- APK collection unit tests are run as part of the source checks.
- Muvibe 1.0.0 debug APK was successfully built through GitHub Actions and installed on the user's Android device; the user reported that the installed app worked.
- Muvibe V5 / version 1.0.1 source changes have not yet been built or device-tested. Run the Android debug workflow and repeat the feature regression checks before distribution.
- This workspace has no Android SDK and cannot fetch the required Gradle distribution, so the V5 APK build must be verified in GitHub Actions.
- The supplied QRIS image decodes and identifies the MURK.DEV merchant. Its payload uses QRIS dynamic initiation; confirm it is still active and suitable for repeated public display before publishing the release.
