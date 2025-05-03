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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sonicpayupi.R
import java.util.*

@Composable
fun AadhaarScreen(
    aadhaar: String,
    error: String?,
    onAadhaarChange: (String) -> Unit,
    onVerify: () -> Unit
) {
    val context = LocalContext.current
    val handler = remember { Handler(Looper.getMainLooper()) }

    var currentAadhaar by remember { mutableStateOf("") }
    var tts: TextToSpeech? by remember { mutableStateOf(null) }
    val speechRecognizer = remember { SpeechRecognizer.createSpeechRecognizer(context) }

    fun startListening() {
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
                        tts?.speak("Please speak your twelve digit Aadhaar number slowly", TextToSpeech.QUEUE_FLUSH, null, null)
                        handler.postDelayed({ startListening() }, 1500)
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

                if (currentAadhaar.length < 12) {
                    currentAadhaar += digits
                    currentAadhaar = currentAadhaar.take(12)
                    onAadhaarChange(currentAadhaar)

                    if (currentAadhaar.length < 12) {
                        handler.postDelayed({ startListening() }, 700)
                    }
                }
            }

            override fun onError(error: Int) {
                if (currentAadhaar.length < 12) {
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
            text = "Aadhaar Verification",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        Text(
            text = "Verify your identity with Aadhaar",
            fontSize = 14.sp,
            color = Color.DarkGray
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Aadhaar Number",
                fontSize = 14.sp,
                color = Color.DarkGray
            )

            OutlinedTextField(
                value = aadhaar,
                onValueChange = {
                    val cleaned = it.filter { c -> c.isDigit() }.take(12)
                    currentAadhaar = cleaned
                    onAadhaarChange(cleaned)
                },
                placeholder = { Text("Enter your 12-digit Aadhaar") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(color = Color(0xFFFFFDE7), shape = RoundedCornerShape(8.dp))
                .border(width = 1.dp, color = Color(0xFFFFF59D), shape = RoundedCornerShape(8.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_shield),
                contentDescription = "Security",
                tint = Color(0xFFFFEB3B),
                modifier = Modifier
                    .size(20.dp)
                    .padding(end = 12.dp)
            )

            Text(
                text = "Your Aadhaar data is encrypted and secured as per UIDAI guidelines.",
                fontSize = 12.sp,
                color = Color.DarkGray
            )
        }

        if (error != null) {
            Text(
                text = error,
                color = Color.Red,
                fontSize = 12.sp
            )
        }

        Button(
            onClick = onVerify,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6))
        ) {
            Text("Verify Aadhaar", color = Color.White)
        }
    }
}
