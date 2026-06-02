package com.example.api

import com.example.util.SettingsManager
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {
    private const val HEADER_APP_KEY = "X-Mobile-App-Key"

    private var workshopApiService: WorkshopApiService? = null
    private var currentBaseUrl: String? = null
    private var currentApiKey: String? = null

    val service: WorkshopApiService
        get() {
            val url = SettingsManager.baseUrl
            val apiKey = SettingsManager.apiKey
            
            if (workshopApiService == null || currentBaseUrl != url || currentApiKey != apiKey) {
                val authInterceptor = Interceptor { chain ->
                    val originalRequest = chain.request()
                    val requestBuilder = originalRequest.newBuilder()
                        .header(HEADER_APP_KEY, SettingsManager.apiKey)
                        .header("Accept", "application/json")
                    chain.proceed(requestBuilder.build())
                }

                val loggingInterceptor = HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BODY
                }

                val okHttpClient = OkHttpClient.Builder()
                    .addInterceptor(authInterceptor)
                    .addInterceptor(loggingInterceptor)
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .build()

                val moshi = Moshi.Builder()
                    .addLast(KotlinJsonAdapterFactory())
                    .build()

                try {
                    val retrofit = Retrofit.Builder()
                        .baseUrl(url)
                        .client(okHttpClient)
                        .addConverterFactory(MoshiConverterFactory.create(moshi))
                        .build()

                    workshopApiService = retrofit.create(WorkshopApiService::class.java)
                    currentBaseUrl = url
                    currentApiKey = apiKey
                } catch (e: Exception) {
                    val defaultUrl = "https://rignrepair.com.au/api/mobile/"
                    val retrofit = Retrofit.Builder()
                        .baseUrl(defaultUrl)
                        .client(okHttpClient)
                        .addConverterFactory(MoshiConverterFactory.create(moshi))
                        .build()
                    workshopApiService = retrofit.create(WorkshopApiService::class.java)
                    currentBaseUrl = defaultUrl
                    currentApiKey = apiKey
                }
            }

            return workshopApiService!!
        }
}
