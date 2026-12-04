package com.app.kelompokbelajar.data

import com.app.kelompokbelajar.db.DrafQueries

/**
 * Isi draf form yang disimpan di perangkat. Dipisahkan dari DrafQueries supaya
 * FormKelompokViewModel bisa diuji dengan DrafUji, tanpa database SQLDelight.
 */
data class DrafKelompok(
    val nama: String,
    val lokasi: String,
    val tautanGrup: String,
    val kodeMatakuliah: String,
    val namaMatakuliah: String,
    val sks: Int
)

interface PenyimpanDraf {
    fun ambil(): DrafKelompok?
    fun simpan(draf: DrafKelompok)
    fun hapus()
}

class PenyimpanDrafSqlDelight(private val queries: DrafQueries) : PenyimpanDraf {
    override fun ambil(): DrafKelompok? =
        queries.ambilDraf().executeAsOneOrNull()?.let { tersimpan ->
            DrafKelompok(
                nama = tersimpan.nama,
                lokasi = tersimpan.lokasi,
                tautanGrup = tersimpan.tautanGrup,
                kodeMatakuliah = tersimpan.kodeMatakuliah,
                namaMatakuliah = tersimpan.namaMatakuliah,
                sks = tersimpan.sks.toInt()
            )
        }

    override fun simpan(draf: DrafKelompok) {
        queries.simpanDraf(
            nama = draf.nama,
            lokasi = draf.lokasi,
            tautanGrup = draf.tautanGrup,
            kodeMatakuliah = draf.kodeMatakuliah,
            namaMatakuliah = draf.namaMatakuliah,
            sks = draf.sks.toLong()
        )
    }

    override fun hapus() {
        queries.hapusDraf()
    }
}
