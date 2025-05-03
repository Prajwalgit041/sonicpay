package com.example.sonicpayupi.network

import android.util.Base64
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private const val BASE_URL = "https://otp.dev/api/verify/"
    private const val API_KEY = "sXlmc15JkIfuC24L0Oeb3TzaNg8xnqHQ"
    private const val API_TOKEN = "m5fsu3276wagzd8eot9yj1kp4h0inqvc"

    private val auth = "Basic " + Base64.encodeToString("$API_KEY:$API_TOKEN".toByteArray(), Base64.NO_WRAP)

    val instance: OtpApiService by lazy {
        val interceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .addHeader("Authorization", auth)
                    .build()
                chain.proceed(request)
            }
            .addInterceptor(interceptor)
            .build()

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OtpApiService::class.java)
    }
}
