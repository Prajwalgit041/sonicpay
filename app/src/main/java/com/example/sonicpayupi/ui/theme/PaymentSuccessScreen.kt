package com.example.sonicpayupi.payment

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.sonicpayupi.R
import kotlinx.coroutines.delay

@Composable
fun PaymentSuccessScreen(navController: NavController) {
    // Optional: Auto-navigate after 3 seconds
    LaunchedEffect(Unit) {
        delay(3000)
        navController.navigate("dashboard") {
            popUpTo("paymentSuccess") { inclusive = true } // Clear this from backstack
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(id = R.drawable.ic_tick_circle),
                contentDescription = "Success Tick",
                modifier = Modifier.size(120.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Payment Successful",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2E7D32) // Optional green
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Your payment was completed securely.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
