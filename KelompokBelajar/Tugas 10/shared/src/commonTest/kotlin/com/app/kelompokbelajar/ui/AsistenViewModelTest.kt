package com.app.kelompokbelajar.ui

import com.app.kelompokbelajar.ai.AsistenPalsu
import com.app.kelompokbelajar.uji.AsistenGagal
import com.app.kelompokbelajar.uji.AsistenLangsung
import com.app.kelompokbelajar.uji.SARAN_CONTOH
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertSame
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class AsistenViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun sebelum() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun sesudah() {
        Dispatchers.resetMain()
    }

    @Test
    fun deskripsiKosongTidakMemanggilAsisten() = runTest(dispatcher) {
        val asisten = AsistenLangsung()
        val viewModel = AsistenViewModel(asisten)

        viewModel.minta("   ")
        advanceUntilIdle()

        assertEquals(null, asisten.terakhirDiminta)
        assertSame(AsistenUiState.Kosong, viewModel.ui.value)
    }

    @Test
    fun mintaBerhasilMenampilkanSaran() = runTest(dispatcher) {
        val asisten = AsistenLangsung()
        val viewModel = AsistenViewModel(asisten)

        viewModel.minta("butuh teman belajar ASD")
        advanceUntilIdle()

        assertEquals("butuh teman belajar ASD", asisten.terakhirDiminta)
        val state = assertIs<AsistenUiState.Saran>(viewModel.ui.value)
        assertEquals(SARAN_CONTOH, state.isi)
    }

    @Test
    fun mintaMemakaiAsistenPalsuYangButuhWaktu() = runTest(dispatcher) {
        val viewModel = AsistenViewModel(AsistenPalsu())

        viewModel.minta("butuh teman belajar ASD")
        runCurrent()
        assertEquals(AsistenUiState.Memuat, viewModel.ui.value)

        advanceUntilIdle()

        val state = assertIs<AsistenUiState.Saran>(viewModel.ui.value)
        assertEquals("Belajar Bersama", state.isi.nama)
    }

    @Test
    fun mintaGagalMenampilkanPesanRamah() = runTest(dispatcher) {
        val viewModel = AsistenViewModel(AsistenGagal())

        viewModel.minta("butuh teman belajar ASD")
        advanceUntilIdle()

        val state = assertIs<AsistenUiState.Gagal>(viewModel.ui.value)
        assertTrue(state.pesan.contains("isi form secara manual"))
    }

    @Test
    fun abaikanMengembalikanKeKeadaanKosong() = runTest(dispatcher) {
        val viewModel = AsistenViewModel(AsistenLangsung())
        viewModel.minta("butuh teman belajar ASD")
        advanceUntilIdle()
        assertIs<AsistenUiState.Saran>(viewModel.ui.value)

        viewModel.abaikan()

        assertSame(AsistenUiState.Kosong, viewModel.ui.value)
    }
}
