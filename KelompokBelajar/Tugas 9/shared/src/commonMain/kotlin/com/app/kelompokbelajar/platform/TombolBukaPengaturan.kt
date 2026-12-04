package com.app.kelompokbelajar.platform

import androidx.compose.runtime.Composable

/**
 * Tombol menuju halaman Pengaturan aplikasi. Dipakai setelah izin lokasi
 * ditolak permanen, supaya pengguna tetap punya jalan untuk mengaktifkannya
 * tanpa dipaksa.
 *
 * Di desktop tidak ada halaman pengaturan izin, jadi tombolnya tidak
 * ditampilkan.
 */
@Composable
expect fun TombolBukaPengaturan()
