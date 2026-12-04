package com.app.kelompokbelajar

import androidx.compose.ui.window.ComposeUIViewController
import com.app.kelompokbelajar.di.modulPlatformIos

fun MainViewController() = ComposeUIViewController {
    App(modulPlatformIos(""))
}
