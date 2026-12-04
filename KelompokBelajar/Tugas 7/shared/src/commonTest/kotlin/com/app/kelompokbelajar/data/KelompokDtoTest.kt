package com.app.kelompokbelajar.data

import com.app.kelompokbelajar.model.Status
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class KelompokDtoTest {

    private fun dto(
        status: String,
        tautanGrup: String? = null,
        pertemuanKe: Int? = null,
        ringkasan: String? = null
    ) = KelompokDto(
        id = 7,
        nama = "Kelompok Uji",
        kodeMatakuliah = "IF25-22017",
        namaMatakuliah = "Pengembangan Aplikasi Mobile",
        sks = 3,
        lokasi = "Lab PAM",
        tautanGrup = tautanGrup,
        status = status,
        pertemuanKe = pertemuanKe,
        ringkasan = ringkasan
    )

    @Test
    fun statusDibukaDipetakan() {
        assertEquals(Status.Dibuka, dto("Dibuka").keKelompok().status)
    }

    @Test
    fun statusBerjalanMembawaPertemuan() {
        assertEquals(
            Status.Berjalan(3),
            dto("Berjalan", pertemuanKe = 3).keKelompok().status
        )
    }

    @Test
    fun statusSelesaiMembawaRingkasan() {
        assertEquals(
            Status.Selesai("Materi selesai"),
            dto("Selesai", ringkasan = "Materi selesai").keKelompok().status
        )
    }

    @Test
    fun tautanKosongMenjadiNull() {
        assertNull(dto("Dibuka", tautanGrup = "").keKelompok().tautanGrup)
    }

    @Test
    fun modelKembaliMenjadiDto() {
        val kelompok = dto("Berjalan", pertemuanKe = 2).keKelompok()
        val baru = kelompok.keBaruDto()

        assertEquals(kelompok.nama, baru.nama)
        assertEquals(kelompok.matakuliah.kode, baru.kodeMatakuliah)
        assertEquals("Berjalan", baru.status)
        assertEquals(2, baru.pertemuanKe)
    }
}
