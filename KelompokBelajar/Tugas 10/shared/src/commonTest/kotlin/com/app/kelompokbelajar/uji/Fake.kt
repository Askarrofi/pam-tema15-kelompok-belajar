package com.app.kelompokbelajar.uji

import com.app.kelompokbelajar.ai.AsistenLaporan
import com.app.kelompokbelajar.ai.SaranLaporan
import com.app.kelompokbelajar.data.DrafKelompok
import com.app.kelompokbelajar.data.PenyimpanDraf
import com.app.kelompokbelajar.data.SumberKelompok
import com.app.kelompokbelajar.model.KelompokBelajar
import com.app.kelompokbelajar.model.Matakuliah
import com.app.kelompokbelajar.model.Status
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.mapNotNull

/**
 * Sumber palsu yang dipakai semua uji. Tidak menyentuh SQLDelight maupun
 * jaringan, sehingga hasil uji cepat dan tidak bergantung pada server.
 */
class SumberUji(
    daftarAwal: List<KelompokBelajar> = listOf(contohKelompok(1)),
    var gagalKirim: Boolean = false,
    var gagalSegarkan: Boolean = false
) : SumberKelompok {
    private val _daftar = MutableStateFlow(daftarAwal)
    val terkirim: MutableList<KelompokBelajar> = mutableListOf()
    var jumlahSegarkan: Int = 0
        private set

    override suspend fun semua(): List<KelompokBelajar> = _daftar.value

    override suspend fun ambil(id: Int): KelompokBelajar =
        _daftar.value.firstOrNull { it.id == id }
            ?: error("Kelompok $id tidak ada")

    override fun pantau(id: Int): Flow<KelompokBelajar> =
        _daftar.mapNotNull { semua -> semua.firstOrNull { it.id == id } }

    override suspend fun kirim(baru: KelompokBelajar): KelompokBelajar {
        if (gagalKirim) error("jaringan mati")
        val tersimpan = baru.copy(id = (_daftar.value.maxOfOrNull { it.id } ?: 0) + 1)
        terkirim += tersimpan
        _daftar.value = _daftar.value + tersimpan
        return tersimpan
    }

    override fun pantauSemua(): Flow<List<KelompokBelajar>> = _daftar

    override suspend fun segarkan() {
        jumlahSegarkan += 1
        if (gagalSegarkan) error("offline")
    }
}

/** Draf di memori, pengganti DrafQueries SQLDelight saat pengujian. */
class PenyimpanDrafUji(var isi: DrafKelompok? = null) : PenyimpanDraf {
    var jumlahSimpan: Int = 0
        private set

    override fun ambil(): DrafKelompok? = isi

    override fun simpan(draf: DrafKelompok) {
        isi = draf
        jumlahSimpan += 1
    }

    override fun hapus() {
        isi = null
    }
}

/** Asisten yang selalu gagal, untuk menguji jalur kesalahan. */
class AsistenGagal(private val pesan: String = "gagal") : AsistenLaporan {
    override suspend fun sarankan(isi: String): Result<SaranLaporan> =
        Result.failure(IllegalStateException(pesan))
}

/** Asisten yang langsung memberi saran tanpa jeda. */
class AsistenLangsung(private val saran: SaranLaporan = SARAN_CONTOH) : AsistenLaporan {
    var terakhirDiminta: String? = null
        private set

    override suspend fun sarankan(isi: String): Result<SaranLaporan> {
        terakhirDiminta = isi
        return Result.success(saran)
    }
}

fun contohKelompok(
    id: Int,
    status: Status = Status.Dibuka,
    nama: String = "Kelompok $id"
) = KelompokBelajar(
    id = id,
    nama = nama,
    matakuliah = Matakuliah("IF25-22017", "Pengembangan Aplikasi Mobile", 3),
    lokasi = "GKU 1",
    tautanGrup = null,
    status = status
)

fun contohDraf(
    nama: String = "Belajar ASD",
    lokasi: String = "Perpustakaan",
    tautanGrup: String = "",
    matakuliah: Matakuliah = Matakuliah("IF25-12003", "Algoritma dan Struktur Data", 4)
) = DrafKelompok(
    nama = nama,
    lokasi = lokasi,
    tautanGrup = tautanGrup,
    kodeMatakuliah = matakuliah.kode,
    namaMatakuliah = matakuliah.nama,
    sks = matakuliah.sks
)

val SARAN_CONTOH = SaranLaporan(
    nama = "Belajar Bersama",
    matakuliah = "Algoritma dan Struktur Data",
    lokasi = "Perpustakaan",
    alasan = "data uji"
)
