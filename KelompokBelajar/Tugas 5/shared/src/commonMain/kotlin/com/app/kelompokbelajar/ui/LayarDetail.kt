package com.app.kelompokbelajar.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.kelompokbelajar.model.label

@Composable
fun LayarDetail(
    state: DetailUiState,
    kembali: () -> Unit
) {
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TextButton(onClick = kembali) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
            Text("Kembali")
        }

        when (state) {
            DetailUiState.Memuat -> CircularProgressIndicator()
            DetailUiState.TidakDitemukan -> Text("Kelompok tidak ditemukan")
            is DetailUiState.Ada -> {
                val kelompok = state.kelompok
                Text(
                    text = kelompok.nama,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${kelompok.matakuliah.kode} - ${kelompok.matakuliah.nama}",
                    color = Color.Gray
                )
                Text(text = "Lokasi: ${kelompok.lokasi}", color = Color.Gray)
                LabelStatus(kelompok.status)
                Text(text = kelompok.status.label())
                Text(
                    text = kelompok.tautanGrup?.let { "Tautan grup: $it" }
                        ?: "Tautan grup: Tidak tersedia",
                    color = Color.Gray
                )
                Text(text = "ID kelompok #${kelompok.id}", color = Color.Gray, fontSize = 12.sp)
            }
        }
    }
}
