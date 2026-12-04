package com.app.kelompokbelajar.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.kelompokbelajar.ai.SaranLaporan
import com.app.kelompokbelajar.data.DataGedung
import com.app.kelompokbelajar.data.DataMatakuliah
import com.app.kelompokbelajar.data.DrafKelompok
import com.app.kelompokbelajar.data.PenyimpanDraf
import com.app.kelompokbelajar.data.Sumber
import com.app.kelompokbelajar.data.pesanUntuk
import com.app.kelompokbelajar.domain.gedungTerdekat
import com.app.kelompokbelajar.model.KelompokBelajar
import com.app.kelompokbelajar.model.Matakuliah
import com.app.kelompokbelajar.model.Status
import com.app.kelompokbelajar.platform.PenyediaLokasi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
class FormKelompokViewModel(
    private val sumber: Sumber<KelompokBelajar>,
    private val draf: PenyimpanDraf,
    private val penyediaLokasi: PenyediaLokasi
) : ViewModel() {
    private val _uiState = MutableStateFlow(FormKelompokUiState())
    val uiState = _uiState.asStateFlow()

    init {
        draf.ambil()?.let { tersimpan ->
            _uiState.update {
                it.copy(
                    nama = tersimpan.nama,
                    lokasi = tersimpan.lokasi,
                    tautanGrup = tersimpan.tautanGrup,
                    matakuliah = Matakuliah(
                        kode = tersimpan.kodeMatakuliah,
                        nama = tersimpan.namaMatakuliah,
                        sks = tersimpan.sks
                    )
                )
            }
        }

        viewModelScope.launch {
            _uiState.debounce(500).collect { state ->
                if (!state.terkirim) {
                    draf.simpan(
                        DrafKelompok(
                            nama = state.nama,
                            lokasi = state.lokasi,
                            tautanGrup = state.tautanGrup,
                            kodeMatakuliah = state.matakuliah.kode,
                            namaMatakuliah = state.matakuliah.nama,
                            sks = state.matakuliah.sks
                        )
                    )
                }
            }
        }
    }

    fun ubahNama(teks: String) {
        _uiState.update { it.copy(nama = teks.take(40)) }
    }

    fun ubahLokasi(teks: String) {
        _uiState.update {
            it.copy(
                lokasi = teks,
                pesanLokasi = null,
                izinLokasiDitolak = false
            )
        }
    }

    fun ubahTautan(teks: String) {
        _uiState.update { it.copy(tautanGrup = teks) }
    }

    fun ubahMatakuliah(matakuliah: Matakuliah) {
        _uiState.update { it.copy(matakuliah = matakuliah) }
    }

    /**
     * Dipanggil setelah izin lokasi diberikan. Koordinat dipetakan ke gedung
     * terdekat di commonMain, lalu nama gedung mengisi field Lokasi.
     */
    fun cariLokasi() {
        if (_uiState.value.mencariLokasi) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    mencariLokasi = true,
                    pesanLokasi = null,
                    izinLokasiDitolak = false
                )
            }

            val posisi = try {
                penyediaLokasi.sekarang()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                null
            }

            val gedung = posisi?.let { gedungTerdekat(it, DataGedung.daftar) }
            _uiState.update { state ->
                if (gedung != null) {
                    state.copy(
                        lokasi = gedung,
                        mencariLokasi = false,
                        pesanLokasi = "Lokasi diisi otomatis: $gedung"
                    )
                } else {
                    state.copy(
                        mencariLokasi = false,
                        pesanLokasi = "Lokasi tidak tersedia. Pilih gedung dari daftar atau isi manual."
                    )
                }
            }
        }
    }

    /** Dipanggil saat pengguna menolak dialog izin lokasi. */
    fun tolakIzinLokasi() {
        _uiState.update {
            it.copy(
                mencariLokasi = false,
                izinLokasiDitolak = true,
                pesanLokasi = "Izin lokasi ditolak. Pilih gedung dari daftar atau isi lokasi manual."
            )
        }
    }

    /** Jalur cadangan saat lokasi tidak tersedia, misalnya di desktop. */
    fun pilihGedung(nama: String) {
        _uiState.update {
            it.copy(
                lokasi = nama,
                pesanLokasi = null,
                izinLokasiDitolak = false
            )
        }
    }

    /**
     * Menyalin saran AI ke form. Pengguna tetap dapat mengubah setiap kolom;
     * saran tidak disimpan otomatis (Modul 9 Langkah 9).
     */
    fun terapkanSaran(saran: SaranLaporan) {
        _uiState.update { state ->
            val namaMatakuliah = saran.matakuliah.trim()
            val matakuliah = DataMatakuliah.daftar.firstOrNull {
                it.nama.equals(namaMatakuliah, ignoreCase = true)
            } ?: state.matakuliah

            state.copy(
                nama = saran.nama.trim().ifBlank { state.nama }.take(40),
                lokasi = saran.lokasi.trim().ifBlank { state.lokasi },
                matakuliah = matakuliah,
                pesan = null,
                dariSaranAi = true
            )
        }
    }

    fun kirim() {
        val state = _uiState.value
        if (!state.bisaSimpan) return

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMengirim = true, pesan = null) }
            _uiState.value = try {
                sumber.kirim(state.keKelompok())
                draf.hapus()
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
