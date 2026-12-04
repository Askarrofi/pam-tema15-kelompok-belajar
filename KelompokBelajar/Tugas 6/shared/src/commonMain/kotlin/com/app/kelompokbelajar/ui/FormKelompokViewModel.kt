package com.app.kelompokbelajar.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.kelompokbelajar.data.Sumber
import com.app.kelompokbelajar.data.pesanUntuk
import com.app.kelompokbelajar.model.KelompokBelajar
import com.app.kelompokbelajar.model.Matakuliah
import com.app.kelompokbelajar.model.Status
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FormKelompokViewModel(
    private val sumber: Sumber<KelompokBelajar>
) : ViewModel() {
    private val _uiState = MutableStateFlow(FormKelompokUiState())
    val uiState = _uiState.asStateFlow()

    fun ubahNama(teks: String) {
        _uiState.update { it.copy(nama = teks.take(40)) }
    }

    fun ubahLokasi(teks: String) {
        _uiState.update { it.copy(lokasi = teks) }
    }

    fun ubahTautan(teks: String) {
        _uiState.update { it.copy(tautanGrup = teks) }
    }

    fun ubahMatakuliah(matakuliah: Matakuliah) {
        _uiState.update { it.copy(matakuliah = matakuliah) }
    }

    fun kirim() {
        val state = _uiState.value
        if (!state.bisaSimpan) return

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMengirim = true, pesan = null) }
            _uiState.value = try {
                sumber.kirim(state.keKelompok())
                FormKelompokUiState(
                    pesan = "Kelompok berhasil ditambahkan",
                    terkirim = true
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                state.copy(
                    sedangMengirim = false,
                    pesan = pesanUntuk(e)
                )
            }
        }
    }
}

private fun FormKelompokUiState.keKelompok() = KelompokBelajar(
    id = 0,
    nama = nama,
    matakuliah = matakuliah,
    lokasi = lokasi,
    tautanGrup = tautanGrup.takeIf { it.isNotBlank() },
    status = Status.Dibuka
)
