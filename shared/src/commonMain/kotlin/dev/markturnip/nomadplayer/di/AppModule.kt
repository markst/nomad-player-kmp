package dev.markturnip.nomadplayer.di

import dev.markturnip.nomadplayer.data.StreamDataSource
import dev.markturnip.nomadplayer.data.StreamLocalDataSource
import dev.markturnip.nomadplayer.data.StreamRepositoryImpl
import dev.markturnip.nomadplayer.domain.FetchStreamUseCase
import dev.markturnip.nomadplayer.domain.StreamRepository
import dev.markturnip.nomadplayer.media.PlayerService
import dev.markturnip.nomadplayer.presentation.main.MainViewModel
import dev.markturnip.nomadplayer.presentation.playback.PlaybackViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val appModule = module {
    singleOf(::StreamLocalDataSource) bind StreamDataSource::class
    singleOf(::StreamRepositoryImpl) bind StreamRepository::class
    factoryOf(::FetchStreamUseCase)
    factoryOf(::PlayerService)
    viewModelOf(::MainViewModel)
    viewModelOf(::PlaybackViewModel)
}
