package com.app.kelompokbelajar.ai

import kotlinx.coroutines.delay

interface AsistenLaporan {
    suspend fun sarankan(isi: String): Result<SaranLaporan>
}

class AsistenPalsu : AsistenLaporan {
    override suspend fun sarankan(isi: String): Result<SaranLaporan> {
        delay(1000)
        return Result.success(
            SaranLaporan(
                nama = "Belajar Bersama",
                matakuliah = "Algoritma dan Struktur Data",
                lokasi = "Perpustakaan",
                alasan = "data palsu"
            )
        )
    }
}
