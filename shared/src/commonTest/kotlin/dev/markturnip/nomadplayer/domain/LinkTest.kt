package dev.markturnip.nomadplayer.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class LinkTest {
    @Test
    fun anAlbumBecomesEntriesGroupedUnderItsTitle() {
        val album =
            Album(
                url = "album",
                title = "Album",
                artist = "Artist",
                artworkUrl = "art",
                tracks = listOf(AlbumTrack("t1", "One"), AlbumTrack("t2", "Two")),
            )

        val entries = ResolvedLink.Collection(album).toEntries()

        assertEquals(listOf("t1", "t2"), entries.map { it.url })
        assertEquals(listOf("Album", "Album"), entries.map { it.group })
        assertEquals(listOf("Artist", "Artist"), entries.map { it.artist })
    }

    @Test
    fun aSingleTrackBecomesOneUngroupedEntry() {
        val link = ResolvedLink.Track("https://soundcloud.com/a/one", ResolvedTrack("stream", "One", "Artist", null, 61.0))

        val entry = link.toEntries().single()

        assertEquals("https://soundcloud.com/a/one", entry.url)
        assertEquals("One", entry.title)
        assertNull(entry.group)
    }

    @Test
    fun aTrackWithoutATitleFallsBackToItsLink() {
        val entry = ResolvedLink.Track("https://x/y", ResolvedTrack("stream", null, null, null, null)).toEntries().single()

        assertEquals("https://x/y", entry.title)
    }
}
