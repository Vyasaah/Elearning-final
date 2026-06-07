package com.example.elearning.api

import android.content.Context
import com.example.elearning.data.SessionManager
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Menambahkan header Authorization: <token_type> <JWT> ke semua request API.
 * Endpoint login/register otomatis dilewati supaya tidak mengirim token lama.
 */
class AuthInterceptor(
    private val context: Context
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val path = originalRequest.url.encodedPath

        val isAuthEndpoint = path.endsWith("/login") || path.endsWith("/register")
        val token = SessionManager.getToken(context)
        val tokenType = SessionManager.getTokenType(context)
            .ifBlank { "bearer" }
            .replaceFirstChar { char ->
                if (char.isLowerCase()) char.titlecase() else char.toString()
            }

        val request = if (!isAuthEndpoint && token.isNotBlank()) {
            originalRequest.newBuilder()
                .addHeader("Authorization", "$tokenType $token")
                .build()
        } else {
            originalRequest
        }

        return chain.proceed(request)
    }
}
