package com.app.kelompokbelajar.platform

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

/**
 * Implementasi Android memakai LocationManager bawaan Android. Tidak perlu
 * layanan Google Play, cukup izin lokasi yang sudah diminta dari UI.
 */
class PenyediaLokasiAndroid(private val context: Context) : PenyediaLokasi {

    override suspend fun sekarang(): Koordinat? {
        if (!punyaIzin()) return null

        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return null
        val provider = pilihProvider(manager) ?: return null

        val terakhir = try {
            manager.getLastKnownLocation(provider)
        } catch (_: SecurityException) {
            null
        }
        if (terakhir != null) return terakhir.keKoordinat()

        return withTimeoutOrNull(8_000) {
            suspendCancellableCoroutine<Koordinat?> { lanjut ->
                val pendengar = object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        manager.removeUpdates(this)
                        if (lanjut.isActive) lanjut.resume(location.keKoordinat())
                    }

                    override fun onProviderEnabled(provider: String) = Unit

                    override fun onProviderDisabled(provider: String) = Unit

                    @Deprecated("Deprecated in API 29")
                    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
                }

                try {
                    manager.requestLocationUpdates(
                        provider,
                        0L,
                        0f,
                        pendengar,
                        Looper.getMainLooper()
                    )
                } catch (_: SecurityException) {
                    lanjut.resume(null)
                }

                lanjut.invokeOnCancellation { manager.removeUpdates(pendengar) }
            }
        }
    }

    private fun punyaIzin(): Boolean =
        punyaIzin(Manifest.permission.ACCESS_FINE_LOCATION) ||
            punyaIzin(Manifest.permission.ACCESS_COARSE_LOCATION)

    private fun punyaIzin(izin: String): Boolean =
        context.checkSelfPermission(izin) == PackageManager.PERMISSION_GRANTED

    private fun pilihProvider(manager: LocationManager): String? {
        val izinPresisi = punyaIzin(Manifest.permission.ACCESS_FINE_LOCATION)
        return when {
            izinPresisi && manager.isProviderEnabled(LocationManager.GPS_PROVIDER) ->
                LocationManager.GPS_PROVIDER
            manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) ->
                LocationManager.NETWORK_PROVIDER
            izinPresisi && manager.isProviderEnabled(LocationManager.PASSIVE_PROVIDER) ->
                LocationManager.PASSIVE_PROVIDER
            else -> null
        }
    }
}

private fun Location.keKoordinat(): Koordinat = Koordinat(latitude, longitude)
