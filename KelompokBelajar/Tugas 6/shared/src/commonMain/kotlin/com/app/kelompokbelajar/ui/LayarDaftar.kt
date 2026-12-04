package com.app.kelompokbelajar.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.kelompokbelajar.model.KelompokBelajar
import com.app.kelompokbelajar.model.Status

@Composable
fun DaftarScreen(
    vm: DaftarViewModel,
    bukaDetail: (Int) -> Unit,
    bukaForm: () -> Unit
) {
    val state by vm.uiState.collectAsState()

    // Dipanggil lagi saat layar ini kembali tampil, misalnya sesudah POST form.
    LaunchedEffect(Unit) { vm.muat() }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when (val s = state) {
            DaftarUiState.Memuat -> CircularProgressIndicator()
            is DaftarUiState.Berhasil -> LayarDaftar(
                semua = s.kelompok,
                bukaDetail = bukaDetail,
                bukaForm = bukaForm
            )
            is DaftarUiState.Gagal -> PesanGagal(s.pesan, vm::muat)
        }
    }
}

@Composable
fun LayarDaftar(
    semua: List<KelompokBelajar>,
    bukaDetail: (Int) -> Unit,
    bukaForm: () -> Unit
) {
    val terbaru = semua.sortedByDescending { it.id }
    val jumlahAktif = semua.count { it.status !is Status.Selesai }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = bukaForm) {
                Icon(Icons.Default.Add, contentDescription = "Tambah kelompok")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            Text(
                text = "Kelompok Belajar",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp)
            )
            Text(
                text = "$jumlahAktif kelompok aktif",
                color = Color.Gray,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            DaftarKelompok(
                semua = terbaru,
                onPilih = { kelompok -> bukaDetail(kelompok.id) }
            )
        }
    }
}
