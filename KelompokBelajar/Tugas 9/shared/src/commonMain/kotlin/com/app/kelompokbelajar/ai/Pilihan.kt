package com.app.kelompokbelajar.ai

import com.app.kelompokbelajar.data.DataGedung
import com.app.kelompokbelajar.data.DataMatakuliah

// Daftar pilihan yang sama dipakai form, prompt, dan skema (Modul 9 Langkah 3).
val MATAKULIAH: List<String> = DataMatakuliah.daftar.map { it.nama }
val LOKASI: List<String> = DataGedung.nama + listOf("Online", "Tidak disebut")
