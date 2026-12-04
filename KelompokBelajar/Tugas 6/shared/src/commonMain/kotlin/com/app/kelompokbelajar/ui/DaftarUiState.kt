package com.app.kelompokbelajar.ui

import com.app.kelompokbelajar.model.KelompokBelajar

sealed interface DaftarUiState {
    data object Memuat : DaftarUiState
    data class Berhasil(val kelompok: List<KelompokBelajar>) : DaftarUiState
    data class Gagal(val pesan: String) : DaftarUiState
}
