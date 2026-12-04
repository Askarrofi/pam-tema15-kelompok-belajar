package com.app.kelompokbelajar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.app.kelompokbelajar.data.DriverFactory
import com.app.kelompokbelajar.platform.PenyediaLokasiAndroid

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val driverFactory = DriverFactory(applicationContext)
        val penyediaLokasi = PenyediaLokasiAndroid(applicationContext)
        setContent {
            App(driverFactory, penyediaLokasi, BuildConfig.GEMINI_API_KEY)
        }
    }
}
