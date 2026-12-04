package com.app.kelompokbelajar.data

import com.app.kelompokbelajar.model.KelompokBelajar
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class SumberKelompokJaringan(private val api: KelompokApi) : Sumber<KelompokBelajar> {
    override suspend fun semua(): List<KelompokBelajar> =
        api.semua().map { it.keKelompok() }

    override suspend fun ambil(id: Int): KelompokBelajar =
        api.ambil(id).keKelompok()

    override fun pantau(id: Int): Flow<KelompokBelajar> = flow {
        emit(ambil(id))
    }

    override suspend fun kirim(baru: KelompokBelajar): KelompokBelajar =
        api.kirim(baru.keBaruDto()).keKelompok()
}
