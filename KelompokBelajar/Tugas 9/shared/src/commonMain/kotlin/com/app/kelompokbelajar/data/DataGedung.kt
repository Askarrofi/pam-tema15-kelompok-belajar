package com.app.kelompokbelajar.data

import com.app.kelompokbelajar.platform.Koordinat

/**
 * Koordinat contoh gedung di sekitar kampus ITERA.
 *
 * Angka ini hanya contoh untuk latihan, bukan hasil survei. Kelompok dapat
 * mengganti nilainya dengan koordinat hasil pengukuran sendiri.
 */
object DataGedung {
    val daftar: Map<String, Koordinat> = linkedMapOf(
        "GKU 1" to Koordinat(-5.3579, 105.3147),
        "GKU 2" to Koordinat(-5.3587, 105.3156),
        "Labtek 1" to Koordinat(-5.3568, 105.3162),
        "Perpustakaan" to Koordinat(-5.3594, 105.3138),
        "Gedung A" to Koordinat(-5.3557, 105.3141)
    )

    val nama: List<String> = daftar.keys.toList()
}
