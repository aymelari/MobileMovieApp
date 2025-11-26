package com.example.movieapp

import android.util.Log
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {

    private const val BASE_URL = "https://api.themoviedb.org/3/"

    private const val V4_TOKEN = "eyJhbGciOiJIUzI1NiJ9.eyJhdWQiOiJkODQ4ZjIwMTE3ZDBhMjRiZTc5NzBmM2UzYzI1YzNmZiIsIm5iZiI6MTc2MjI1NTU1MS4yNzUsInN1YiI6IjY5MDllMmJmMGVkY2IzYzZiMDQxMzg5NCIsInNjb3BlcyI6WyJhcGlfcmVhZCJdLCJ2ZXJzaW9uIjoxfQ.GA4PV27OtiT_CsO1iw3fhahM7O9tE3XrEMvMMjNKBjw"

    private val logging = HttpLoggingInterceptor { message ->
        Log.d("HTTP", message)
    }.apply { level = HttpLoggingInterceptor.Level.BODY }

    private val client = OkHttpClient.Builder()
        .addInterceptor { chain ->
            Log.d("API", "→ Adding authorization header")
            val request = chain.request().newBuilder()
                .addHeader("Authorization", "Bearer $V4_TOKEN")
                .addHeader("Accept", "application/json")
                .build()
            Log.d("API", "→ Sending request to ${request.url}")
            chain.proceed(request)
        }
        .addInterceptor(logging)
        .build()

    val api: TmdbApi by lazy {
        Log.d("API", "Retrofit initialized")
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TmdbApi::class.java)
    }
}
