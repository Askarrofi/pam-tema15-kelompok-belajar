package com.app.kelompokbelajar.data

import com.app.kelompokbelajar.model.KelompokBelajar
import kotlinx.coroutines.flow.Flow

interface Sumber<T> {
    suspend fun semua(): List<T>
    suspend fun ambil(id: Int): T
    fun pantau(id: Int): Flow<T>
    suspend fun kirim(baru: T): T
}

/**
 * Sumber khusus layar daftar. Dipisahkan dari [Sumber] supaya ViewModel daftar
 * tetap bisa diuji dengan fake tanpa membawa SQLDelight atau jaringan.
 */
interface SumberKelompok : Sumber<KelompokBelajar> {
    fun pantauSemua(): Flow<List<KelompokBelajar>>
    suspend fun segarkan()
}
