package dev.markturnip.nomadplayer.data

import dev.markturnip.nomadplayer.domain.ResolvedLink
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class LinkRepositoryImplTest {
    private fun repository(
        status: HttpStatusCode = HttpStatusCode.OK,
        body: String,
        onRequest: (String) -> Unit = {},
    ): LinkRepositoryImpl {
        val client =
            HttpClient(
                MockEngine { request ->
                    onRequest(request.url.parameters["url"].orEmpty())
                    respond(body, status, headersOf(HttpHeaders.ContentType, "application/json"))
                },
            ) {
                install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
            }
        return LinkRepositoryImpl(ResolverApi(client, endpoint = "https://resolver.test/api/resolve"))
    }

    @Test
    fun resolveLink_anAlbumBecomesATrackList() =
        runTest {
            var requested = ""
            val repository =
                repository(
                    body =
                        """{"title":"Album","artist":"Artist","artwork_url":"https://art/a.jpg","item_count":2,
                        "items":[{"url":"https://a.bandcamp.com/track/one","title":"One"},{"url":"https://a.bandcamp.com/track/two"}]}""",
                    onRequest = { requested = it },
                )

            val link = repository.resolveLink("https://a.bandcamp.com/album/x")
            val album = (link as ResolvedLink.Collection).album

            assertEquals("https://a.bandcamp.com/album/x", requested)
            assertEquals("Album", album.title)
            assertEquals("Artist", album.artist)
            assertEquals(listOf("One", "Track 2"), album.tracks.map { it.title })
            assertEquals("https://a.bandcamp.com/track/one", album.tracks.first().url)
        }

    @Test
    fun resolveLink_aSingleTrackBecomesATrackWithItsStream() =
        runTest {
            val repository = repository(body = """{"stream_url":"https://cdn/one.mp3","title":"One","artist":"Artist","duration":61.5}""")

            val link = repository.resolveLink("https://soundcloud.com/a/one") as ResolvedLink.Track

            assertEquals("https://soundcloud.com/a/one", link.url)
            assertEquals("https://cdn/one.mp3", link.track.streamUrl)
            assertEquals("One", link.track.title)
        }

    @Test
    fun resolveLink_aResponseWithNeitherStreamNorTracksIsRejected() =
        runTest {
            val repository = repository(body = """{"title":"Nothing"}""")

            val error = assertFailsWith<ResolverException> { repository.resolveLink("https://a.bandcamp.com/x") }
            assertEquals("No stream found for this link", error.message)
        }

    @Test
    fun resolveTrack_returnsTheStream() =
        runTest {
            val repository =
                repository(
                    body =
                        """{"stream_url":"https://cdn/one.mp3","title":"One","artist":"Artist",
                        "artwork_url":"https://art/1.jpg","duration":61.5}""",
                )

            val track = repository.resolveTrack("https://a.bandcamp.com/track/one")

            assertEquals("https://cdn/one.mp3", track.streamUrl)
            assertEquals(61.5, track.duration)
            assertEquals("One", track.title)
        }

    @Test
    fun resolveTrack_surfacesTheResolversError() =
        runTest {
            val repository = repository(status = HttpStatusCode.UnprocessableEntity, body = """{"error":"No stream found"}""")

            val error = assertFailsWith<ResolverException> { repository.resolveTrack("https://a.bandcamp.com/track/one") }
            assertEquals("No stream found", error.message)
        }
}
