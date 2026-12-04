package com.app.kelompokbelajar.domain

import com.app.kelompokbelajar.data.DataGedung
import com.app.kelompokbelajar.platform.Koordinat
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GedungTerdekatTest {

    @Test
    fun memilihGedungDenganSelisihTerkecil() {
        val gedung = mapOf(
            "GKU 1" to Koordinat(1.0, 1.0),
            "GKU 2" to Koordinat(1.0, 3.0),
            "Labtek 1" to Koordinat(4.0, 1.0)
        )

        assertEquals("GKU 2", gedungTerdekat(Koordinat(1.2, 2.4), gedung))
    }

    @Test
    fun daftarKosongMengembalikanNull() {
        assertNull(gedungTerdekat(Koordinat(0.0, 0.0), emptyMap()))
    }

    @Test
    fun dataGedungTidakKosong() {
        assertTrue(DataGedung.daftar.isNotEmpty())
    }
}
