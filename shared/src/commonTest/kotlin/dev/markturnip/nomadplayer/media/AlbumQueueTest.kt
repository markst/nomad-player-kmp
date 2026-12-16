package dev.markturnip.nomadplayer.media

import dev.markturnip.nomadplayer.domain.Album
import dev.markturnip.nomadplayer.domain.AlbumTrack
import dev.markturnip.nomadplayer.domain.ResolvedTrack
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AlbumQueueTest {
    private val album =
        Album(
            url = "https://a.bandcamp.com/album/x",
            title = "Album",
            artist = "Artist",
            artworkUrl = "https://art/a.jpg",
            tracks =
                listOf(
                    AlbumTrack("https://a.bandcamp.com/track/one", "One"),
                    AlbumTrack("https://a.bandcamp.com/track/two", "Two"),
                ),
        )

    @Test
    fun toQueueItems_usesTheTrackLinkAsIdAndTheAlbumArtistAndArtwork() {
        val items = album.toQueueItems()

        assertEquals(listOf("https://a.bandcamp.com/track/one", "https://a.bandcamp.com/track/two"), items.map { it.id })
        assertEquals(listOf("One", "Two"), items.map { it.title })
        assertEquals(listOf("Artist", "Artist"), items.map { it.artist })
        assertEquals("https://art/a.jpg", items.first().artworkUrl)
        assertNull(items.first().duration)
    }

    @Test
    fun toQueueItem_carriesTheStreamAndTrackMetadata() {
        val resolved =
            ResolvedTrack(
                streamUrl = "https://cdn/one.mp3",
                title = "One (resolved)",
                artist = null,
                artworkUrl = null,
                duration = 61.0,
            ).toQueueItem()

        assertEquals("https://cdn/one.mp3", resolved.url)
        assertEquals("One (resolved)", resolved.title)
        assertNull(resolved.artist)
    }
}
