package com.app.kelompokbelajar.di

import com.app.kelompokbelajar.data.DriverFactory
import com.app.kelompokbelajar.platform.PenyediaLokasi
import com.app.kelompokbelajar.platform.PenyediaLokasiIos
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * Bagian DI untuk iOS. Kunci Gemini diisi dari titik masuk platform.
 */
fun modulPlatformIos(kunciGemini: String): Module = module {
    single { DriverFactory() }
    single<PenyediaLokasi> { PenyediaLokasiIos() }
    single { KonfigurasiAplikasi(kunciGemini) }
}
