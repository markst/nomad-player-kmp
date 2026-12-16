package dev.markturnip.nomadplayer.data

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

class AlbumRepositoryImplTest {
    private fun repository(
        status: HttpStatusCode = HttpStatusCode.OK,
        body: String,
        onRequest: (String) -> Unit = {},
    ): AlbumRepositoryImpl {
        val client =
            HttpClient(
                MockEngine { request ->
                    onRequest(request.url.parameters["url"].orEmpty())
                    respond(body, status, headersOf(HttpHeaders.ContentType, "application/json"))
                },
            ) {
                install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
            }
        return AlbumRepositoryImpl(ResolverApi(client, endpoint = "https://resolver.test/api/resolve"))
    }

    @Test
    fun fetchAlbum_mapsTheTrackList() =
        runTest {
            var requested = ""
            val repository =
                repository(
                    body =
                        """{"title":"Album","artist":"Artist","artwork_url":"https://art/a.jpg","item_count":2,
                        "items":[{"url":"https://a.bandcamp.com/track/one","title":"One"},{"url":"https://a.bandcamp.com/track/two"}]}""",
                    onRequest = { requested = it },
                )

            val album = repository.fetchAlbum("https://a.bandcamp.com/album/x")

            assertEquals("https://a.bandcamp.com/album/x", requested)
            assertEquals("Album", album.title)
            assertEquals("Artist", album.artist)
            assertEquals(listOf("One", "Track 2"), album.tracks.map { it.title })
            assertEquals("https://a.bandcamp.com/track/one", album.tracks.first().url)
        }

    @Test
    fun fetchAlbum_rejectsASingleTrack() =
        runTest {
            val repository = repository(body = """{"stream_url":"https://cdn/one.mp3","title":"One"}""")

            val error = assertFailsWith<ResolverException> { repository.fetchAlbum("https://a.bandcamp.com/track/one") }
            assertEquals("This link is not an album", error.message)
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
