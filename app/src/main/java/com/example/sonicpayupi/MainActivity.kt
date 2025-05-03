package com.example.sonicpayupi

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.sonicpayupi.payment.PaymentScreen
import com.example.sonicpayupi.scanner.ScannerScreen
import com.example.sonicpayupi.scribble.ScribblePadScreen
import com.example.sonicpayupi.ui.theme.*
import com.example.sonicpayupi.viewmodel.RegistrationStep
import com.example.sonicpayupi.viewmodel.RegistrationViewModel
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

class MainActivity : FragmentActivity() {

    private lateinit var biometricPrompt: BiometricPrompt
    private lateinit var promptInfo: BiometricPrompt.PromptInfo

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupBiometricAuth()
    }

    private fun setupBiometricAuth() {
        val executor = ContextCompat.getMainExecutor(this)
        biometricPrompt = BiometricPrompt(this, executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    Toast.makeText(applicationContext, "Authentication error: $errString", Toast.LENGTH_SHORT).show()
                    if (errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON ||
                        errorCode == BiometricPrompt.ERROR_USER_CANCELED) {
                        finish()
                    }
                }

                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    showAppContent()
                }

                override fun onAuthenticationFailed() {
                    Toast.makeText(applicationContext, "Authentication failed", Toast.LENGTH_SHORT).show()
                }
            })

        promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Authenticate to SonicPay UPI")
            .setSubtitle("Verification required to access your account")
            .setNegativeButtonText("Cancel")
            .build()

        biometricPrompt.authenticate(promptInfo)
    }

    private fun showAppContent() {
        setContent {
            val viewModel: RegistrationViewModel by viewModels()
            SonicpayupiTheme {
                UPIRegistrationApp(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UPIRegistrationApp(viewModel: RegistrationViewModel) {
    val uiState = viewModel.uiState.collectAsState().value
    val navController = rememberNavController()

    Scaffold { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            NavHost(
                navController = navController,
                startDestination = "registration"
            ) {
                composable("registration") {
                    when (uiState.currentStep) {
                        RegistrationStep.WELCOME -> WelcomeScreen(onGetStarted = { viewModel.nextStep() })
                        RegistrationStep.PHONE -> PhoneScreen(
                            phone = uiState.phone,
                            otp = uiState.otp,
                            otpSent = uiState.otpSent,
                            error = uiState.error,
                            onPhoneChange = { viewModel.updatePhone(it) },
                            onSendOtp = { viewModel.sendOtp() },
                            onOtpChange = { viewModel.updateOtp(it) },
                            onVerifyOtp = { viewModel.verifyOtp() },
                            onResendOtp = { viewModel.resendOtp() }
                        )
                        RegistrationStep.EMAIL -> EmailScreen(
                            email = uiState.email,
                            error = uiState.error,
                            onEmailChange = { viewModel.updateEmail(it) },
                            onContinue = { viewModel.validateAndProceedToPAN() }
                        )
                        RegistrationStep.PAN -> PanScreen(
                            pan = uiState.pan,
                            name = uiState.name,
                            dob = uiState.dob,
                            error = uiState.error,
                            onPanChange = { viewModel.updatePan(it) },
                            onNameChange = { viewModel.updateName(it) },
                            onDobChange = { viewModel.updateDob(it) },
                            onContinue = { viewModel.validateAndProceedToAadhaar() }
                        )
                        RegistrationStep.AADHAAR -> AadhaarScreen(
                            aadhaar = uiState.aadhaar,
                            error = uiState.error,
                            onAadhaarChange = { viewModel.updateAadhaar(it) },
                            onVerify = { viewModel.verifyAadhaar() }
                        )
                        RegistrationStep.BANK -> BankScreen(
                            onBankSelected = { bank -> viewModel.selectBank(bank) }
                        )
                        RegistrationStep.COMPLETE -> CompleteScreen(
                            onGoToDashboard = { viewModel.goToDashboard() }
                        )
                        RegistrationStep.DASHBOARD -> DashboardScreen(
                            name = uiState.name,
                            phone = uiState.phone,
                            navController = navController
                        )
                    }
                }

                composable("scanner") {
                    ScannerScreen(navController = navController)
                }

                composable("scribblePad") {
                    ScribblePadScreen()
                }

                composable(
                    route = "payment?payeeName={payeeName}&payeeAddress={payeeAddress}&upiString={upiString}",
                    arguments = listOf(
                        navArgument("payeeName") {
                            type = NavType.StringType
                            defaultValue = "Unknown"
                        },
                        navArgument("payeeAddress") {
                            type = NavType.StringType
                            defaultValue = ""
                        },
                        navArgument("upiString") {
                            type = NavType.StringType
                            defaultValue = ""
                        }
                    )
                ) { backStackEntry ->
                    val payeeName = URLDecoder.decode(
                        backStackEntry.arguments?.getString("payeeName") ?: "Unknown",
                        StandardCharsets.UTF_8.toString()
                    )
                    val payeeAddress = URLDecoder.decode(
                        backStackEntry.arguments?.getString("payeeAddress") ?: "",
                        StandardCharsets.UTF_8.toString()
                    )
                    val upiString = URLDecoder.decode(
                        backStackEntry.arguments?.getString("upiString") ?: "",
                        StandardCharsets.UTF_8.toString()
                    )

                    PaymentScreen(
                        payeeName = payeeName,
                        payeeAddress = payeeAddress,
                        upiString = upiString,
                        navController = navController
                    )
                }
            }
        }
    }
}

