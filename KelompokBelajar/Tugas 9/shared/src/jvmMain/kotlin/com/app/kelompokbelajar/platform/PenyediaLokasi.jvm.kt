package com.app.kelompokbelajar.platform

/**
 * Desktop tidak punya GPS bawaan. Pengguna memilih gedung dari daftar atau
 * mengisi lokasi secara manual di form.
 */
class PenyediaLokasiDesktop : PenyediaLokasi {
    override suspend fun sekarang(): Koordinat? = null
}
