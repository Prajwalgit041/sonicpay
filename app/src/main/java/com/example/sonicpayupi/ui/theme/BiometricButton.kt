package com.example.sonicpayupi.ui.theme

import android.os.CancellationSignal
import android.widget.Toast
import androidx.biometric.BiometricPrompt
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import java.util.concurrent.Executor

@Composable
fun BiometricAuthButton() {
    val context = LocalContext.current
    var showPrompt by remember { mutableStateOf(false) }

    Button(onClick = { showPrompt = true }) {
        Text("Use Biometrics")
    }

    if (showPrompt) {
        LaunchedEffect(Unit) {
            val executor: Executor = ContextCompat.getMainExecutor(context)
            val cancellationSignal = CancellationSignal()

            // Cast to FragmentActivity - this is required for BiometricPrompt
            val fragmentActivity = context as FragmentActivity

            val callback = object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    Toast.makeText(context, "Authentication error: $errString", Toast.LENGTH_SHORT).show()
                }
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    Toast.makeText(context, "Authentication succeeded!", Toast.LENGTH_SHORT).show()
                }
                override fun onAuthenticationFailed() {
                    Toast.makeText(context, "Authentication failed", Toast.LENGTH_SHORT).show()
                }
            }

            val biometricPrompt = BiometricPrompt(fragmentActivity, executor, callback)

            val promptInfo = BiometricPrompt.PromptInfo.Builder()
                .setTitle("Biometric login for SonicPay UPI")
                .setSubtitle("Log in using your biometric credential")
                .setNegativeButtonText("Cancel")
                .build()

            // Use the correct authenticate method with all required parameters
            biometricPrompt.authenticate(promptInfo)
        }
        showPrompt = false
    }
}
