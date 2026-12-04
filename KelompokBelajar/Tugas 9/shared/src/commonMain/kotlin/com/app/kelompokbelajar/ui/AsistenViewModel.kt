package com.app.kelompokbelajar.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.kelompokbelajar.ai.AsistenLaporan
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AsistenViewModel(
    private val asisten: AsistenLaporan
) : ViewModel() {
    private val _ui = MutableStateFlow<AsistenUiState>(AsistenUiState.Kosong)
    val ui = _ui.asStateFlow()

    fun minta(deskripsi: String) {
        if (deskripsi.isBlank() || _ui.value == AsistenUiState.Memuat) return

        viewModelScope.launch {
            _ui.value = AsistenUiState.Memuat
            _ui.value = asisten.sarankan(deskripsi).fold(
                onSuccess = { AsistenUiState.Saran(it) },
                onFailure = { error ->
                    // Jangan cetak pesan mentah: URL Gemini memuat kunci API.
                    println("Saran AI gagal: ${error::class.simpleName}")
                    AsistenUiState.Gagal(
                        "Saran AI belum bisa dibuat. Coba lagi nanti atau isi form secara manual."
                    )
                }
            )
        }
    }

    fun abaikan() {
        _ui.value = AsistenUiState.Kosong
    }
}
