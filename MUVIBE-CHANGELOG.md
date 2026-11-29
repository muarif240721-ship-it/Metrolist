# Muvibe 1.0.0 — Android source preparation

## Product identity
- Product name: Muvibe.
- Android application ID: `com.muvibe.app`.
- Version name: `1.0.0`; Android version code: `155`.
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

## Verification status
- Indonesian XML parses successfully.
- All 340 added strings and the plural resource are present; 88 remaining untranslated entries are brand names, service identifiers, file/URL examples, format tokens, or placeholder-only strings.
- Placeholder validation passed.
- APK collection unit tests are run as part of the source checks.
- A full Android APK build and device regression test remain pending because this environment has no Android SDK and cannot download the Gradle distribution.
