package com.example.sonicpayupi.ui.theme

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.*

@Composable
fun OtpScreen(
    otp: String,
    error: String?,
    onOtpChange: (String) -> Unit,
    onVerifyOtp: () -> Unit,
    onResendOtp: () -> Unit
) {
    val context = LocalContext.current
    val handler = remember { Handler(Looper.getMainLooper()) }

    var currentOtp by remember { mutableStateOf("") }
    var tts: TextToSpeech? by remember { mutableStateOf(null) }
    val speechRecognizer = remember { SpeechRecognizer.createSpeechRecognizer(context) }

    var retryCount by remember { mutableStateOf(0) }
    val maxRetries = 5

    fun startListening() {
        if (retryCount >= maxRetries) return

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
        }
        speechRecognizer.startListening(intent)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            if (granted) {
                tts = TextToSpeech(context) { status ->
                    if (status == TextToSpeech.SUCCESS) {
                        tts?.language = Locale.ENGLISH
                        tts?.speak("Please speak your six digit one time password", TextToSpeech.QUEUE_FLUSH, null, null)
                        handler.postDelayed({ startListening() }, 1200)
                    }
                }
            }
        }
    )

    DisposableEffect(Unit) {
        val listener = object : android.speech.RecognitionListener {
            override fun onResults(results: Bundle?) {
                val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                val digits = spoken?.filter { it.isDigit() } ?: ""

                if (currentOtp.length < 6) {
                    currentOtp += digits
                    currentOtp = currentOtp.take(6)
                    onOtpChange(currentOtp)

                    if (currentOtp.length < 6 && retryCount < maxRetries) {
                        retryCount++
                        handler.postDelayed({ startListening() }, 700)
                    } else if (currentOtp.length == 6) {
                        tts?.speak("OTP received successfully", TextToSpeech.QUEUE_FLUSH, null, null)
                        handler.postDelayed({ onVerifyOtp() }, 1500)
                    }
                }
            }

            override fun onError(error: Int) {
                if (currentOtp.length < 6 && retryCount < maxRetries) {
                    retryCount++
                    handler.postDelayed({ startListening() }, 700)
                }
            }

            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        }

        speechRecognizer.setRecognitionListener(listener)
        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)

        onDispose {
            speechRecognizer.destroy()
            tts?.shutdown()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "OTP Verification",
            fontSize = 20.sp,
            style = MaterialTheme.typography.titleLarge
        )

        Text(
            text = "Enter the 6-digit OTP sent to your phone",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = otp,
            onValueChange = {
                val clean = it.filter { ch -> ch.isDigit() }.take(6)
                currentOtp = clean
                onOtpChange(clean)
            },
            placeholder = { Text("Enter OTP") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth()
        )

        TextButton(
            onClick = onResendOtp,
            contentPadding = PaddingValues(0.dp)
        ) {
            Text(
                text = "Resend OTP",
                color = MaterialTheme.colorScheme.primary,
                fontSize = 14.sp
            )
        }

        if (error != null) {
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp
            )
        }

        Button(
            onClick = onVerifyOtp,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("Verify OTP")
        }
    }
}
