# Media player submodule reference

Submodule path: `submodules/streamplayer-kt` (Gradle module `:streamplayer`).

## Layout

```
submodules/streamplayer-kt/
├── Package.swift                 # Standalone SPM entry
├── streamplayer/                 # Gradle module
│   ├── build.gradle.kts          # KMP + android library + swiftPMDependencies
│   ├── native/
│   │   ├── Package.swift         # Local Swift package consumed by KMP
│   │   └── StreamPlayer/         # AVPlayer, Now Playing, remote commands
│   └── src/
│       ├── commonMain/.../PlatformMediaPlayer.kt
│       ├── androidMain/.../PlatformMediaPlayer.android.kt
│       ├── androidMain/.../MediaPlayerService.kt
│       └── iosMain/.../PlatformMediaPlayer.ios.kt
├── gradle/libs.versions.toml
└── README.md
```

## Versions

Check `submodules/streamplayer-kt/gradle/libs.versions.toml` — do not assume forever:

- Kotlin with `swiftPMDependencies` support
- AGP / `com.android.kotlin.multiplatform.library`
- Media3 ExoPlayer stack
- Repos: Google, Maven Central, plus JetBrains Titan Maven (`packages.jetbrains.team/.../kt/dev`) when required

Parent `nomad-player-kmp` may use different Kotlin/AGP. When including the module, resolve conflicts deliberately (align parent, or isolate via `includeBuild`).

## Common types

```kotlin
package dev.markturnip.streamplayer

data class Progress(val elapsed: Double, val duration: Double)

enum class PlaybackState { PLAYING, PAUSED, STOPPED, BUFFERING, ERROR }

interface MediaPlayerItem {
    val id: String
    val title: String
    val artist: String?
    val url: String
    val isLive: Boolean
    val artworkUrl: String?
}
```

iOS URL helper: `String.toNSURL()` — http(s) → `NSURL(string:)`, else file URL.

## Android internals

- Constructing `PlatformMediaPlayer` requires prior `initialize(applicationContext)`.
- Single shared `ExoPlayer` exposed as `PlatformMediaPlayer.instance` for `MediaPlayerService`.
- `playItem` prepares media, plays, starts foreground `MediaPlayerService`.
- `stop` stops ExoPlayer and the service; progress polling runs only while playing.
- `release()` tears down ExoPlayer + coroutines (Android-only).

Manifest snippet (from `MediaPlayerService` KDoc):

```xml
<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK" />

<service
    android:name="dev.markturnip.streamplayer.MediaPlayerService"
    android:exported="true"
    android:foregroundServiceType="mediaPlayback">
    <intent-filter>
        <action android:name="androidx.media3.session.MediaSessionService" />
    </intent-filter>
</service>
```

## iOS / Swift internals

- Kotlin `PlatformMediaPlayer` `actual` extends `MediaPlayController` (`swiftPMImport…`).
- Framework binary is **dynamic** (`isStatic = false`) — required for SwiftPM import integration.
- Swift package product named `StreamPlayer`; deployment target iOS 14+.
- `StreamPlayerType`: Combine publishers for state/progress; play/pause/stop/toggle/skip/seek; optional `NowPlayingInfo`.
- Common `playItem` currently passes **URL only** into Swift (`playWithUrl`); metadata bridging is incomplete — extend Swift + Kotlin actual if needed.

## Modifying the common API

1. Change expect in `commonMain`.
2. Update Android actual (ExoPlayer).
3. Update iOS: Kotlin actual and/or Swift (`MediaPlayController` / player protocol) as needed.
4. Rebuild XCFramework / app; fix `swiftPMImport` symbol names if Swift `@objc` surface changed.

## Dual consumption

| Consumer | How |
|----------|-----|
| KMP (this app) | `includeBuild("submodules/streamplayer-kt")` → `dev.markturnip:streamplayer` |
| Pure Swift app | Root or `streamplayer/native/Package.swift` as SPM dependency |

Prefer keeping Swift sources under `streamplayer/native/` so both paths stay one tree.
