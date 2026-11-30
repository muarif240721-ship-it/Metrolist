# Muvibe Glassy V5 integration notes

## What is integrated in the live application

- `GlassyV5Core.kt` is ported to Haze 2.1.0's typed Blur API.
- The live mobile top app bar and floating navigation consume the scrolling route content through one shared `HazeState`.
- The existing production routes and data flow remain in place.

## Reusable Glassy V5 modules

The following source modules are included in `shared/src/commonMain/kotlin/com/metrolist/shared/ui/glass/`:

- `GlassyV5Player.kt`
- `GlassyV5Screens.kt`
- `GlassyV5Sheets.kt`

They provide reusable UI building blocks and a visual demo. The demo Home/Search/Library screens contain sample titles, artists, and cover placeholders. They are therefore not substituted for the production routes, which are connected to Muvibe's real playback, search, library, lyrics, queue, downloads, and settings state.

## Build and device verification

The local editing environment used to prepare this source package does not include JDK 25 or an Android SDK. Run the Android debug build in GitHub Actions, then verify playback, background controls, search, library, downloads, lyrics, queue, and navigation on the target device before release.
