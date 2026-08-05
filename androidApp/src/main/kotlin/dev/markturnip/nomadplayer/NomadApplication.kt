package dev.markturnip.nomadplayer

import android.app.Application
import dev.markturnip.nomadplayer.di.initKoin
import dev.markturnip.streamplayer.PlatformMediaPlayer

class NomadApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        PlatformMediaPlayer.initialize(this)
        initKoin()
    }
}
