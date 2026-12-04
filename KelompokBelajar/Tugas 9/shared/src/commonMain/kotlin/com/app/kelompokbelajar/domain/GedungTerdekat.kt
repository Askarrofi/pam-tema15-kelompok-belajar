package com.app.kelompokbelajar.domain

import com.app.kelompokbelajar.platform.Koordinat
import kotlin.math.pow

/**
 * Mencari gedung dengan selisih kuadrat lintang/bujur terkecil.
 *
 * Untuk area kampus, perbandingan ini cukup untuk menentukan gedung terdekat.
 * Hasilnya adalah nama gedung, bukan jarak dalam meter. Kalau butuh jarak meter,
 * gunakan rumus haversine.
 */
fun gedungTerdekat(
    posisi: Koordinat,
    gedung: Map<String, Koordinat>
): String? = gedung.minByOrNull { (_, g) ->
    (g.lat - posisi.lat).pow(2) + (g.lon - posisi.lon).pow(2)
}?.key
