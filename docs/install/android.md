# Install Muvibe on Android

## Requirements and download

Muvibe requires Android 7 or later (API 24). When the first release is published, download the universal APK from the [Muvibe GitHub Releases page](https://github.com/muarif240721-ship-it/Metrolist/releases). The release application ID is `com.muvibe.app`; debug builds use `com.muvibe.app.debug`.

Muvibe is a modified distribution of the Metrolist open-source project. It is not currently listed on Obtainium, IzzyOnDroid or other app stores. Install updates manually from this repository's Releases page.

## Install and verify

1. Download the APK from the repository's Releases page.
2. Open the APK and allow installation from that browser or file manager when Android prompts.
3. Install Muvibe, then remove that installation permission if no longer needed.
4. Complete onboarding and check that Settings shows version `1.0.0`.
5. Test online playback, screen-locked/background playback, downloads and offline playback on your device.

## Update and uninstall

Install an update over the existing app only when it uses the same application ID and signing key. A debug build and a release build use different application IDs and cannot update one another. Keep the signing key used for the first public release safe; a different key cannot update an existing installation.

Export any available backup before uninstalling. Uninstalling removes private settings, library data and downloaded files. Shared-storage exports may remain on the device.

## Common problems

If Android reports a parsing or installation error, check that the download completed and that the APK is intended for Android 7 or later. If installation fails while updating, confirm that the existing app was signed with the same key. For playback or startup problems, record the Muvibe version, Android version, device model and exact error; do not share account credentials or authentication tokens in logs.
