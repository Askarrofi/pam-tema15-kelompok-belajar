package com.app.kelompokbelajar.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.kelompokbelajar.data.SumberKelompokOffline
import com.app.kelompokbelajar.model.KelompokBelajar
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DaftarViewModel(private val sumber: SumberKelompokOffline) : ViewModel() {
    private val _pesan = MutableStateFlow<String?>(null)
    private val _memuat = MutableStateFlow(true)

    val uiState: StateFlow<DaftarUiState> = combine(
        sumber.pantauSemua(),
        _pesan,
        _memuat
    ) { kelompok: List<KelompokBelajar>, pesan: String?, memuat: Boolean ->
        DaftarUiState(kelompok = kelompok, pesan = pesan, memuat = memuat)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DaftarUiState()
    )

    init {
        segarkan()
    }

    fun segarkan() {
        viewModelScope.launch {
            _memuat.value = true
            _pesan.value = try {
                sumber.segarkan()
                null
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                "Offline. Menampilkan data terakhir."
            } finally {
                _memuat.value = false
            }
        }
    }
}
