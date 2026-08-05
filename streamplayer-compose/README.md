# streamplayer-compose

Compose Multiplatform wrapper around [streamplayer-kt](../submodules/streamplayer-kt).

The player submodule stays UI-framework-agnostic (KMP + Swift Package). This module exists so Compose apps can render its platform video surface without pulling Compose into the submodule.

## API

```kotlin
@Composable
fun VideoPlayer(player: PlatformMediaPlayer, modifier: Modifier = Modifier)
```

On Android this hosts the player's `videoView` via `AndroidView`; on iOS via `UIKitView`.
