package com.app.kelompokbelajar.platform

import androidx.compose.runtime.Composable

/**
 * Meminta izin lokasi tepat saat tombol Gedung terdekat ditekan, bukan saat
 * aplikasi pertama kali dibuka.
 *
 * Di Android, izin ACCESS_FINE_LOCATION dan ACCESS_COARSE_LOCATION diminta
 * sekaligus. Di desktop dan iOS, fungsi ini langsung mengembalikan true karena
 * tidak ada dialog izin yang perlu ditampilkan.
 */
@Composable
expect fun rememberMintaIzinLokasi(hasil: (Boolean) -> Unit): () -> Unit
