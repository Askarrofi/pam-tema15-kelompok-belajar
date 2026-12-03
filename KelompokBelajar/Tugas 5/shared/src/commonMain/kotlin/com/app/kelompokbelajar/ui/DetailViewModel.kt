package com.app.kelompokbelajar.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.kelompokbelajar.data.PenyimpananKelompok
import com.app.kelompokbelajar.model.KelompokBelajar
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

sealed class DetailUiState {
    data object Memuat : DetailUiState()
    data class Ada(val kelompok: KelompokBelajar) : DetailUiState()
    data object TidakDitemukan : DetailUiState()
}

class DetailViewModel(id: Int) : ViewModel() {
    val uiState: StateFlow<DetailUiState> = PenyimpananKelompok.daftar
        .map { semua ->
            val kelompok = semua.find { it.id == id }
            if (kelompok == null) DetailUiState.TidakDitemukan
            else DetailUiState.Ada(kelompok)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DetailUiState.Memuat
        )
}
