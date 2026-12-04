package com.app.kelompokbelajar.data

import com.app.kelompokbelajar.db.KelompokBelajarDb
import com.app.kelompokbelajar.db.KelompokEntity
import com.app.kelompokbelajar.model.KelompokBelajar
import com.app.kelompokbelajar.model.Matakuliah
import com.app.kelompokbelajar.model.Status
import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SumberKelompokOffline(
    private val db: KelompokBelajarDb,
    private val api: KelompokApi
) : SumberKelompok {

    override suspend fun semua(): List<KelompokBelajar> =
        db.kelompokQueries.semua().executeAsList().map { it.keKelompok() }

    override suspend fun ambil(id: Int): KelompokBelajar =
        db.kelompokQueries.byId(id.toLong()).executeAsOne().keKelompok()

    override fun pantau(id: Int): Flow<KelompokBelajar> =
        db.kelompokQueries.byId(id.toLong())
            .asFlow()
            .mapToOneOrNull(Dispatchers.Default)
            .map { it?.keKelompok() ?: error("Kelompok tidak ditemukan") }

    override suspend fun kirim(baru: KelompokBelajar): KelompokBelajar =
        api.kirim(baru.keBaruDto()).keKelompok().also { simpan(it) }

    override fun pantauSemua(): Flow<List<KelompokBelajar>> =
        db.kelompokQueries.semua()
            .asFlow()
            .mapToList(Dispatchers.Default)
            .map { daftar -> daftar.map { it.keKelompok() } }

    override suspend fun segarkan() {
        val dariServer = api.semua().map { it.keKelompok() }
        db.transaction {
            db.kelompokQueries.hapusSemua()
            dariServer.forEach { simpan(it) }
        }
    }

    fun simpan(kelompok: KelompokBelajar) {
        db.kelompokQueries.simpan(
            id = kelompok.id.toLong(),
            nama = kelompok.nama,
            kodeMatakuliah = kelompok.matakuliah.kode,
            namaMatakuliah = kelompok.matakuliah.nama,
            sks = kelompok.matakuliah.sks.toLong(),
            lokasi = kelompok.lokasi,
            tautanGrup = kelompok.tautanGrup,
            status = when (kelompok.status) {
                Status.Dibuka -> "Dibuka"
                is Status.Berjalan -> "Berjalan"
                is Status.Selesai -> "Selesai"
            },
            pertemuanKe = (kelompok.status as? Status.Berjalan)?.pertemuanKe?.toLong(),
            ringkasan = (kelompok.status as? Status.Selesai)?.ringkasan
        )
    }
}

fun KelompokEntity.keKelompok(): KelompokBelajar = KelompokBelajar(
    id = id.toInt(),
    nama = nama,
    matakuliah = Matakuliah(kodeMatakuliah, namaMatakuliah, sks.toInt()),
    lokasi = lokasi,
    tautanGrup = tautanGrup?.takeIf { it.isNotBlank() },
    status = when (status.lowercase()) {
        "berjalan" -> Status.Berjalan(pertemuanKe?.toInt() ?: 1)
        "selesai" -> Status.Selesai(ringkasan.orEmpty())
        else -> Status.Dibuka
    }
)
