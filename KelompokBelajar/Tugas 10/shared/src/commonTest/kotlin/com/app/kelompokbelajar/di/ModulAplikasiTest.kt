package com.app.kelompokbelajar.di

import com.app.kelompokbelajar.ai.AsistenLaporan
import com.app.kelompokbelajar.ai.AsistenPalsu
import com.app.kelompokbelajar.data.PenyimpanDraf
import com.app.kelompokbelajar.data.Sumber
import com.app.kelompokbelajar.data.SumberKelompok
import com.app.kelompokbelajar.model.KelompokBelajar
import com.app.kelompokbelajar.platform.PenyediaLokasi
import com.app.kelompokbelajar.platform.PenyediaLokasiPalsu
import com.app.kelompokbelajar.ui.AsistenViewModel
import com.app.kelompokbelajar.ui.DaftarViewModel
import com.app.kelompokbelajar.ui.DetailViewModel
import com.app.kelompokbelajar.ui.FormKelompokViewModel
import com.app.kelompokbelajar.uji.PenyimpanDrafUji
import com.app.kelompokbelajar.uji.SumberUji
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.core.module.Module
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module
import org.koin.test.KoinTest
import org.koin.test.get
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Uji modul Koin: modul data asli diganti modul uji supaya tidak membuka
 * database atau jaringan. Ini pola yang dianjurkan Modul 10.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ModulAplikasiTest : KoinTest {

    private val dispatcher = StandardTestDispatcher()

    private fun modulUji(): Module = module {
        single<SumberKelompok> { SumberUji() }
        single<Sumber<KelompokBelajar>> { get<SumberKelompok>() }
        single<PenyimpanDraf> { PenyimpanDrafUji() }
        single<PenyediaLokasi> { PenyediaLokasiPalsu() }
        single<AsistenLaporan> { AsistenPalsu() }
    }

    @BeforeTest
    fun sebelum() {
        Dispatchers.setMain(dispatcher)
        startKoin {
            modules(uiModule, modulUji())
        }
    }

    @AfterTest
    fun sesudah() {
        stopKoin()
        Dispatchers.resetMain()
    }

    @Test
    fun semuaViewModelDapatDibuat() {
        val daftar: DaftarViewModel = get()
        val form: FormKelompokViewModel = get()
        val asisten: AsistenViewModel = get()

        assertIs<DaftarViewModel>(daftar)
        assertIs<FormKelompokViewModel>(form)
        assertIs<AsistenViewModel>(asisten)
    }

    @Test
    fun detailViewModelMenerimaParameterId() {
        val detail = get<DetailViewModel> { parametersOf(1) }

        assertNotNull(detail)
    }

    @Test
    fun modulUjiMenggantikanSumberAsli() {
        val sumber = assertIs<SumberUji>(get<SumberKelompok>())

        assertTrue(sumber.terkirim.isEmpty())
    }
}
