package com.example.sonicpayupi.network

import retrofit2.Response
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST

interface OtpApiService {
    @FormUrlEncoded
    @POST("verify/")
    suspend fun sendOtp(
        @Field("channel") channel: String,
        @Field("phone_sms") phone: String,
        @Field("success_redirect_url") successUrl: String,
        @Field("fail_redirect_url") failUrl: String,
        @Field("callback_url") callbackUrl: String? = null,
        @Field("metadata") metadata: String? = null,
        @Field("captcha") captcha: Boolean? = false,
        @Field("hide") hide: Boolean? = true,
        @Field("lang") lang: String? = "en"
    ): Response<OtpResponse>
}

data class OtpResponse(
    val otp_id: String,
    val link: String,
    val otp_secret: String
)
