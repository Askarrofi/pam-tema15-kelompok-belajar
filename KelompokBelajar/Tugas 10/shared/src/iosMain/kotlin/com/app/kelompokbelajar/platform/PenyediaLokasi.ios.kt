package com.app.kelompokbelajar.platform

/**
 * Kelompok ini tidak memakai Mac, jadi implementasi iOS belum mengambil GPS.
 * Nilai null membuat pengguna memilih gedung dari daftar, sama seperti desktop.
 * Jika nanti tersedia Mac, ganti dengan CLLocationManager.
 */
class PenyediaLokasiIos : PenyediaLokasi {
    override suspend fun sekarang(): Koordinat? = null
}
