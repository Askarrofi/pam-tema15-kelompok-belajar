package com.app.kelompokbelajar.platform

import androidx.compose.runtime.Composable

@Composable
actual fun rememberMintaIzinLokasi(hasil: (Boolean) -> Unit): () -> Unit = {
    // Implementasi iOS belum mengambil lokasi, jadi tidak ada dialog izin.
    hasil(true)
}
