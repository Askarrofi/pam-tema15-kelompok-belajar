package com.app.kelompokbelajar.data

import com.app.kelompokbelajar.model.KelompokBelajar
import com.app.kelompokbelajar.model.Status

val daftarKelompokContoh: List<KelompokBelajar> = listOf(
    KelompokBelajar(1, "Pejuang Mobile", DataMatakuliah.pam, "GKU1 201", null),
    KelompokBelajar(2, "ASD Santuy", DataMatakuliah.asd, "Perpustakaan GKU2", null, Status.Berjalan(2)),
    KelompokBelajar(3, "Alpro Pagi", DataMatakuliah.alpro, "GKU2 305", null, Status.Selesai("Bab 1 sampai 3 selesai")),
    KelompokBelajar(4, "Basdat Malam", DataMatakuliah.basdat, "Online (Discord)", "https://discord.com"),
    KelompokBelajar(5, "Matdis Kamis Sore", DataMatakuliah.matdis, "GKU2 225", null, Status.Berjalan(5)),
    KelompokBelajar(6, "Jarkom Cisco Squad", DataMatakuliah.jarkom, "Lab IoT Labtek 3", null),
    KelompokBelajar(7, "Persiapan UTS PBO", DataMatakuliah.pbo, "Labkom 2 Labtek 1", null, Status.Selesai("Latihan soal UTS selesai")),
    KelompokBelajar(8, "PAM Kelompok Pagi", DataMatakuliah.pam, "Kantin RK", null, Status.Berjalan(1)),
    KelompokBelajar(9, "Alpro Bareng", DataMatakuliah.alpro, "GKU1 106", null),
    KelompokBelajar(10, "Basdat Query Club", DataMatakuliah.basdat, "GK1 208", null, Status.Berjalan(4)),
    KelompokBelajar(11, "Matdis Pemula", DataMatakuliah.matdis, "Online (Google Meet)", null),
    KelompokBelajar(12, "Jarkom Kita Balas di UAS", DataMatakuliah.jarkom, "Ruang TA Labtek 3", null, Status.Selesai("Semua modul sudah dibahas"))
)