package com.app.kelompokbelajar.platform

import androidx.compose.runtime.Composable

@Composable
actual fun rememberMintaIzinLokasi(hasil: (Boolean) -> Unit): () -> Unit = {
    // Desktop tidak mengenal izin runtime; lanjut mengambil lokasi.
    hasil(true)
}
