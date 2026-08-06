package dev.markturnip.nomadplayer

import android.app.Application
import dev.markturnip.nomadplayer.di.initKoin
import dev.markturnip.streamplayer.PlatformMediaPlayer
import org.koin.android.ext.koin.androidContext

class NomadApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        PlatformMediaPlayer.initialize(this)
        initKoin {
            androidContext(this@NomadApplication)
        }
    }
}
