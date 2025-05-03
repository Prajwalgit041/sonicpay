package com.example.sonicpayupi.model

data class User(
    val phone: String = "",
    val email: String = "",
    val name: String = "",
    val dob: String = "",
    val pan: String = "",
    val aadhaar: String = "",
    val bankName: String = "",
    val upiId: String = ""
)
