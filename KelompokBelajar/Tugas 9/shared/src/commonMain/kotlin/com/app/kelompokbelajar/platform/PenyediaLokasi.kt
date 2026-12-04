package com.app.kelompokbelajar.platform

/**
 * Titik koordinat sederhana. Dipakai di commonMain karena hanya berisi dua angka
 * dan tersedia di semua platform.
 */
data class Koordinat(val lat: Double, val lon: Double)

/**
 * Kebutuhan lokasi ditulis sebagai interface, bukan expect/actual, karena
 * mengambil lokasi butuh waktu, bisa gagal, dan perlu diganti versi palsu saat
 * pengujian. Implementasi tiap platform diberikan dari titik masuk aplikasi.
 */
interface PenyediaLokasi {
    /**
     * Mengembalikan null bila izin ditolak, lokasi belum didapat, atau platform
     * memang tidak menyediakan lokasi.
     */
    suspend fun sekarang(): Koordinat?
}

/**
 * Versi palsu untuk pengujian: selalu mengembalikan koordinat tetap tanpa GPS
 * dan tanpa izin.
 */
class PenyediaLokasiPalsu(
    private val koordinat: Koordinat? = Koordinat(-5.3586, 105.3147)
) : PenyediaLokasi {
    override suspend fun sekarang(): Koordinat? = koordinat
}
