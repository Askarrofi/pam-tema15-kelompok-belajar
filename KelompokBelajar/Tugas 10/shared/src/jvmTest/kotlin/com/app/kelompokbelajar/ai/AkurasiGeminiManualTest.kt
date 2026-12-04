package com.app.kelompokbelajar.ai

import kotlinx.coroutines.runBlocking
import kotlin.test.Test

/**
 * Pengukuran akurasi ke Gemini asli. Tes ini tidak memakai kuota bila
 * GEMINI_API_KEY belum diisi. Jalankan dengan:
 *
 *   GEMINI_API_KEY=... ./gradlew :shared:jvmTest --tests "*AkurasiGeminiManualTest*"
 */
class AkurasiGeminiManualTest {

    @Test
    fun ukurAkurasiSepuluhKasusBilaKunciTersedia() = runBlocking {
        val kunci = System.getenv("GEMINI_API_KEY").orEmpty()
        if (kunci.isBlank()) {
            println("Akurasi Gemini dilewati: set GEMINI_API_KEY untuk menjalankan 10 kasus uji.")
            return@runBlocking
        }

        val client = buatClientGemini()
        try {
            val asisten = AsistenGemini(client, kunci)
            val jawaban = KASUS_UJI.map { kasus ->
                val saran = asisten.sarankan(kasus.deskripsi).getOrElse { error ->
                    println("GAGAL: ${kasus.deskripsi} -> ${error.message}")
                    SaranLaporan("", "", "")
                }
                println(
                    "${kasus.deskripsi}\n" +
                        "  benar: ${kasus.matakuliahBenar} / ${kasus.lokasiBenar}\n" +
                        "  AI   : ${saran.matakuliah} / ${saran.lokasi}"
                )
                saran
            }
            val hasil = hitungAkurasi(KASUS_UJI, jawaban)
            println("Akurasi: ${hasil.cocok} dari ${hasil.total} = ${hasil.persen}%")
        } finally {
            client.close()
        }
    }
}
