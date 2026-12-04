package com.app.kelompokbelajar.ai

fun susunPrompt(deskripsi: String) = buildString {
    // peran
    appendLine("Kamu membantu mahasiswa ITERA membuat kelompok belajar.")
    // konteks
    appendLine("Mata kuliah: " + MATAKULIAH.joinToString())
    appendLine("Lokasi: " + LOKASI.joinToString())
    appendLine("Nama kelompok harus singkat, 3 sampai 40 karakter, dan jelas.")
    appendLine("Pilih Tidak disebut bila lokasi tidak disebutkan.")
    // format
    appendLine("Jawab hanya dengan JSON sesuai skema.")
    // contoh
    appendLine("Contoh: butuh teman belajar ASD untuk UTS minggu depan di perpustakaan berarti")
    appendLine("nama Belajar ASD UTS, mata kuliah Algoritma dan Struktur Data, lokasi Perpustakaan.")
    append("Deskripsi pelapor: $deskripsi")
}
