package com.example.sonicpayupi.network

import retrofit2.Response
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST
import retrofit2.http.Path

data class TwilioSendOtpResponse(
    val sid: String,
    val to: String,
    val status: String
)

data class TwilioVerifyOtpResponse(
    val sid: String,
    val to: String,
    val status: String
)

interface TwilioApiService {
    @FormUrlEncoded
    @POST("v2/Services/{serviceSid}/Verifications")
    suspend fun sendOtp(
        @Path("serviceSid") serviceSid: String,
        @Field("To") to: String,
        @Field("Channel") channel: String = "sms"
    ): Response<TwilioSendOtpResponse>

    @FormUrlEncoded
    @POST("v2/Services/{serviceSid}/VerificationCheck")
    suspend fun verifyOtp(
        @Path("serviceSid") serviceSid: String,
        @Field("To") to: String,
        @Field("Code") code: String
    ): Response<TwilioVerifyOtpResponse>
}
