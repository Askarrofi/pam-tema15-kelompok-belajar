package com.app.kelompokbelajar

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.app.kelompokbelajar.data.DriverFactory
import com.app.kelompokbelajar.platform.PenyediaLokasiDesktop

fun main() = application {
    val driverFactory = DriverFactory()
    Window(onCloseRequest = ::exitApplication, title = "KelompokBelajar") {
        App(driverFactory, PenyediaLokasiDesktop())
    }
}
