package com.app.kelompokbelajar.platform

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable

@Composable
actual fun rememberMintaIzinLokasi(hasil: (Boolean) -> Unit): () -> Unit {
    val peminta = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { izin ->
        val boleh = izin[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            izin[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        hasil(boleh)
    }

    return {
        peminta.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }
}
