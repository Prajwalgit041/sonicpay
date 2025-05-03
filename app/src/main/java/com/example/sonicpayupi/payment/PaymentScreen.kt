package com.example.sonicpayupi.payment

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.navigation.NavController
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentScreen(
    payeeName: String,
    payeeAddress: String,
    upiString: String,
    navController: NavController
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var amountText by remember { mutableStateOf(extractParameter(upiString, "am=")) }
    var isAmountError by remember { mutableStateOf(false) }
    var isListening by remember { mutableStateOf(false) }

    val speechRecognizer = remember { SpeechRecognizer.createSpeechRecognizer(context) }
    val recognizerIntent = remember {
        Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
        }
    }

    DisposableEffect(Unit) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isListening = true
                speechRecognizer.startListening(recognizerIntent)
            }
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                isListening = false
                speechRecognizer.stopListening()
                speechRecognizer.destroy()
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            speechRecognizer.destroy()
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(Unit) {
        speechRecognizer.setRecognitionListener(object : RecognitionListener {
            override fun onResults(results: Bundle?) {
                val spokenText = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    ?.replace(",", "")
                    ?.filter { it.isDigit() || it == '.' }
                    ?: ""

                if (spokenText.toDoubleOrNull() != null) {
                    amountText = spokenText
                    isAmountError = false
                }

                if (isListening) {
                    speechRecognizer.startListening(recognizerIntent)
                }
            }

            override fun onError(error: Int) {
                if (isListening) {
                    speechRecognizer.startListening(recognizerIntent)
                }
            }

            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("UPI Payment") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Payment Details",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(32.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                Text("Pay to: ", style = MaterialTheme.typography.bodyLarge)
                Text(payeeName, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                Text("UPI ID: ", style = MaterialTheme.typography.bodyMedium)
                Text(payeeAddress, style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(modifier = Modifier.height(40.dp))

            OutlinedTextField(
                value = amountText,
                onValueChange = {
                    amountText = it
                    isAmountError = false
                },
                label = { Text("Amount (₹)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = isAmountError,
                supportingText = {
                    if (isAmountError) {
                        Text("Please enter a valid amount")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(40.dp))

            Button(
                onClick = {
                    if (amountText.isEmpty() || amountText.toDoubleOrNull() == null || amountText.toDouble() <= 0) {
                        isAmountError = true
                    } else {
                        val paymentUri = if (upiString.contains("am=")) {
                            val regex = "am=[^&]*".toRegex()
                            val newUpiString = upiString.replace(regex, "am=$amountText")
                            Uri.parse(newUpiString)
                        } else {
                            val separator = if (upiString.contains("?")) "&" else "?"
                            Uri.parse("$upiString${separator}am=$amountText&cu=INR")
                        }

                        val intent = Intent(Intent.ACTION_VIEW, paymentUri)
                        if (intent.resolveActivity(context.packageManager) != null) {
                            context.startActivity(intent)
                        } else {
                            Toast.makeText(context, "No UPI app found", Toast.LENGTH_SHORT).show()
                        }

                        navController.navigate("scribblePad")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(
                    text = "Pay Now",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

private fun extractParameter(upiString: String, param: String): String {
    return try {
        if (!upiString.contains(param)) return ""
        val startIndex = upiString.indexOf(param) + param.length
        val endIndex = upiString.indexOf("&", startIndex).takeIf { it != -1 } ?: upiString.length
        upiString.substring(startIndex, endIndex)
    } catch (e: Exception) {
        ""
    }
}
