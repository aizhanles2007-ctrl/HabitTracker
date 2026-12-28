package com.example.habittracker.data.remote

import java.util.concurrent.TimeUnit
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.create
import retrofit2.http.GET

interface ZenQuotesApi {

    @GET("today")
    suspend fun today(): List<QuoteDto>

    @GET("random")
    suspend fun random(): List<QuoteDto>
}

fun createZenQuotesApi(): ZenQuotesApi {
    val client = OkHttpClient.Builder()
        .callTimeout(10, TimeUnit.SECONDS)
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()
    val json = Json { ignoreUnknownKeys = true }

    return Retrofit.Builder()
        .baseUrl("https://zenquotes.io/api/")
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create()
}
