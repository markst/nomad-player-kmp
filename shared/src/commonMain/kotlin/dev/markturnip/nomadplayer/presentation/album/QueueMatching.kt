package dev.markturnip.nomadplayer.presentation.album

import dev.markturnip.nomadplayer.domain.Album
import dev.markturnip.streamplayer.QueueState

/** True when the playing queue was built from [album]: its items carry the album's track links as ids. */
internal fun QueueState.isFor(album: Album): Boolean = items.map { it.id } == album.tracks.map { it.url }
