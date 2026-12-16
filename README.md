# Nomad Player

A Kotlin Multiplatform (Android + iOS) app for testing the multiplatform [streamplayer-kt](https://github.com/markst/streamplayer-kt) dependency.

> **Work in progress.** Built for personal use and not widely tested.

## Why this exists

This app exists to try out the multiplatform player library end to end: one shared Kotlin UI and codebase, with ExoPlayer on Android and AVPlayer on iOS doing the playback underneath. It exercises video playback, queues, gapless hand-off, metadata and Now Playing on both platforms.

Playing something needs a stream URL, which is the awkward part. The [stream-resolver](https://github.com/markst/stream-resolver) service takes a link and returns a playable stream (or, for an album, its track list), so any link can be pasted in and played. That makes it easy to feed the player real content, and it lets us test the resolver service at the same time.

The app opens on a home screen with two destinations.

## Features

- **Video demo:** fetches a stream and plays it with a seekable video player and transport controls.
- **Link player:** paste a link and **Add** to queue it. An album adds all its tracks under a heading; a single track or mix adds one row. Add more links while it plays and they are appended without interrupting the current track. Tap any row to jump to it; previous, next and progress are in the bar below. **Clear** empties the queue.
- **Resolved on demand:** every track is resolved to a stream just before it plays (and the next one is resolved ahead of time for a gapless hand-off), because the stream URLs are signed and expire.
- A link that can't be resolved shows the resolver's message and leaves the queue as it was.

## What's in the repo

| Path | What it is |
|---|---|
| `androidApp/`, `iosApp/` | Platform entry points. |
| `shared/` | Compose UI and app logic: home, video demo, link player, playback. Layered `domain`, `data`, `media`, `presentation`, with Koin for injection. |
| `streamplayer-compose/` | Compose `VideoPlayer` wrapper around the player library. |
| `submodules/streamplayer-kt` | Git submodule: the playback library (queue, metadata, Now Playing). |

## Building

Prerequisites: JDK 21 (the Gradle daemon is pinned to Azul Zulu 21), Android Studio or the Android SDK with platform 37, and Xcode 26 for iOS.

```sh
git clone --recurse-submodules https://github.com/markst/nomad-player-kmp   # or: git submodule update --init

# Android
./gradlew :androidApp:assembleDebug

# iOS: open iosApp/iosApp.xcodeproj in Xcode and run

# tests and lint
./gradlew :shared:testAndroidHostTest :shared:ktlintCheck
```

## How it works

- **Links** go through `ResolverApi` (`shared/.../data/ResolverApi.kt`), which calls `GET /api/resolve?url=` on the [stream-resolver](https://github.com/markst/stream-resolver) service (deployed at `https://nts-stream-resolver.vercel.app`). A response is either a single track (`stream_url`, plus optional `title`, `artist`, `artwork_url`, `duration`), an album (`items`, a list of track links), or an `error`. Which links are accepted is decided by the resolver; see its README.
- **Queue:** `LinkViewModel` keeps the list. Entries are handed to the player as queue items whose id is the track's link; the player's resolver callback calls `LinkRepository.resolveTrack` when an item is about to play. Adding while a queue is playing uses the library's `addToQueue`; otherwise the new entries start playing.
- **Playback** uses [`streamplayer-kt`](https://github.com/markst/streamplayer-kt) through `PlayerService`: queue playback, `subscribeError`, `release()` and cancellable subscriptions on both platforms, and Now Playing / media notifications.
- **iOS layout:** pushed screens are laid out below the transparent navigation bar, which would otherwise swallow touches at the top of the content.
- **Dependency injection:** the HTTP client, repositories, use cases and player service are registered in Koin (`AppModule`), so the data layer is tested with Ktor's mock engine.

Names, artwork and streams belong to their owners.

## License

No licence has been chosen yet.
