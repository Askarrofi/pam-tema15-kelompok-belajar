package com.app.kelompokbelajar

import androidx.compose.ui.window.ComposeUIViewController
import com.app.kelompokbelajar.data.DriverFactory
import com.app.kelompokbelajar.platform.PenyediaLokasiIos

fun MainViewController() = ComposeUIViewController {
    App(DriverFactory(), PenyediaLokasiIos(), "")
}
