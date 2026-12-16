package dev.markturnip.nomadplayer.di

import dev.markturnip.nomadplayer.data.AlbumRepositoryImpl
import dev.markturnip.nomadplayer.data.ResolverApi
import dev.markturnip.nomadplayer.data.StreamDataSource
import dev.markturnip.nomadplayer.data.StreamLocalDataSource
import dev.markturnip.nomadplayer.data.StreamRepositoryImpl
import dev.markturnip.nomadplayer.domain.AlbumRepository
import dev.markturnip.nomadplayer.domain.FetchAlbumUseCase
import dev.markturnip.nomadplayer.domain.FetchStreamUseCase
import dev.markturnip.nomadplayer.domain.PlaybackController
import dev.markturnip.nomadplayer.domain.StreamRepository
import dev.markturnip.nomadplayer.domain.StreamSession
import dev.markturnip.nomadplayer.isDebug
import dev.markturnip.nomadplayer.media.PlayerService
import dev.markturnip.nomadplayer.presentation.album.AlbumViewModel
import dev.markturnip.nomadplayer.presentation.main.MainViewModel
import dev.markturnip.nomadplayer.presentation.playback.PlaybackViewModel
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module
import kotlin.time.Duration.Companion.milliseconds

val appModule =
    module {
        singleOf(::StreamSession)
        singleOf(::StreamLocalDataSource) bind StreamDataSource::class
        single<StreamRepository> {
            StreamRepositoryImpl(
                localDataSource = get(),
                session = get(),
                fetchDelay = if (isDebug) 500.milliseconds else null,
            )
        }
        factoryOf(::FetchStreamUseCase)
        single {
            HttpClient {
                install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
                // Resolving a Bandcamp album or track can take several seconds.
                install(HttpTimeout) { requestTimeoutMillis = 30_000 }
            }
        }
        single { ResolverApi(get()) }
        single<AlbumRepository> { AlbumRepositoryImpl(get()) }
        factoryOf(::FetchAlbumUseCase)
        singleOf(::PlayerService)
        single<PlaybackController> { get<PlayerService>() }
        viewModelOf(::MainViewModel)
        viewModelOf(::PlaybackViewModel)
        viewModelOf(::AlbumViewModel)
    }
