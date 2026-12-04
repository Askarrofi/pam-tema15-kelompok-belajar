package com.app.kelompokbelajar.ui

import com.app.kelompokbelajar.model.KelompokBelajar

data class DaftarUiState(
    val kelompok: List<KelompokBelajar> = emptyList(),
    val pesan: String? = null,
    val memuat: Boolean = true
)
