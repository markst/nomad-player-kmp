package dev.markturnip.nomadplayer

import android.content.Context
import android.content.pm.ApplicationInfo
import org.koin.core.context.GlobalContext

class AndroidPlatform : Platform {
    override val name: String = "Android ${android.os.Build.VERSION.SDK_INT}"
}

actual fun getPlatform(): Platform = AndroidPlatform()

/**
 * Reads the app's debuggable flag from the [Context] registered with Koin
 * (via `androidContext(...)` in `NomadApplication.onCreate`).
 */
actual val isDebug: Boolean
    get() {
        val context = GlobalContext.getOrNull()?.getOrNull<Context>()
        return context != null &&
            context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
    }
