package dev.markturnip.nomadplayer

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform