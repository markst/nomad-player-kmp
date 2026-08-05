# Nomad Player

A simple Kotlin Multiplatform (Android + iOS) app for playing back streamed content.

It demonstrates integrating [streamplayer-kt](https://github.com/markst/streamplayer-kt) as a git submodule for ExoPlayer / AVPlayer playback, wrapped for Compose via `:streamplayer-compose`.

### Structure

- `androidApp` / `iosApp` — platform entry points
- `shared` — Compose UI and app logic (Main → Playback)
- `streamplayer-compose` — Compose `VideoPlayer` wrapper around the submodule
- `submodules/streamplayer-kt` — media player library

### Running

- Android: `./gradlew :androidApp:assembleDebug`
- iOS: open `iosApp` in Xcode and run
