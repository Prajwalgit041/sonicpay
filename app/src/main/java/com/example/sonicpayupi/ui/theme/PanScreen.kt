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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.*

@Composable
fun PanScreen(
    pan: String,
    name: String,
    dob: String,
    error: String?,
    onPanChange: (String) -> Unit,
    onNameChange: (String) -> Unit,
    onDobChange: (String) -> Unit,
    onContinue: () -> Unit
) {
    val context = LocalContext.current
    val handler = remember { Handler(Looper.getMainLooper()) }

    val speechRecognizer = remember { SpeechRecognizer.createSpeechRecognizer(context) }
    var tts: TextToSpeech? by remember { mutableStateOf(null) }

    var currentStep by remember { mutableStateOf("PAN") }

    // 🔊 Define first so it can be used in the next function
    fun startListening() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
        }
        speechRecognizer.startListening(intent)
    }

    fun promptAndListen(prompt: String) {
        tts?.speak(prompt, TextToSpeech.QUEUE_FLUSH, null, null)
        handler.postDelayed({ startListening() }, 1500)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            if (granted) {
                tts = TextToSpeech(context) { status ->
                    if (status == TextToSpeech.SUCCESS) {
                        tts?.language = Locale.ENGLISH
                        promptAndListen("Please speak your PAN number")
                    }
                }
            }
        }
    )

    DisposableEffect(Unit) {
        val listener = object : android.speech.RecognitionListener {
            override fun onResults(results: Bundle?) {
                val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()

                when (currentStep) {
                    "PAN" -> {
                        val cleaned = spoken.uppercase(Locale.ENGLISH).replace(" ", "")
                        onPanChange(cleaned)
                        currentStep = "NAME"
                        promptAndListen("Now, please say your full name as per PAN")
                    }

                    "NAME" -> {
                        onNameChange(spoken)
                        currentStep = "DOB"
                        promptAndListen("Please speak your date of birth in day month year format. For example, twenty five December two thousand one.")
                    }

                    "DOB" -> {
                        onDobChange(spoken)
                        currentStep = "DONE"
                        tts?.speak("Thank you. Verifying your details now.", TextToSpeech.QUEUE_FLUSH, null, null)
                        handler.postDelayed(onContinue, 2000)
                    }
                }
            }

            override fun onError(error: Int) {
                handler.postDelayed({ startListening() }, 800)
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
        Text("PAN Verification", fontSize = 20.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
        Text("Your PAN will be used to verify your identity", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

        OutlinedTextField(
            value = pan,
            onValueChange = onPanChange,
            placeholder = { Text("Enter your PAN (e.g., ABCDE1234F)") },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
            singleLine = true,
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            placeholder = { Text("Enter your full name") },
            singleLine = true,
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = dob,
            onValueChange = onDobChange,
            placeholder = { Text("DD/MM/YYYY") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth()
        )

        if (error != null) {
            Text(text = error, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
        }

        Button(
            onClick = onContinue,
            enabled = pan.isNotBlank() && name.isNotBlank() && dob.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("Continue")
        }
    }
}
