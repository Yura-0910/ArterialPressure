package ru.lainer.arterialpressure0001

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform