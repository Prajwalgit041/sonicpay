package com.example.sonicpayupi.utils

object ValidationUtils {
    fun isValidPhone(phone: String) = Regex("^[6-9]\\d{9}$").matches(phone)
    fun isValidPAN(pan: String) = Regex("^[A-Z]{5}[0-9]{4}[A-Z]$").matches(pan)
    fun isValidAadhaar(aadhaar: String) = Regex("^\\d{12}$").matches(aadhaar)
}
