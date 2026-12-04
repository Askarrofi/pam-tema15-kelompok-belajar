package com.app.kelompokbelajar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun DaftarScreen(
    bukaDetail: (Int) -> Unit,
    bukaForm: () -> Unit,
    vm: DaftarViewModel = koinViewModel()
) {
    val state by vm.uiState.collectAsState()

    Box(Modifier.fillMaxSize()) {
        LayarDaftar(
            state = state,
            bukaDetail = bukaDetail,
            bukaForm = bukaForm,
            cobaLagi = vm::segarkan
        )
        if (state.memuat && state.kelompok.isEmpty()) {
            CircularProgressIndicator(Modifier.align(Alignment.Center))
        }
    }
}

@Composable
fun LayarDaftar(
    state: DaftarUiState,
    bukaDetail: (Int) -> Unit,
    bukaForm: () -> Unit,
    cobaLagi: () -> Unit
) {
    val terbaru = state.kelompok.sortedByDescending { it.id }
    val jumlahAktif = state.kelompok.count { it.status !is Status.Selesai }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = bukaForm) {
                Icon(Icons.Default.Add, contentDescription = "Tambah kelompok")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            state.pesan?.let { pesan ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF6EDCF))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(pesan, modifier = Modifier.weight(1f))
                    TextButton(onClick = cobaLagi) { Text("Coba lagi") }
                }
            }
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
            if (state.kelompok.isEmpty() && !state.memuat) {
                Text(
                    text = "Belum ada data kelompok tersimpan.",
                    color = Color.Gray,
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                DaftarKelompok(
                    semua = terbaru,
                    onPilih = { kelompok -> bukaDetail(kelompok.id) }
                )
            }
        }
    }
}
