package dev.markturnip.nomadplayer.di

import dev.markturnip.nomadplayer.data.StreamDataSource
import dev.markturnip.nomadplayer.data.StreamLocalDataSource
import dev.markturnip.nomadplayer.data.StreamRepositoryImpl
import dev.markturnip.nomadplayer.domain.FetchStreamUseCase
import dev.markturnip.nomadplayer.domain.PlaybackController
import dev.markturnip.nomadplayer.domain.StreamRepository
import dev.markturnip.nomadplayer.domain.StreamSession
import dev.markturnip.nomadplayer.isDebug
import dev.markturnip.nomadplayer.media.PlayerService
import dev.markturnip.nomadplayer.presentation.main.MainViewModel
import dev.markturnip.nomadplayer.presentation.playback.PlaybackViewModel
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
        singleOf(::PlayerService)
        single<PlaybackController> { get<PlayerService>() }
        viewModelOf(::MainViewModel)
        viewModelOf(::PlaybackViewModel)
    }
