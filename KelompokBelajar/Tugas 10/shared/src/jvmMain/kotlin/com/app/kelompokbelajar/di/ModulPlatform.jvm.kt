package com.app.kelompokbelajar.di

import com.app.kelompokbelajar.data.DriverFactory
import com.app.kelompokbelajar.platform.PenyediaLokasi
import com.app.kelompokbelajar.platform.PenyediaLokasiDesktop
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * Bagian DI untuk desktop. Kunci Gemini dibaca dari environment variable,
 * karena desktop tidak punya BuildConfig seperti Android.
 */
fun modulPlatformDesktop(kunciGemini: String): Module = module {
    single { DriverFactory() }
    single<PenyediaLokasi> { PenyediaLokasiDesktop() }
    single { KonfigurasiAplikasi(kunciGemini) }
}
