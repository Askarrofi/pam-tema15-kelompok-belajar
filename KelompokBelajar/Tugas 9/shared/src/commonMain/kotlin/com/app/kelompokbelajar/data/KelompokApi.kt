package com.app.kelompokbelajar.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class KelompokApi(private val client: HttpClient) {
    suspend fun semua(): List<KelompokDto> =
        client.get("$BASE_URL/kelompok").body()

    suspend fun ambil(id: Int): KelompokDto =
        client.get("$BASE_URL/kelompok/$id").body()

    suspend fun kirim(baru: KelompokBaruDto): KelompokDto =
        client.post("$BASE_URL/kelompok") {
            contentType(ContentType.Application.Json)
            setBody(baru)
        }.body()
}
