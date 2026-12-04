package com.app.kelompokbelajar.di

import android.content.Context
import com.app.kelompokbelajar.data.DriverFactory
import com.app.kelompokbelajar.platform.PenyediaLokasi
import com.app.kelompokbelajar.platform.PenyediaLokasiAndroid
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * Bagian DI yang hanya bisa dibuat di Android: context untuk database dan
 * layanan lokasi, serta kunci API yang dibaca dari BuildConfig.
 */
fun modulPlatformAndroid(context: Context, kunciGemini: String): Module = module {
    single { DriverFactory(context) }
    single<PenyediaLokasi> { PenyediaLokasiAndroid(context) }
    single { KonfigurasiAplikasi(kunciGemini) }
}
