package com.app.tugas8

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
