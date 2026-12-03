<div align="center">

<img src="assets/verso-logo.svg" alt="Verso" width="120" height="120" />

# Verso

**A refined Android music player combining YouTube Music streaming, the Compasso continuous recommendation engine, full Spotify playlist import, Discord Rich Presence, an upgraded Crossfade engine, fast offline downloads, word-by-word synced lyrics, Last.fm & ListenBrainz scrobbling, and a shareable Recap.**

[![Version](https://img.shields.io/badge/version-2.2-A855F7?style=for-the-badge)](https://github.com/vimi-tt/verso/releases)
[![Android](https://img.shields.io/badge/Android-10%2B%20(API%2029%2B)-0D0D0F?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-Compose%20M3-3B82F6?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)

[Portfolio](https://vimi-tt.github.io/) · [Releases](https://github.com/vimi-tt/verso/releases) · [Report a Bug](https://github.com/vimi-tt/verso/issues)

</div>

---

> [!WARNING]
> The use of Verso to access YouTube Music may violate YouTube's Terms of Service. You use Verso at your own risk. You are solely responsible for any consequences. Verso's contributors are not liable for damages, claims, or actions against your account. We have received no reports of bans or restrictions for using Verso, but that does not guarantee your account's safety.
>
> YouTube Music is region-restricted. If the service is unavailable in your region, you need a [VPN or proxy in a supported region](https://one.one.one.one/) to use the app. [Changing your DNS](https://developers.cloudflare.com/1.1.1.1/setup/) can bypass some blocks.

## Overview

**Verso** is an Android music player built on top of [Elovaire](https://github.com/droidbeauty/elovaire-music) by Droid Beauty, redesigned with Google **Material 3 Compose 1.5.0**, **Outfit** & **Geist** typography, and Verso's **3-bar visual identity**. It brings YouTube Music streaming, the **Compasso** continuous recommendation engine, full **Spotify playlist import**, built-in **Discord Rich Presence** (`:core:kizzy`), an advanced **Crossfade** engine, full-bleed Apple Music–inspired editorial artwork headers, animated Canvas playback, syllable-synced lyrics, and rich listening analytics.

## Features

### Compasso — Continuous Recommendation Engine
- **Infinite Flow Queue**: Inspired by Deezer Flow and executed locally on device; YouTube Music `/next` (`RDAMVM`) acts as the raw candidate provider while Verso applies deterministic heuristic filtering, reordering, and infinite queue continuation.
- **Live Discovery Modes (`Familiar` · `70/30` · `Explore`)**: Switch discovery ratios directly inside the queue sheet (`30/70` Familiar, `70/30` Balanced, or `90/10` Explore) paired with YouTube Music's `AUTOMIX_SETTING` tuners and instant upcoming queue replacement.
- **Studio Audio Purity (`ATV`)**: Prioritizes official album studio tracks (`MUSIC_VIDEO_TYPE_ATV`), discards user uploads (`UGC`), and uses music videos (`OMV`) only as a last resort; automatically resolves `OMV`/`UGC` initial seeds to their `ATV` studio counterpart.
- **Multi-Layer Anti-Repetition & 1-in-5 Artist Diversity**: Canonical `TrackNormalizer` strips YouTube noise (`Official Video`, `Lyrics`, `Remastered`, `Live`, `HD`/`4K`, `feat.`) to deduplicate against the active queue and last 50 history tracks, while enforcing at most **1 track per artist every 5 consecutive songs** via a waiting buffer.
- **Real-Time Session Affinity & Time-of-Day Weighting**: Early skips (`< 30s`) immediately penalize the artist in the current session, completed plays (`> 80%`) and Likes boost artist affinity and register fallback seeds, and familiar picks are weighted by the current period of the day (dawn, morning, afternoon, night).

### Streaming, Editorial UI & Discovery
- **Apple Music–Inspired Editorial Headers**: Full-bleed edge-to-edge artwork across Album, Playlist, and Artist screens with smooth upward scroll parallax, translucent floating controls, and cover-derived atmospheric melts.
- **Editorial Magazine Home**: Featured hero card, Pick up again, New releases, Essentials, numbered Trending chart, Explore by mood chips, and pull-to-refresh.
- **YouTube Music Integration**: Browse Home shelves, mood chips, artists, albums, and playlists with in-collection track search, full playlist editing (reorder, rename, description, square-cropped cover upload, export to YouTube), artist following, or anonymous streaming without signing in.
- **YouTube Watch History Sync**: Optional setting to report playback to your YouTube Music account so plays count toward your official YouTube Recap.

### Spotify Playlist Import
- **Full Large-Playlist Support**: Multi-page pagination across user playlists and playlist tracks with automatic HTTP `429` retry-after backoff and `401` token refresh — no 50-track or 100-track truncation.
- **Algorithmic & Private Playlists**: Authenticated Web API paired with Spotify Pathfinder GraphQL fallback for algorithmic/editorial playlists (Discover Weekly, Daily Mix, Blend) and public embed fallback.
- **Universal Link & URI Parsing**: Supports standard links, regional `/intl-xx/` URLs, short redirect links (`spotify.link`, `spoti.fi`, `spotify.app.link`), and `spotify:playlist:` URIs.
- **Live Progress & Incremental Saving**: Real-time track fetching and matching progress bar with incremental saves so large playlists never lose progress.

### Discord Rich Presence (`:core:kizzy`)
- **Built-in Kizzy RPC Engine**: Native Discord Gateway v10 WebSocket client (`Identify`, jittered `Heartbeat`, `Resume`, exponential backoff reconnect, and `Presence Update`) with zero extra external dependencies.
- **Live Artist Activity**: Displays **"Listening to `<Artist>`"** with song title, album metadata, synced playback timestamps, automatic cover art proxying (`mp:external/...`), and optional YouTube Music link button.
- **Secure Sign-In**: Built-in Discord WebView sign-in (with automatic token capture) or manual token entry, persisted exclusively in Android Keystore `EncryptedSharedPreferences`.

### Crossmix & Crossfade Audio Engine
- **Mochy Music Crossmix & Dual-Player Crossfade**: Beat-matched, vocal-aware DSP transitions (`CrossmixDirector`, `CrossmixPlanner`, `CrossmixTransitionAudioProcessor`, `CrossmixClockSink`) paired with Mochy's immediate-swap, `heardMs`-tracked dual-player crossfade (`1–12 s`, 4 curves: **Equal Power**, **Smooth S-Curve**, **Linear**, **DJ Exponential**).
- **Album Gapless Protection**: Automatically preserves seamless gapless transitions between consecutive tracks from the same album.
- **Audio Controls**: Equalizer, volume normalization, audio upscaler, sleep timer, and configurable Wi-Fi / cellular / download quality.

### Lyrics, Canvas, Widgets & Recap
- **Full-Screen Animated Canvas**: BetterLyrics-powered animated canvas in Now Playing with immersive auto-collapsing controls.
- **Word-by-Word Synced Lyrics**: Smooth sweep highlighting powered by **BetterLyrics** (TTML) with **LRCLIB** fallback, offline romanization (Japanese, Korean, Cyrillic), and on-demand translation.
- **Home Screen Widgets & Share Cards**: Material-styled Glance widgets with Verso branding and live synced lyrics, plus shareable **Song Cards**, **Lyrics Cards**, and **Stories 9:16** PNG exports.
- **Stats, Last.fm, ListenBrainz & Verso Recap**: Real-time 30-second tracking, encrypted Last.fm & ListenBrainz scrobbling with offline queue, multi-source genre discovery, and a tabbed **Verso Recap** experience.

---

## Architecture & Modules

- `:app` — Jetpack Compose Material 3 UI, playback engine (`Media3`), Compasso, Spotify import, downloads, Room & DataStore persistence, Glance widgets
- `:core:innertube` — YouTube Music InnerTube API & stream resolution (`NewPipe Extractor`, catalog parsers adapted from [Metrolist](https://github.com/mostafaalagamy/Metrolist))
- `:core:kizzy` — Lightweight Discord Gateway v10 & Rich Presence client modeled after [Kizzy](https://github.com/dead8309/Kizzy)
- `:macrobenchmark` — Startup & baseline profile benchmarks

## Tech Stack & Credits

Verso is built with gratitude on top of open-source foundations:

- **[Elovaire](https://github.com/droidbeauty/elovaire-music)** by [Droid Beauty](https://play.google.com/store/apps/dev?id=7791472155222642322) — Base player architecture and UI foundation
- **[Metrolist](https://github.com/mostafaalagamy/Metrolist)** by [mostafaalagamy](https://github.com/mostafaalagamy) — InnerTube catalog, charts, and home feed parsers (`GPL-3.0`)
- **[Kizzy](https://github.com/dead8309/Kizzy)** by [dead8309](https://github.com/dead8309) — Architectural inspiration for `:core:kizzy` Discord Rich Presence (`GPL-3.0`)
- **[Mochy Music](https://github.com/realidkroo/Mochy-Music)** by [realidkroo](https://github.com/realidkroo) — Crossmix and dual-player crossfade audio engine (`GPL-3.0`)
- **Jetpack Compose & Material 3 (`1.5.0`)** — Declarative UI, adaptive theming, and motion (`Apache-2.0`)
- **AndroidX Media3 (ExoPlayer & Session)** — Dual-player crossfade, media session, and audio playback (`Apache-2.0`)
- **AndroidX Room, DataStore, WorkManager, Glance & Security Crypto** — Persistence, background work, widgets, and Keystore encryption (`Apache-2.0`)
- **[Haze](https://github.com/chrisbanes/haze)** — Progressive blur backdrops (`Apache-2.0`)
- **[NewPipe Extractor](https://github.com/TeamNewPipe/NewPipeExtractor)** — YouTube stream resolution (`GPL-3.0`)
- **[BetterLyrics](https://better-lyrics.boidu.dev)** — Word-synced TTML lyrics and animated canvas (`GPL-3.0`)
- **[LRCLIB](https://lrclib.net)** — Time-synced lyrics fallback (`MIT`)
- **[OkHttp](https://square.github.io/okhttp)** & **[Kotlinx Serialization](https://github.com/Kotlin/kotlinx.serialization)** — HTTP, WebSocket Gateway, range-chunked downloads, and JSON (`Apache-2.0`)
- **[Last.fm API](https://www.last.fm/api)** & **[ListenBrainz](https://listenbrainz.org)** — Scrobbling and listening history
- **[jaudiotagger](https://bitbucket.org/ijabz/jaudiotagger)** (`LGPL`), **[Lucide Icons](https://lucide.dev/)** (`ISC / MIT`), **[Outfit Font](https://fonts.google.com/specimen/Outfit)** & **[Geist Font](https://github.com/vercel/geist-font)** (`OFL-1.1`)

---

## Building from Source

```bash
git clone https://github.com/vimi-tt/verso.git
cd verso
./gradlew :app:assembleDebug
```

To build the release APK (`app/build/outputs/apk/release/app-release.apk`):

```bash
./gradlew :app:assembleRelease
```

> **Requirements:** JDK 17+ and Android SDK (API 37 `compileSdk` / API 29 `minSdk`).

---

> [!WARNING]
> **Legal disclaimer**
>
> This project is not affiliated with, funded, authorized, or endorsed by YouTube, Google LLC, Spotify, Discord, or their affiliates and subsidiaries.
>
> All trademarks, service marks, and intellectual property rights referenced in this project belong to their respective owners.
