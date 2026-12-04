package com.app.kelompokbelajar.ui

import com.app.kelompokbelajar.uji.SumberUji
import com.app.kelompokbelajar.uji.contohKelompok
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class DaftarViewModelTest {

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
    fun menampilkanDaftarDariSumber() = runTest(dispatcher) {
        val sumber = SumberUji(
            daftarAwal = listOf(contohKelompok(1), contohKelompok(2))
        )
        val viewModel = DaftarViewModel(sumber)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(2, state.kelompok.size)
        assertEquals(1, sumber.jumlahSegarkan)
        assertFalse(state.memuat)
        assertNull(state.pesan)
    }

    @Test
    fun segarkanGagalMenampilkanPesanOffline() = runTest(dispatcher) {
        val sumber = SumberUji(gagalSegarkan = true)
        val viewModel = DaftarViewModel(sumber)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.memuat)
        assertTrue(state.pesan!!.contains("Offline"))
    }

    @Test
    fun segarkanKeduaKaliBerhasilMenghapusPesan() = runTest(dispatcher) {
        val sumber = SumberUji(gagalSegarkan = true)
        val viewModel = DaftarViewModel(sumber)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.pesan != null)

        sumber.gagalSegarkan = false
        viewModel.segarkan()
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.pesan)
        assertEquals(2, sumber.jumlahSegarkan)
    }
}
