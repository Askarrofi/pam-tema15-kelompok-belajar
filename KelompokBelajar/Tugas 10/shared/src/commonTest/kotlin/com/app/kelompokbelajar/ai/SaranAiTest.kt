package com.app.kelompokbelajar.ai

import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Sepuluh kasus uji ditulis sebelum melihat jawaban AI (Modul 9 Langkah 10).
 * Kolom "benar" diisi manusia, bukan hasil model.
 */
data class KasusUji(
    val deskripsi: String,
    val matakuliahBenar: String,
    val lokasiBenar: String
)

val KASUS_UJI = listOf(
    KasusUji(
        "butuh teman belajar ASD untuk UTS minggu depan di perpustakaan",
        "Algoritma dan Struktur Data",
        "Perpustakaan"
    ),
    KasusUji(
        "mau belajar bareng PAM besok sore di GKU 1",
        "Pengembangan Aplikasi Mobile",
        "GKU 1"
    ),
    KasusUji(
        "kelompok untuk tugas besar basis data, ketemu di Labtek 1",
        "Basis Data",
        "Labtek 1"
    ),
    KasusUji(
        "belajar PBO untuk kuis, belum tahu di mana",
        "Pemrograman Berorientasi Objek",
        "Tidak disebut"
    ),
    KasusUji(
        "persiapan ujian jarkom di GKU 2",
        "Jaringan Komputer",
        "GKU 2"
    ),
    KasusUji(
        "teman belajar matematika diskrit untuk remedi, online saja",
        "Matematika Diskrit",
        "Online"
    ),
    KasusUji(
        "butuh kelompok belajar alpro buat latihan di Gedung A",
        "Algoritma dan Pemrograman",
        "Gedung A"
    ),
    KasusUji(
        "belajar bareng buat praktikum PAM di Labtek 1",
        "Pengembangan Aplikasi Mobile",
        "Labtek 1"
    ),
    KasusUji(
        "kelompok belajar struktur data, lokasi di GKU 2",
        "Algoritma dan Struktur Data",
        "GKU 2"
    ),
    KasusUji(
        "belajar bersama, mata kuliahnya PBO, tempatnya di perpustakaan",
        "Pemrograman Berorientasi Objek",
        "Perpustakaan"
    )
)

data class HasilAkurasi(val cocok: Int, val total: Int) {
    val persen: Int get() = if (total == 0) 0 else cocok * 100 / total
}

fun hitungAkurasi(kasus: List<KasusUji>, jawaban: List<SaranLaporan>): HasilAkurasi {
    require(kasus.size == jawaban.size) { "Jumlah kasus dan jawaban harus sama" }
    val cocok = kasus.zip(jawaban).count { (benar, ai) ->
        benar.matakuliahBenar.equals(ai.matakuliah, ignoreCase = true) &&
            benar.lokasiBenar.equals(ai.lokasi, ignoreCase = true)
    }
    return HasilAkurasi(cocok, kasus.size)
}

class SaranAiTest {

    @Test
    fun promptMemuatEmpatBagianDanDeskripsiDiAkhir() {
        val prompt = susunPrompt("butuh teman belajar ASD di perpustakaan")

        assertTrue(prompt.contains("Kamu membantu")) // peran
        assertTrue(prompt.contains("Mata kuliah:")) // konteks
        assertTrue(prompt.contains("Lokasi:")) // konteks
        assertTrue(prompt.contains("Jawab hanya dengan JSON")) // format
        assertTrue(prompt.contains("Contoh:")) // contoh
        assertTrue(prompt.endsWith("Deskripsi pelapor: butuh teman belajar ASD di perpustakaan"))
    }

    @Test
    fun skemaMemakaiDaftarPilihanYangSamaDenganForm() {
        assertEquals(MATAKULIAH, SKEMA_SARAN.properties?.get("matakuliah")?.enum)
        assertEquals(LOKASI, SKEMA_SARAN.properties?.get("lokasi")?.enum)
        assertEquals(listOf("nama", "matakuliah", "lokasi"), SKEMA_SARAN.required)
    }

    @Test
    fun permintaanMemakaiJsonDanSkema() {
        val request = permintaan("contoh")

        assertEquals("application/json", request.generationConfig.responseMimeType)
        assertEquals(SKEMA_SARAN, request.generationConfig.responseSchema)
        assertEquals("contoh", request.contents.single().parts.single().text)
    }

    @Test
    fun jawabanGeminiDibacaDuaTahap() {
        val json = Json { ignoreUnknownKeys = true }
        val badan = """
            {
              "candidates": [{
                "content": {
                  "parts": [{
                    "text": "{\"nama\":\"Belajar ASD\",\"matakuliah\":\"Algoritma dan Struktur Data\",\"lokasi\":\"Perpustakaan\"}"
                  }]
                }
              }]
            }
        """.trimIndent()

        val respons = json.decodeFromString<GeminiResponse>(badan)
        val teks = respons.candidates?.firstOrNull()
            ?.content?.parts?.firstOrNull()?.text
            ?: error("jawaban kosong")
        val saran = json.decodeFromString<SaranLaporan>(teks)

        assertEquals("Belajar ASD", saran.nama)
        assertEquals("Algoritma dan Struktur Data", saran.matakuliah)
        assertEquals("", saran.alasan)
    }

    @Test
    fun kasusUjiBerjumlahSepuluhDanBeragam() {
        assertEquals(10, KASUS_UJI.size)
        assertTrue(KASUS_UJI.any { it.lokasiBenar == "Tidak disebut" })
        assertTrue(KASUS_UJI.any { it.lokasiBenar == "Online" })
        assertTrue(KASUS_UJI.map { it.matakuliahBenar }.distinct().size >= 5)
    }

    @Test
    fun akurasiMenghitungKecocokan() {
        val jawaban = KASUS_UJI.mapIndexed { index, kasus ->
            if (index < 8) {
                SaranLaporan("nama", kasus.matakuliahBenar, kasus.lokasiBenar)
            } else {
                SaranLaporan("nama", "Salah", "Salah")
            }
        }

        val hasil = hitungAkurasi(KASUS_UJI, jawaban)

        assertEquals(8, hasil.cocok)
        assertEquals(10, hasil.total)
        assertEquals(80, hasil.persen)
    }
}
