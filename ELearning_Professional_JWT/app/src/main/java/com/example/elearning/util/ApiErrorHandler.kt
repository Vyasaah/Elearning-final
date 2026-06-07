package com.example.elearning.util

import org.json.JSONArray
import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException

object ApiErrorHandler {

    fun readableMessage(error: Throwable): String {
        return when (error) {
            is HttpException -> {
                val bodyMessage = extractMessage(error)
                when (error.code()) {
                    400 -> bodyMessage.ifBlank { "Request tidak valid. Periksa kembali data yang diisi." }
                    401 -> bodyMessage.ifBlank { "Email atau password salah." }
                    403 -> bodyMessage.ifBlank { "Akses ditolak. Silakan login ulang." }
                    404 -> bodyMessage.ifBlank { "Data tidak ditemukan." }
                    409 -> bodyMessage.ifBlank { "Data sudah terdaftar atau terjadi konflik data." }
                    422 -> bodyMessage.ifBlank { "Format data tidak valid. Pastikan email berbentuk nama@email.com dan semua field sesuai." }
                    500 -> bodyMessage.ifBlank { "Server sedang bermasalah. Coba lagi nanti." }
                    else -> bodyMessage.ifBlank { "Terjadi kesalahan server (${error.code()})." }
                }
            }
            is IOException -> "Tidak bisa terhubung ke server. Cek koneksi internet atau BASE_URL backend."
            else -> error.message ?: "Terjadi kesalahan tidak diketahui."
        }
    }

    private fun extractMessage(error: HttpException): String {
        val raw = try {
            error.response()?.errorBody()?.string().orEmpty()
        } catch (_: Exception) {
            ""
        }

        if (raw.isBlank()) return ""

        return try {
            val json = JSONObject(raw)
            when {
                json.has("message") -> json.optString("message")
                json.has("error") -> json.optString("error")
                json.has("detail") -> parseDetail(json.get("detail"))
                else -> ""
            }
        } catch (_: Exception) {
            ""
        }
    }

    private fun parseDetail(detail: Any): String {
        return when (detail) {
            is String -> detail
            is JSONArray -> {
                if (detail.length() == 0) return ""
                val first = detail.optJSONObject(0)
                first?.optString("msg")?.takeIf { it.isNotBlank() }
                    ?: "Format data tidak valid."
            }
            is JSONObject -> detail.optString("msg").ifBlank { detail.optString("message") }
            else -> ""
        }
    }
}
