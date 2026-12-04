package com.app.kelompokbelajar.data

import com.app.kelompokbelajar.model.KelompokBelajar
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.update

class SumberKelompokPalsu : Sumber<KelompokBelajar> {
    private val daftar = MutableStateFlow(daftarKelompokContoh)

    override suspend fun semua(): List<KelompokBelajar> {
        delay(500)
        return daftar.value
    }

    override suspend fun ambil(id: Int): KelompokBelajar =
        daftar.value.firstOrNull { it.id == id }
            ?: throw NoSuchElementException("Kelompok tidak ditemukan")

    override fun pantau(id: Int): Flow<KelompokBelajar> =
        daftar.mapNotNull { semua -> semua.firstOrNull { it.id == id } }

    override suspend fun kirim(baru: KelompokBelajar): KelompokBelajar {
        delay(400)
        val tersimpan = baru.copy(
            id = (daftar.value.maxOfOrNull { it.id } ?: 0) + 1
        )
        daftar.update { it + tersimpan }
        return tersimpan
    }
}
