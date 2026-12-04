package com.app.kelompokbelajar.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.kelompokbelajar.ai.SaranLaporan
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LayarAsisten(
    memakaiPalsu: Boolean,
    onPakaiSaran: (SaranLaporan) -> Unit,
    onIsiManual: () -> Unit,
    vm: AsistenViewModel = koinViewModel()
) {
    val state by vm.ui.collectAsState()
    var deskripsi by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Asisten AI",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Ceritakan kebutuhan belajarmu. AI akan menyarankan nama kelompok, " +
                "mata kuliah, dan lokasi. Kamu tetap yang memutuskan.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "Teks ini diproses layanan Gemini. Jangan tulis NIM, nomor HP, " +
                "nama orang, atau data pribadi lain.",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (memakaiPalsu) {
            Text(
                text = "Mode demo: kunci API belum diisi, jadi saran memakai data tiruan.",
                fontSize = 12.sp,
                color = Color(0xFF9A3412)
            )
        }

        OutlinedTextField(
            value = deskripsi,
            onValueChange = { deskripsi = it },
            label = { Text("Deskripsi kebutuhan belajar") },
            placeholder = {
                Text("Contoh: butuh teman belajar ASD untuk UTS minggu depan di perpustakaan")
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("deskripsiAsisten")
        )

        Button(
            onClick = { vm.minta(deskripsi) },
            enabled = deskripsi.isNotBlank() && state != AsistenUiState.Memuat,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("tombolMintaSaran")
        ) {
            Text(if (state == AsistenUiState.Memuat) "Menyusun saran..." else "Minta saran")
        }

        when (val s = state) {
            AsistenUiState.Kosong -> Text(
                text = "Hasil saran akan tampil di sini dan bisa kamu ubah sebelum disimpan.",
                fontSize = 12.sp,
                color = Color.Gray
            )

            AsistenUiState.Memuat -> CircularProgressIndicator()

            is AsistenUiState.Saran -> KartuSaran(
                saran = s.isi,
                onPakai = {
                    vm.abaikan()
                    onPakaiSaran(s.isi)
                },
                onAbaikan = vm::abaikan
            )

            is AsistenUiState.Gagal -> {
                Text(s.pesan, color = Color(0xFFB91C1C))
                TextButton(
                    onClick = { vm.minta(deskripsi) },
                    enabled = deskripsi.isNotBlank()
                ) {
                    Text("Coba lagi")
                }
                TextButton(onClick = onIsiManual) {
                    Text("Isi form manual")
                }
            }
        }
    }
}
