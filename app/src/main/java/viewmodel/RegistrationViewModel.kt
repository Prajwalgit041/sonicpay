package com.example.sonicpayupi.viewmodel

import android.app.Application
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Extension property for DataStore
private val Application.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "sonicpay_user_preferences"
)

enum class RegistrationStep {
    WELCOME, PHONE, EMAIL, PAN, AADHAAR, BANK, COMPLETE, DASHBOARD
}

data class RegistrationUiState(
    val currentStep: RegistrationStep = RegistrationStep.WELCOME,
    val phone: String = "",
    val otp: String = "",
    val otpSent: Boolean = false,
    val email: String = "",
    val pan: String = "",
    val name: String = "",
    val dob: String = "",
    val aadhaar: String = "",
    val selectedBank: String = "",
    val error: String? = null,
    val isRegistered: Boolean = false,
    val isLoading: Boolean = false,
    // For demo purposes only - in a real app you'd communicate with a backend
    val mockOtp: String = ""
)

class RegistrationViewModel(application: Application) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(RegistrationUiState())
    val uiState: StateFlow<RegistrationUiState> = _uiState

    // DataStore keys
    private object PreferencesKeys {
        val IS_REGISTERED = booleanPreferencesKey("is_registered")
        val USER_PHONE = stringPreferencesKey("user_phone")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val USER_PAN = stringPreferencesKey("user_pan")
        val USER_DOB = stringPreferencesKey("user_dob")
        val USER_AADHAAR = stringPreferencesKey("user_aadhaar")
        val SELECTED_BANK = stringPreferencesKey("selected_bank")
    }

    init {
        // Check if user is already registered on app launch
        checkUserRegistration()
    }

    private fun checkUserRegistration() {
        viewModelScope.launch {
            try {
                val preferences = getApplication<Application>().dataStore.data.first()
                val isRegistered = preferences[PreferencesKeys.IS_REGISTERED] ?: false

                if (isRegistered) {
                    // Load all saved user data
                    val phone = preferences[PreferencesKeys.USER_PHONE] ?: ""
                    val name = preferences[PreferencesKeys.USER_NAME] ?: ""
                    val email = preferences[PreferencesKeys.USER_EMAIL] ?: ""
                    val pan = preferences[PreferencesKeys.USER_PAN] ?: ""
                    val dob = preferences[PreferencesKeys.USER_DOB] ?: ""
                    val aadhaar = preferences[PreferencesKeys.USER_AADHAAR] ?: ""
                    val selectedBank = preferences[PreferencesKeys.SELECTED_BANK] ?: ""

                    // Update UI state with saved data and go to dashboard
                    _uiState.update {
                        it.copy(
                            isRegistered = true,
                            phone = phone,
                            name = name,
                            email = email,
                            pan = pan,
                            dob = dob,
                            aadhaar = aadhaar,
                            selectedBank = selectedBank,
                            currentStep = RegistrationStep.DASHBOARD
                        )
                    }
                }
            } catch (e: Exception) {
                // Handle any potential DataStore read errors
                // In this case, we'll just keep the default welcome screen
            }
        }
    }

    // Save user registration data to DataStore
    private suspend fun saveUserSession() {
        getApplication<Application>().dataStore.edit { preferences ->
            preferences[PreferencesKeys.IS_REGISTERED] = true
            preferences[PreferencesKeys.USER_PHONE] = _uiState.value.phone
            preferences[PreferencesKeys.USER_NAME] = _uiState.value.name
            preferences[PreferencesKeys.USER_EMAIL] = _uiState.value.email
            preferences[PreferencesKeys.USER_PAN] = _uiState.value.pan
            preferences[PreferencesKeys.USER_DOB] = _uiState.value.dob
            preferences[PreferencesKeys.USER_AADHAAR] = _uiState.value.aadhaar
            preferences[PreferencesKeys.SELECTED_BANK] = _uiState.value.selectedBank
        }
    }

    // Clears DataStore for logout functionality
    suspend fun clearSession() {
        getApplication<Application>().dataStore.edit { preferences ->
            preferences.clear()
        }
        _uiState.update { RegistrationUiState() }
    }

    // Navigation functions
    fun nextStep() {
        _uiState.update {
            it.copy(
                currentStep = RegistrationStep.values()[
                    (it.currentStep.ordinal + 1).coerceAtMost(RegistrationStep.DASHBOARD.ordinal)
                ],
                error = null
            )
        }
    }

    fun goToPreviousStep() {
        _uiState.update {
            it.copy(
                currentStep = RegistrationStep.values()[
                    (it.currentStep.ordinal - 1).coerceAtLeast(0)
                ],
                error = null
            )
        }
    }

    // Update functions for form fields
    fun updatePhone(phone: String) {
        _uiState.update { it.copy(phone = phone.filter { it.isDigit() }.take(10), error = null) }
    }

    fun updateOtp(otp: String) {
        _uiState.update { it.copy(otp = otp.filter { it.isDigit() }.take(6), error = null) }
    }

    fun updateEmail(email: String) {
        _uiState.update { it.copy(email = email, error = null) }
    }

    fun updatePan(pan: String) {
        _uiState.update { it.copy(pan = pan.uppercase().take(10), error = null) }
    }

    fun updateName(name: String) {
        _uiState.update { it.copy(name = name, error = null) }
    }

    fun updateDob(dob: String) {
        _uiState.update { it.copy(dob = dob, error = null) }
    }

    fun updateAadhaar(aadhaar: String) {
        _uiState.update { it.copy(aadhaar = aadhaar.filter { it.isDigit() }.take(12), error = null) }
    }

    // Mock OTP sending for testing/demo
    fun sendOtp() {
        if (!isValidPhone(_uiState.value.phone)) {
            _uiState.update { it.copy(error = "Please enter a valid 10-digit phone number starting with 6-9") }
            return
        }

        // Show loading state
        _uiState.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            try {
                // Simulate network delay for 1 second
                delay(1000)

                // Generate a mock 6-digit OTP (in a real app, this would come from an API)
                val mockOtp = (100000..999999).random().toString()

                // Update state to indicate OTP was sent successfully
                _uiState.update {
                    it.copy(
                        otpSent = true,
                        isLoading = false,
                        mockOtp = mockOtp,  // Store the mock OTP (in a real app, this would be sent via SMS)
                        error = null
                    )
                }

                // In a real app, this is where you'd make an API call to send the OTP via SMS
                // For demo purposes, we'll log the OTP to console (you would see this in Logcat)
                android.util.Log.d("MockOTP", "Generated OTP: $mockOtp for phone: +91${_uiState.value.phone}")

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Error sending OTP: ${e.localizedMessage ?: "Unknown error"}"
                    )
                }
            }
        }
    }

    fun resendOtp() {
        if (isValidPhone(_uiState.value.phone)) {
            _uiState.update { it.copy(otp = "", error = null) }
            sendOtp() // Reuse the same sendOtp function
        } else {
            _uiState.update { it.copy(error = "Please enter a valid 10-digit phone number starting with 6-9") }
        }
    }

    // Mock OTP verification for testing/demo
    fun verifyOtp() {
        if (_uiState.value.otp.length != 6) {
            _uiState.update { it.copy(error = "OTP should be 6 digits") }
            return
        }

        _uiState.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            // Simulate network delay
            delay(1000)

            // For demo/testing, accept any valid 6-digit OTP
            // In a real app, you would verify against the actual OTP from your backend

            // For demo purposes, we can optionally check against our mock OTP
            // Uncomment this if you want to check the input against the mock OTP
            /*
            if (_uiState.value.otp != _uiState.value.mockOtp) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Invalid OTP. Please try again."
                    )
                }
                return@launch
            }
            */

            // If we reached here, either we're accepting any OTP,
            // or the entered OTP matched our mock OTP
            _uiState.update {
                it.copy(
                    isLoading = false,
                    error = null,
                    currentStep = RegistrationStep.EMAIL
                )
            }
        }
    }

    fun validateAndProceedToPAN() {
        val email = _uiState.value.email
        if (email.isBlank() || !email.contains("@") || !email.contains(".")) {
            _uiState.update { it.copy(error = "Please enter a valid email address") }
        } else {
            _uiState.update { it.copy(error = null, currentStep = RegistrationStep.PAN) }
        }
    }

    fun validateAndProceedToAadhaar() {
        val pan = _uiState.value.pan
        val name = _uiState.value.name
        val dob = _uiState.value.dob
        if (!isValidPAN(pan)) {
            _uiState.update { it.copy(error = "Please enter a valid PAN number (e.g., ABCDE1234F)") }
        } else if (name.isBlank()) {
            _uiState.update { it.copy(error = "Please enter your name") }
        } else if (dob.isBlank()) {
            _uiState.update { it.copy(error = "Please enter your date of birth") }
        } else {
            _uiState.update { it.copy(error = null, currentStep = RegistrationStep.AADHAAR) }
        }
    }

    fun verifyAadhaar() {
        if (!isValidAadhaar(_uiState.value.aadhaar)) {
            _uiState.update { it.copy(error = "Please enter a valid 12-digit Aadhaar number") }
        } else {
            _uiState.update { it.copy(error = null, currentStep = RegistrationStep.BANK) }
        }
    }

    fun selectBank(bank: String) {
        _uiState.update { it.copy(selectedBank = bank, currentStep = RegistrationStep.COMPLETE) }
    }

    // Modified to save user data when going to dashboard
    fun goToDashboard() {
        viewModelScope.launch {
            // Save user session data
            saveUserSession()

            // Update UI state to show dashboard
            _uiState.update { it.copy(
                currentStep = RegistrationStep.DASHBOARD,
                isRegistered = true
            )}
        }
    }

    // Logout functionality
    fun logout() {
        viewModelScope.launch {
            clearSession()
            _uiState.update {
                RegistrationUiState(currentStep = RegistrationStep.WELCOME)
            }
        }
    }

    // Validation helpers
    private fun isValidPhone(phone: String) = Regex("^[6-9]\\d{9}$").matches(phone)
    private fun isValidPAN(pan: String) = Regex("^[A-Z]{5}[0-9]{4}[A-Z]$").matches(pan)
    private fun isValidAadhaar(aadhaar: String) = Regex("^\\d{12}$").matches(aadhaar)
}
