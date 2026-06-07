package com.example.elearning.api

import android.content.Context
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    // Ganti IP ini sesuai IP backend FastAPI kamu.
    // Dibuat public agar adapter file/modul/submission memakai base URL yang sama.
    const val BASE_URL = "http://192.168.1.24:8000/"

    fun buildFileUrl(rawFileUrl: String): String {
        return if (rawFileUrl.startsWith("http")) {
            rawFileUrl
        } else {
            BASE_URL.trimEnd('/') + "/" + rawFileUrl.trimStart('/')
        }
    }

    @Volatile
    private var retrofit: Retrofit? = null

    fun init(context: Context) {
        if (retrofit != null) return

        synchronized(this) {
            if (retrofit == null) {
                val client = OkHttpClient.Builder()
                    .addInterceptor(AuthInterceptor(context.applicationContext))
                    .build()

                retrofit = Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
            }
        }
    }

    val api: ApiService
        get() = retrofit
            ?.create(ApiService::class.java)
            ?: throw IllegalStateException(
                "RetrofitClient belum di-init. Panggil RetrofitClient.init(context) di MyApplication."
            )
}
