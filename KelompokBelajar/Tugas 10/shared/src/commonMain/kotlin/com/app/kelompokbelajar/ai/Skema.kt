package com.app.kelompokbelajar.ai

import kotlinx.serialization.Serializable

@Serializable
data class Skema(
    val type: String,
    val properties: Map<String, Skema>? = null,
    val enum: List<String>? = null,
    val required: List<String>? = null
)

val SKEMA_SARAN = Skema(
    "OBJECT",
    properties = mapOf(
        "nama" to Skema("STRING"),
        "matakuliah" to Skema("STRING", enum = MATAKULIAH),
        "lokasi" to Skema("STRING", enum = LOKASI),
        "alasan" to Skema("STRING")
    ),
    required = listOf("nama", "matakuliah", "lokasi")
)
