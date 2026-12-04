package com.app.kelompokbelajar.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.kelompokbelajar.data.Sumber
import com.app.kelompokbelajar.data.pesanUntuk
import com.app.kelompokbelajar.model.KelompokBelajar
import io.ktor.client.plugins.ClientRequestException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface DetailUiState {
    data object Memuat : DetailUiState
    data class Ada(val kelompok: KelompokBelajar) : DetailUiState
    data object TidakDitemukan : DetailUiState
    data class Gagal(val pesan: String) : DetailUiState
}

class DetailViewModel(
    private val id: Int,
    private val sumber: Sumber<KelompokBelajar>
) : ViewModel() {
    private val _uiState = MutableStateFlow<DetailUiState>(DetailUiState.Memuat)
    val uiState = _uiState.asStateFlow()

    init { muat() }

    fun muat() {
        viewModelScope.launch {
            _uiState.value = DetailUiState.Memuat
            _uiState.value = try {
                DetailUiState.Ada(sumber.ambil(id))
            } catch (e: CancellationException) {
                throw e
            } catch (e: ClientRequestException) {
                if (e.response.status.value == 404) DetailUiState.TidakDitemukan
                else DetailUiState.Gagal(pesanUntuk(e))
            } catch (e: Exception) {
                DetailUiState.Gagal(pesanUntuk(e))
            }
        }
    }
}
