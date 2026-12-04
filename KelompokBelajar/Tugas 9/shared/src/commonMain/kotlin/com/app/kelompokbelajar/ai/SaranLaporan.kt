package com.app.kelompokbelajar.ai

import kotlinx.serialization.Serializable

@Serializable
data class SaranLaporan(
    val nama: String,
    val matakuliah: String,
    val lokasi: String,
    val alasan: String = ""
)
