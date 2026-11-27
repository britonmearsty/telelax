# TeleLax

A native Android app written in Kotlin with Jetpack Compose.

## Layout

The four-screen layout (Home, Discover, Library, Profile) is sketched in
[`docs/amoled-layout.svg`](docs/amoled-layout.svg), with a rendered
[PNG preview](docs/amoled-layout.png). It uses a true-black AMOLED palette.

Discover is organized into clean horizontal catalog shelves: Trending this week,
Popular movies, Top rated shows, and New releases. Search lives behind a FAB and
opens a dedicated search screen. Tapping any poster opens a TMDB-backed details
screen with a poster-themed hero, large centered artwork, track/watchlist/favorite
controls, credits, synopsis, cast and crew, tabular details, franchise, and a
more-like-this shelf. Home is intentionally empty for now.

## TMDB integration

Discover shows live TMDB catalogs, and the FAB opens a dedicated search screen.
Posters load from TMDB with a gradient fallback so the AMOLED palette holds while
images load or when a title has no artwork.

The read-only Bearer token lives in `local.properties` as `tmdb.token` (ignored by
Git) and is injected into `BuildConfig` at build time. If you rotate the token,
update that line and rebuild.

## Caching

TMDB responses are cached so repeated content opens immediately:

- Catalogs stay fresh for 15 minutes, title/person details for 6 hours, season
  lineups for 24 hours, and searches for 10 minutes.
- Cached JSON is kept in an access-ordered in-memory LRU and in
  `cacheDir/tmdb-content/v1`, so it survives process restarts. Entries older than
  30 days are pruned automatically.
- Fresh cache hits skip the network entirely. Stale content is displayed first
  and then refreshed in the background; if the network is unavailable, the
  cached copy stays on screen instead of an error.
- Retry actions (`reloadCatalog`, `reloadDetails`, `reloadPerson`) force a
  network refresh but still fall back to the cache on failure.
- Poster and backdrop images use Coil's shared memory and disk caches; the
  dominant-color extraction reuses that same loader.

## Home

The Home tab has a "Recently played" shelf backed by `filesDir/play-history.json`.
It shows the 24 newest plays, ordered by the selected watch time. Landscape
backdrop cards (falling back to the poster) tap to reopen the exact title or
episode. Opening details alone never adds an entry.

## Tracking

Tracking is inferred from plays, never stored as a manual status:

- Movies and episodes are `Track` until watched, then `Completed`.
- Shows are tracked per episode. Some aired episodes watched is `Watching`; all
  aired episodes of a still-running show is `Up to date`; all episodes of an
  ended/canceled show is `Completed`.
- The Track button shows a state-specific icon, color and label, plus
  `watched/aired episodes` progress for shows.

Tapping Track on a movie or episode opens a bottom sheet asking when it was
watched: **Just now**, **Release date**, **Random date**, or **Select date**.
Tapping a watched button again removes that play, returning the title to `Track`.
Old tracked movie flags are migrated to completed plays on first launch; old
show/episode flags cannot be inferred and are discarded.

Tapping Track on a show opens a compact, content-sized episode progress sheet.
Pick a season chip, then tap episodes directly. Chips show watched counts and a
thin progress track; completed seasons get a check. Bulk commands live behind a
single overflow icon: **Mark S#**, **Up to S#**, **Mark all aired**, **Clear S#**
and **Clear all**. The sheet keeps 12dp corners instead of a full-height panel,
and the episode list only scrolls when it needs to. Bulk actions still write one
play per episode, stored in episode order with increasing timestamps, so the
last episode is the newest entry in Home history.

## Library

The watchlist and favorite controls persist across restarts:

- `data/LibraryRepository.kt` stores one JSON file at `filesDir/library.json`
  and exposes a `StateFlow`, so every screen sees toggles immediately.
- Movies, shows and people use one entry per TMDB id; episodes are keyed by show,
  season and episode number.
- The Library tab shows horizontal shelves for Watchlist, Favorites and Ratings.
  Tracking state lives in Home history and on the detail buttons instead.
- Ratings is an empty placeholder until rating support is added.

## Requirements

- Android SDK platform 37.2 and Build Tools 36+ (installed at `/opt/android-sdk` on this machine)
- JDK 17 or newer

## Build

```bash
./gradlew assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

Run unit tests with `./gradlew test`, or open the project in Android Studio.

## Run on a connected device

No Android Studio required. With a device connected via ADB:

```bash
./run.sh          # build, install, and launch
./run.sh --watch  # repeat automatically whenever source files change
```

The script force-stops the app before launching, so you always see the new code. If
your device uses Wi-Fi debugging, connect it once with `adb connect <ip>:<port>`.
