package com.app.kelompokbelajar.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.kelompokbelajar.ai.SaranLaporan

@Composable
fun KartuSaran(
    saran: SaranLaporan,
    onPakai: () -> Unit,
    onAbaikan: () -> Unit
) {
    Card(elevation = CardDefaults.cardElevation(2.dp)) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text("Saran AI", fontWeight = FontWeight.Bold)
            Text("Nama: ${saran.nama}")
            Text("Mata kuliah: ${saran.matakuliah}")
            Text("Lokasi: ${saran.lokasi}")
            if (saran.alasan.isNotBlank()) {
                Text(saran.alasan, fontSize = 12.sp, color = Color.Gray)
            }
            Text(
                text = "Saran bisa salah. Periksa dan ubah sebelum menyimpan.",
                fontSize = 12.sp,
                color = Color.Gray
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onAbaikan) { Text("Abaikan") }
                Button(onClick = onPakai) { Text("Pakai") }
            }
        }
    }
}
