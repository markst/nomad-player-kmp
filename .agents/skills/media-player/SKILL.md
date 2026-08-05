---
name: media-player
description: >-
  Use and modify the owned KMP streamplayer-kt git submodule (PlatformMediaPlayer,
  ExoPlayer/AVPlayer). Apply when wiring playback into nomad-player-kmp, changing
  the streamplayer submodule, MediaPlayerItem, MediaPlayerService, Swift player
  package, or when the user mentions media player, stream playback, or
  PlatformMediaPlayer.
---

# Media player

## Ownership

The media player lives as a **git submodule at `submodules/streamplayer-kt`** (see `.gitmodules`). We own that repository — we are at ease to make modifications as we see fit. Prefer fixing or extending the submodule over workarounds in the app when the right place for a change is the player.

Do not treat it as a frozen third-party dependency. Edit sources in place, commit in the submodule repo, then bump the parent submodule pointer.

## What it is

KMP audio player submodule (`streamplayer-kt` → Gradle module `:streamplayer`):

| Layer | Role |
|-------|------|
| `commonMain` | `PlatformMediaPlayer` expect API, `MediaPlayerItem`, `PlaybackState`, `Progress` |
| `androidMain` | Media3 ExoPlayer + `MediaPlayerService` (MediaSession foreground) |
| `iosMain` | Thin Kotlin actual wrapping Swift via `swiftPMImport` |
| `streamplayer/native/` | Native Swift AVPlayer package — also usable as standalone SPM via root `Package.swift` |

Package id / Maven coords: `dev.markturnip.streamplayer` / `dev.markturnip:streamplayer`.

## Prefer editing when

- Playback behavior is wrong or incomplete on one/both platforms
- Common API needs a new method, field, or state
- Android notification / MediaSession / foreground-service needs change
- iOS Now Playing / remote commands / AVAudioSession needs change
- API ergonomics for Nomad should improve in the shared player, not only in the app

Keep Nomad-specific UI and product policy in `:shared` / apps; keep reusable playback mechanics in the submodule.

## Wire into this repo

Parent already composites the submodule:

```kotlin
// settings.gradle.kts
// Composite build: :streamplayer project from submodule is auto-substituted
// for any dependency on "dev.markturnip:streamplayer" in the parent build.
includeBuild("submodules/streamplayer-kt")
```

Consume via version catalog / coordinates (e.g. `androidApp`, `streamplayer-compose`):

```kotlin
implementation(libs.streamplayer) // dev.markturnip:streamplayer
```

Or include the project directly:

```kotlin
// settings.gradle.kts
include(":streamplayer")
project(":streamplayer").projectDir =
    file("submodules/streamplayer-kt/streamplayer")
```

Then in `:shared` (or a wrapper module):

```kotlin
commonMain.dependencies {
    implementation(project(":streamplayer")) // or libs.streamplayer via substitution
}
```

Align toolchain with the submodule before building: it uses Kotlin with `swiftPMDependencies`, `com.android.kotlin.multiplatform.library`, and JetBrains Titan Maven for experimental bits. See [reference.md](reference.md).

## Common API (use this)

```kotlin
expect final class PlatformMediaPlayer() {
    fun playItem(mediaPlayerItem: MediaPlayerItem)
    fun play()
    fun pause()
    fun stop()
    fun skip(delta: Double)              // seconds
    fun seekWithPosition(position: Double) // seconds
    fun subscribeState(callback: (PlaybackState) -> Unit)
    fun subscribeProgress(callback: (Progress) -> Unit)
}
```

Implement `MediaPlayerItem` (`id`, `title`, `artist`, `url`, `isLive`, `artworkUrl`).

`PlaybackState`: `PLAYING`, `PAUSED`, `STOPPED`, `BUFFERING`, `ERROR`.

### Android app requirements

1. `PlatformMediaPlayer.initialize(context)` in `Application.onCreate()` before any player use.
2. Manifest: `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK`, and `MediaPlayerService` as documented in the class KDoc.
3. Call `release()` when the player is done (Android-only; not on the expect API).

### iOS

No extra initialize. `PlatformMediaPlayer` subclasses Swift `MediaPlayController`. Title/artist/artwork from common `MediaPlayerItem` are not fully bridged yet — extend the submodule if Nomad needs rich Now Playing from shared items.

## Submodule workflow

```bash
cd submodules/streamplayer-kt
git add … && git commit && git push

cd ../..
git add submodules/streamplayer-kt
git commit -m "Bump streamplayer-kt submodule"
```

Init/update after clone: `git submodule update --init --recursive`.

## Agent checklist

When working with playback here:

1. Work in `submodules/streamplayer-kt` (module `:streamplayer`).
2. Read current expect API and the platform actual you will touch.
3. Prefer submodule changes for player behavior; ask before large cross-cutting API breaks.
4. Keep Android (ExoPlayer/service) and iOS (Swift + Kotlin bridge) in sync when changing the common contract.
5. After submodule edits, ensure the parent still compiles `:shared` / apps.
6. Do not re-implement a parallel player in Nomad unless explicitly requested.

## More detail

- API, Gradle, Swift, and version notes: [reference.md](reference.md)
