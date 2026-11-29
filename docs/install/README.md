# Install Muvibe

Muvibe 1.0.0 is an Android distribution. Follow the [Android installation guide](android.md) for requirements, installation, updates and troubleshooting.

## Download

When the production build is ready, the universal APK will be published as `Muvibe.apk` on the [Muvibe GitHub Releases page](https://github.com/muarif240721-ship-it/Metrolist/releases). The APK is not published yet because the full Android build and device regression test are still pending.

## Verify a download

Download `SHA256SUMS` from the same release and compare the APK's SHA-256 digest before installing it.

On Linux:

```sh
sha256sum Muvibe.apk
```

On macOS:

```sh
shasum -a 256 Muvibe.apk
```

On Windows PowerShell:

```powershell
Get-FileHash -Algorithm SHA256 -LiteralPath .\Muvibe.apk
```

A checksum confirms that the file matches the publisher's copy; it is not a code-signing certificate.

## Before updating or uninstalling

Use an APK signed with the same key and the same application ID (`com.muvibe.app`) to update an existing installation. Keep the release signing key safe. Uninstalling removes the app's private settings, library data and downloaded files, so export backups before removing the app.
