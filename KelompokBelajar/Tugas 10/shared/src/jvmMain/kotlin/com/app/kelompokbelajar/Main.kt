package com.app.kelompokbelajar

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.app.kelompokbelajar.di.modulPlatformDesktop

fun main() = application {
    val kunci = System.getenv("GEMINI_API_KEY") ?: ""
    Window(onCloseRequest = ::exitApplication, title = "KelompokBelajar") {
        App(modulPlatformDesktop(kunci))
    }
}
