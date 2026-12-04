package com.app.kelompokbelajar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.app.kelompokbelajar.di.modulPlatformAndroid

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val modulPlatform = modulPlatformAndroid(
            context = applicationContext,
            kunciGemini = BuildConfig.GEMINI_API_KEY
        )
        setContent {
            App(modulPlatform)
        }
    }
}
