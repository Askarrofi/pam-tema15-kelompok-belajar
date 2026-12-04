package com.app.kelompokbelajar.di

import com.app.kelompokbelajar.ai.AsistenGemini
import com.app.kelompokbelajar.ai.AsistenLaporan
import com.app.kelompokbelajar.ai.AsistenPalsu
import com.app.kelompokbelajar.data.DriverFactory
import com.app.kelompokbelajar.data.KelompokApi
import com.app.kelompokbelajar.data.PenyimpanDraf
import com.app.kelompokbelajar.data.PenyimpanDrafSqlDelight
import com.app.kelompokbelajar.data.Sumber
import com.app.kelompokbelajar.data.SumberKelompok
import com.app.kelompokbelajar.data.SumberKelompokOffline
import com.app.kelompokbelajar.data.buatClient
import com.app.kelompokbelajar.db.KelompokBelajarDb
import com.app.kelompokbelajar.model.KelompokBelajar
import com.app.kelompokbelajar.ui.AsistenViewModel
import com.app.kelompokbelajar.ui.DaftarViewModel
import com.app.kelompokbelajar.ui.DetailViewModel
import com.app.kelompokbelajar.ui.FormKelompokViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * Nilai khusus platform yang tidak bisa dibuat di commonMain, misalnya kunci
 * API di Android dan Desktop. Titik masuk tiap platform mendaftarkannya.
 */
data class KonfigurasiAplikasi(val kunciGemini: String)

val dataModule = module {
    single { buatClient() }
    single { KelompokApi(get()) }
    single { KelompokBelajarDb(get<DriverFactory>().createDriver()) }

    single<PenyimpanDraf> {
        PenyimpanDrafSqlDelight(get<KelompokBelajarDb>().drafQueries)
    }

    // Satu sumber untuk seluruh aplikasi. Daftar dan detail harus melihat data
    // yang sama setelah laporan baru dikirim.
    single<SumberKelompok> { SumberKelompokOffline(get(), get()) }
    single<Sumber<KelompokBelajar>> { get<SumberKelompok>() }

    single<AsistenLaporan> {
        val kunci = get<KonfigurasiAplikasi>().kunciGemini
        if (kunci.isBlank()) AsistenPalsu() else AsistenGemini(get(), kunci)
    }
}

val uiModule = module {
    viewModel { DaftarViewModel(get()) }
    viewModel { FormKelompokViewModel(get(), get(), get()) }
    viewModel { AsistenViewModel(get()) }
    viewModel { (id: Int) -> DetailViewModel(id, get()) }
}
