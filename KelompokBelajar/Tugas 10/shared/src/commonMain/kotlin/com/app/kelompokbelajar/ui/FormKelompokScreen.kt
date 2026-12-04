package com.app.kelompokbelajar.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.app.kelompokbelajar.data.DataGedung
import com.app.kelompokbelajar.data.DataMatakuliah
import com.app.kelompokbelajar.platform.TombolBukaPengaturan
import com.app.kelompokbelajar.platform.rememberMintaIzinLokasi
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormKelompokScreen(
    selesai: () -> Unit,
    vm: FormKelompokViewModel = koinViewModel()
) {
    val state by vm.uiState.collectAsState()

    LaunchedEffect(state.terkirim) {
        if (state.terkirim) selesai()
    }

    val mintaIzinLokasi = rememberMintaIzinLokasi { boleh ->
        if (boleh) vm.cariLokasi() else vm.tolakIzinLokasi()
    }

    var expandedMatakuliah by remember { mutableStateOf(false) }
    var expandedGedung by remember { mutableStateOf(false) }
    val gedungTerpilih = state.lokasi.takeIf { it in DataGedung.daftar }.orEmpty()

    Column(
        modifier = Modifier
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Form Kelompok Baru")

        if (state.dariSaranAi) {
            Text(
                text = "Kolom di bawah diisi dari Saran AI. Periksa dan ubah sebelum menyimpan.",
                color = MaterialTheme.colorScheme.primary
            )
        }

        KolomTeks(
            label = "Nama Kelompok",
            value = state.nama,
            onValueChange = vm::ubahNama,
            modifier = Modifier.testTag("kolomNama")
        )
        KolomTeks(
            label = "Lokasi",
            value = state.lokasi,
            onValueChange = vm::ubahLokasi,
            modifier = Modifier.testTag("kolomLokasi")
        )
        KolomTeks(
            label = "Tautan Grup",
            value = state.tautanGrup,
            onValueChange = vm::ubahTautan,
            modifier = Modifier.testTag("kolomTautan")
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = mintaIzinLokasi,
                enabled = !state.mencariLokasi
            ) {
                Text(if (state.mencariLokasi) "Mencari lokasi..." else "Gedung terdekat")
            }
            Text(
                text = "atau pilih dari daftar",
                color = Color.Gray
            )
        }

        ExposedDropdownMenuBox(
            expanded = expandedGedung,
            onExpandedChange = { expandedGedung = it }
        ) {
            OutlinedTextField(
                value = gedungTerpilih,
                onValueChange = {},
                readOnly = true,
                label = { Text("Pilih Gedung") },
                placeholder = { Text("Pilih dari daftar gedung") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedGedung) },
                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                modifier = Modifier
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = expandedGedung,
                onDismissRequest = { expandedGedung = false }
            ) {
                DataGedung.nama.forEach { nama ->
                    DropdownMenuItem(
                        text = { Text(nama) },
                        onClick = {
                            vm.pilihGedung(nama)
                            expandedGedung = false
                        }
                    )
                }
            }
        }

        state.pesanLokasi?.let { pesan ->
            Text(
                text = pesan,
                color = if (state.izinLokasiDitolak) Color(0xFF9A3412) else Color.Gray
            )
        }

        if (state.izinLokasiDitolak) {
            TombolBukaPengaturan()
        }

        ExposedDropdownMenuBox(
            expanded = expandedMatakuliah,
            onExpandedChange = { expandedMatakuliah = it }
        ) {
            OutlinedTextField(
                value = state.matakuliah.nama,
                onValueChange = {},
                readOnly = true,
                label = { Text("Pilih Mata Kuliah") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedMatakuliah) },
                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                modifier = Modifier
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
                    .testTag("pilihMatakuliah")
            )

            ExposedDropdownMenu(
                expanded = expandedMatakuliah,
                onDismissRequest = { expandedMatakuliah = false }
            ) {
                DataMatakuliah.daftar.forEach { mk ->
                    DropdownMenuItem(
                        text = { Text(mk.nama) },
                        onClick = {
                            vm.ubahMatakuliah(mk)
                            expandedMatakuliah = false
                        }
                    )
                }
            }
        }

        Button(
            onClick = vm::kirim,
            enabled = state.bisaSimpan,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("tombolSimpan")
        ) {
            Text(if (state.sedangMengirim) "Menyimpan..." else "Simpan")
        }

        state.pesan?.let { Text(it) }
    }
}
