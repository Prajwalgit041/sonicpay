package com.example.sonicpayupi.network

import android.util.Base64
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object TwilioRetrofitClient {
    private const val BASE_URL = "https://verify.twilio.com/"
    private const val ACCOUNT_SID = "YOUR_TWILIO_ACCOUNT_SID"
    private const val AUTH_TOKEN = "YOUR_TWILIO_AUTH_TOKEN"

    private val credentials = "$ACCOUNT_SID:$AUTH_TOKEN"
    private val authHeader = "Basic " + Base64.encodeToString(credentials.toByteArray(), Base64.NO_WRAP)

    val instance: TwilioApiService by lazy {
        val interceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .addHeader("Authorization", authHeader)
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
            .create(TwilioApiService::class.java)
    }
}
