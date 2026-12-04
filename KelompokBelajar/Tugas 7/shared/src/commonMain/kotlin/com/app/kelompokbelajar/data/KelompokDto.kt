package com.app.kelompokbelajar.data

import com.app.kelompokbelajar.model.KelompokBelajar
import com.app.kelompokbelajar.model.Matakuliah
import com.app.kelompokbelajar.model.Status
import kotlinx.serialization.Serializable

@Serializable
data class KelompokDto(
    val id: Int,
    val nama: String,
    val kodeMatakuliah: String,
    val namaMatakuliah: String,
    val sks: Int = 0,
    val lokasi: String,
    val tautanGrup: String? = null,
    val status: String,
    val pertemuanKe: Int? = null,
    val ringkasan: String? = null
)

@Serializable
data class KelompokBaruDto(
    val nama: String,
    val kodeMatakuliah: String,
    val namaMatakuliah: String,
    val sks: Int,
    val lokasi: String,
    val tautanGrup: String? = null,
    val status: String = "Dibuka",
    val pertemuanKe: Int? = null,
    val ringkasan: String? = null
)

fun KelompokDto.keKelompok(): KelompokBelajar = KelompokBelajar(
    id = id,
    nama = nama,
    matakuliah = Matakuliah(kodeMatakuliah, namaMatakuliah, sks),
    lokasi = lokasi,
    tautanGrup = tautanGrup?.takeIf { it.isNotBlank() },
    status = when (status.lowercase()) {
        "berjalan" -> Status.Berjalan(pertemuanKe ?: 1)
        "selesai" -> Status.Selesai(ringkasan.orEmpty())
        else -> Status.Dibuka
    }
)

fun KelompokBelajar.keBaruDto(): KelompokBaruDto = KelompokBaruDto(
    nama = nama,
    kodeMatakuliah = matakuliah.kode,
    namaMatakuliah = matakuliah.nama,
    sks = matakuliah.sks,
    lokasi = lokasi,
    tautanGrup = tautanGrup,
    status = when (status) {
        Status.Dibuka -> "Dibuka"
        is Status.Berjalan -> "Berjalan"
        is Status.Selesai -> "Selesai"
    },
    pertemuanKe = (status as? Status.Berjalan)?.pertemuanKe,
    ringkasan = (status as? Status.Selesai)?.ringkasan
)
