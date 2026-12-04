package com.app.kelompokbelajar.ui

import com.app.kelompokbelajar.ai.SaranLaporan
import com.app.kelompokbelajar.data.DataMatakuliah
import com.app.kelompokbelajar.platform.PenyediaLokasiPalsu
import com.app.kelompokbelajar.uji.PenyimpanDrafUji
import com.app.kelompokbelajar.uji.SumberUji
import com.app.kelompokbelajar.uji.contohDraf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class FormKelompokViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun sebelum() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun sesudah() {
        Dispatchers.resetMain()
    }

    private fun buatViewModel(
        sumber: SumberUji = SumberUji(),
        draf: PenyimpanDrafUji = PenyimpanDrafUji()
    ) = FormKelompokViewModel(sumber, draf, PenyediaLokasiPalsu())

    @Test
    fun memuatDrafYangTersimpan() = runTest(dispatcher) {
        val viewModel = buatViewModel(draf = PenyimpanDrafUji(contohDraf()))

        val state = viewModel.uiState.value
        assertEquals("Belajar ASD", state.nama)
        assertEquals("Perpustakaan", state.lokasi)
        assertEquals("IF25-12003", state.matakuliah.kode)
        assertEquals(4, state.matakuliah.sks)
    }

    @Test
    fun ubahNamaDipotongMenjadiEmpatPuluhKarakter() = runTest(dispatcher) {
        val viewModel = buatViewModel()

        viewModel.ubahNama("a".repeat(60))

        assertEquals(40, viewModel.uiState.value.nama.length)
    }

    @Test
    fun ubahLokasiMenghapusPesanIzin() = runTest(dispatcher) {
        val viewModel = buatViewModel()
        viewModel.tolakIzinLokasi()

        viewModel.ubahLokasi("GKU 2")

        val state = viewModel.uiState.value
        assertEquals("GKU 2", state.lokasi)
        assertNull(state.pesanLokasi)
        assertFalse(state.izinLokasiDitolak)
    }

    @Test
    fun terapkanSaranMengisiFormDanMenandaiSumberAi() = runTest(dispatcher) {
        val viewModel = buatViewModel()

        viewModel.terapkanSaran(
            SaranLaporan(
                nama = "Belajar ASD UTS",
                matakuliah = "Algoritma dan Struktur Data",
                lokasi = "Perpustakaan"
            )
        )

        val state = viewModel.uiState.value
        assertEquals("Belajar ASD UTS", state.nama)
        assertEquals("Perpustakaan", state.lokasi)
        assertEquals(DataMatakuliah.asd, state.matakuliah)
        assertTrue(state.dariSaranAi)
    }

    @Test
    fun kirimBerhasilMengosongkanDrafDanMenandaiTerkirim() = runTest(dispatcher) {
        val sumber = SumberUji()
        val draf = PenyimpanDrafUji()
        val viewModel = buatViewModel(sumber = sumber, draf = draf)
        viewModel.ubahNama("Belajar ASD")
        viewModel.ubahLokasi("Perpustakaan")
        viewModel.ubahMatakuliah(DataMatakuliah.asd)

        viewModel.kirim()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(1, sumber.terkirim.size)
        assertEquals("Belajar ASD", sumber.terkirim.single().nama)
        assertTrue(state.terkirim)
        assertEquals("Kelompok berhasil ditambahkan", state.pesan)
        assertNull(draf.isi)
    }

    @Test
    fun kirimGagalMenampilkanPesanDanTidakMenandaiTerkirim() = runTest(dispatcher) {
        val sumber = SumberUji(gagalKirim = true)
        val draf = PenyimpanDrafUji()
        val viewModel = buatViewModel(sumber = sumber, draf = draf)
        viewModel.ubahNama("Belajar ASD")
        viewModel.ubahLokasi("Perpustakaan")
        viewModel.ubahMatakuliah(DataMatakuliah.asd)

        viewModel.kirim()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.terkirim)
        assertFalse(state.sedangMengirim)
        val pesan = assertNotNull(state.pesan)
        assertTrue(pesan.contains("Tidak bisa terhubung"))
        assertTrue(sumber.terkirim.isEmpty())
    }

    @Test
    fun kirimDenganDataBelumLengkapDiabaikan() = runTest(dispatcher) {
        val sumber = SumberUji()
        val viewModel = buatViewModel(sumber = sumber)
        viewModel.ubahNama("Belajar ASD")

        viewModel.kirim()
        advanceUntilIdle()

        assertTrue(sumber.terkirim.isEmpty())
        assertFalse(viewModel.uiState.value.terkirim)
    }
}
