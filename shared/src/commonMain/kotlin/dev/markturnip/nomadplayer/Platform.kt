package dev.markturnip.nomadplayer

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform

/** True for debuggable Android builds / Kotlin/Native debug binaries. */
expect val isDebug: Boolean
