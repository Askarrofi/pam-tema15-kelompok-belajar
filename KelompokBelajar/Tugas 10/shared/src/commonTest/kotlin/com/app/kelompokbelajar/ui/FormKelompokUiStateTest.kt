package com.app.kelompokbelajar.ui

import com.app.kelompokbelajar.data.DataMatakuliah
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Aturan tombol Simpan diuji terpisah dari Compose. Dengan begitu logika
 * validasi cepat diuji dan tidak perlu merender layar.
 */
class FormKelompokUiStateTest {

    @Test
    fun stateAwalBelumBisaDisimpan() {
        assertFalse(FormKelompokUiState().bisaSimpan)
    }

    @Test
    fun namaDanLokasiKosongTidakBisaDisimpan() {
        val state = FormKelompokUiState(
            nama = "  ",
            lokasi = "",
            matakuliah = DataMatakuliah.asd
        )

        assertFalse(state.bisaSimpan)
    }

    @Test
    fun mataKuliahBelumDipilihTidakBisaDisimpan() {
        val state = FormKelompokUiState(
            nama = "Belajar ASD",
            lokasi = "Perpustakaan"
        )

        assertFalse(state.bisaSimpan)
    }

    @Test
    fun dataLengkapBisaDisimpan() {
        val state = FormKelompokUiState(
            nama = "Belajar ASD",
            lokasi = "Perpustakaan",
            matakuliah = DataMatakuliah.asd
        )

        assertTrue(state.bisaSimpan)
    }

    @Test
    fun saatMengirimTidakBisaDisimpanLagi() {
        val state = FormKelompokUiState(
            nama = "Belajar ASD",
            lokasi = "Perpustakaan",
            matakuliah = DataMatakuliah.asd,
            sedangMengirim = true
        )

        assertFalse(state.bisaSimpan)
    }
}
