package com.app.kelompokbelajar

import androidx.compose.ui.window.ComposeUIViewController
import com.app.kelompokbelajar.data.DriverFactory

fun MainViewController() = ComposeUIViewController { App(DriverFactory()) }
