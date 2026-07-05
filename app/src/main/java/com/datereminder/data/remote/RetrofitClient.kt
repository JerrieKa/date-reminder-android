package com.datereminder.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private var baseUrl = "http://127.0.0.1:3000/"
    private var currentToken: String? = null
    private var retrofit: Retrofit? = null

    fun setBaseUrl(url: String) {
        val clean = url.trimEnd('/')
        baseUrl = if (clean.isBlank()) "http://127.0.0.1:3000/" else "$clean/"
        retrofit = null
    }

    fun setToken(t: String?) {
        if (currentToken != t) {
            currentToken = t
            retrofit = null
        }
    }

    fun getApi(): ApiService {
        if (retrofit == null) {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
            val client = OkHttpClient.Builder()
                .addInterceptor { chain ->
                    val request = chain.request().newBuilder()
                    currentToken?.let { request.addHeader("Authorization", "Bearer $it") }
                    chain.proceed(request.build())
                }
                .addInterceptor(logging)
                .connectTimeout(5, TimeUnit.SECONDS)
                .readTimeout(5, TimeUnit.SECONDS)
                .build()

            retrofit = Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
        }
        return retrofit!!.create(ApiService::class.java)
    }
}
