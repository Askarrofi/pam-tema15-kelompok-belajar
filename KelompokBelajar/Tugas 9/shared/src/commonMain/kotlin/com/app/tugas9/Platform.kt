package com.app.tugas9

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
