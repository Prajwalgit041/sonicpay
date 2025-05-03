package com.example.sonicpayupi.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.sonicpayupi.payment.PaymentScreen
import com.example.sonicpayupi.scanner.ScannerScreen
import com.example.sonicpayupi.scribble.ScribblePadScreen
import com.example.sonicpayupi.ui.theme.*
import com.example.sonicpayupi.viewmodel.RegistrationViewModel
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

@Composable
fun RegistrationNavGraph(
    navController: NavHostController,
    viewModel: RegistrationViewModel
) {
    val uiState = viewModel.uiState.collectAsState().value

    NavHost(
        navController = navController,
        startDestination = "welcome"
    ) {
        composable("welcome") {
            WelcomeScreen(onGetStarted = { navController.navigate("phone") })
        }

        composable("phone") {
            PhoneScreen(
                phone = uiState.phone,
                otp = uiState.otp,
                otpSent = uiState.otpSent,
                error = uiState.error,
                onPhoneChange = { viewModel.updatePhone(it) },
                onSendOtp = { viewModel.sendOtp() },
                onOtpChange = { viewModel.updateOtp(it) },
                onVerifyOtp = {
                    viewModel.verifyOtp()
                    navController.navigate("email")
                },
                onResendOtp = { viewModel.resendOtp() }
            )
        }

        composable("email") {
            EmailScreen(
                email = uiState.email,
                error = uiState.error,
                onEmailChange = { viewModel.updateEmail(it) },
                onContinue = {
                    viewModel.validateAndProceedToPAN()
                    navController.navigate("pan")
                }
            )
        }

        composable("dashboard") {
            DashboardScreen(
                name = uiState.name,
                phone = uiState.phone,
                navController = navController
            )
        }

        composable("scanner") {
            ScannerScreen(navController = navController)
        }

        // ✅ Add ScribblePadScreen composable route
        composable("scribblePad") {
            ScribblePadScreen()
        }

        // Payment screen with parameters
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
