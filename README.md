# Nomad Player

A simple Kotlin Multiplatform (Android + iOS) app for playing back streamed content.

It demonstrates integrating [streamplayer-kt](https://github.com/markst/streamplayer-kt) as a git submodule for ExoPlayer / AVPlayer playback, wrapped for Compose via `:streamplayer-compose`.

### Cloning

This repo includes git submodules. If you clone with the CLI (or any tool that does not initialize submodules for you), use `--recurse-submodules`:

```bash
git clone --recurse-submodules https://github.com/markst/nomad-player-kmp.git
```

If you already cloned without submodules:

```bash
git submodule update --init --recursive
```

[Fork.app](https://git-fork.com/) initializes submodules on clone by default, so a normal clone there is enough.

### Structure

- `androidApp` / `iosApp` — platform entry points
- `shared` — Compose UI and app logic (Main → Playback)
- `streamplayer-compose` — Compose `VideoPlayer` wrapper around the submodule
- `submodules/streamplayer-kt` — media player library

### Running

- Android: `./gradlew :androidApp:assembleDebug`
- iOS: open `iosApp` in Xcode and run
