# Muvibe — Android distribution notice

Muvibe is a modified distribution of the Metrolist source project.

## Branding and application identity
- Product name: Muvibe
- Current development version: 1.0.2 (Android version code 157)
- Android application ID: `com.muvibe.app`
- Product branding and Muvibe-specific UI changes: MURK.DEV
- Muvibe V5 visual refresh: glass-style interface, Haze 2 live blur on navigation chrome, refined Muvibe monogram, MURK.DEV brand image, and supplied QRIS display.
- Tagline: “All Your Music. One Vibe.”

## Upstream license and notices
The inherited source code remains licensed under GNU GPL version 3.0.
The original source-file copyright and license headers are intentionally preserved.
The complete GPL-3.0 license is retained at the repository root and bundled in
`androidApp/src/main/assets/licenses/GPL-3.0.txt`.

This notice does not relicense the upstream code or claim ownership of it.
When distributing modified binaries, provide the corresponding source code and
preserve the GPL-3.0 terms and applicable copyright notices.

## App updates and diagnostics
The in-app update checker is disabled in the Muvibe Android build. Updates are distributed manually through Muvibe releases.

Crash-report submission is disabled in this Muvibe build. The Sentry DSN used by
the upstream project is not reused. Diagnostics may only be enabled after MURK.DEV
configures and verifies a separate reporting project.
