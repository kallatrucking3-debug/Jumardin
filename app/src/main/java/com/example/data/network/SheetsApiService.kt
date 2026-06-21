package com.example.data.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Url
import java.util.concurrent.TimeUnit

data class SparepartPayload(
    val action: String, // "upsert" (insert/update), "delete"
    val code: String,
    val name: String,
    val category: String,
    val stock: Int,
    val minStock: Int,
    val lastUpdated: Long
)

interface SheetsApiService {
    @POST
    suspend fun uploadPartToSheets(
        @Url url: String,
        @Body data: SparepartPayload
    ): Response<Void>
}

object RetrofitClient {
    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val httpClient = OkHttpClient.Builder()
        .addInterceptor(logging)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .followRedirects(true) // Crucial for Google Apps Script 302 redirects!
        .followSslRedirects(true)
        .build()

    val apiService: SheetsApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://script.google.com/") // Base URL is required, but @Url is used dynamically
            .addConverterFactory(MoshiConverterFactory.create())
            .client(httpClient)
            .build()
            .create(SheetsApiService::class.java)
    }
}
