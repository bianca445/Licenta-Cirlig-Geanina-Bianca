package com.gymapp.mobile.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gymapp.mobile.ui.components.BlueprintTitle
import com.gymapp.mobile.ui.viewmodel.SubscriptionUiEvent
import com.gymapp.mobile.ui.viewmodel.SubscriptionViewModel
import com.stripe.android.paymentsheet.PaymentSheet
import com.stripe.android.paymentsheet.PaymentSheetResult
import com.stripe.android.paymentsheet.rememberPaymentSheet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionScreen(
    viewModel: SubscriptionViewModel,
    onNavigateBack: () -> Unit,
    onPaymentSuccess: () -> Unit,
    onLogout: () -> Unit
) {
    val isLoading by viewModel.isLoading.collectAsState()
    val uiEvent by viewModel.uiEvent.collectAsState()
    val canPurchase by viewModel.canPurchase.collectAsState()
    val error by viewModel.error.collectAsState()
    val status by viewModel.status.collectAsState()

    var selectedPlan by remember { mutableStateOf<Pair<String, String>?>(null) }

    val paymentSheet = rememberPaymentSheet(
        paymentResultCallback = { result ->
            when (result) {
                is PaymentSheetResult.Completed -> {
                    onPaymentSuccess()
                    viewModel.resetEvent()
                }

                is PaymentSheetResult.Canceled -> viewModel.resetEvent()
                is PaymentSheetResult.Failed -> {
                    viewModel.resetEvent()
                }
            }
        }
    )

    LaunchedEffect(Unit) {
        viewModel.checkSubscriptionStatus()
    }

    LaunchedEffect(uiEvent) {
        if (uiEvent is SubscriptionUiEvent.SuccessStripe) {
            val secret = (uiEvent as SubscriptionUiEvent.SuccessStripe).clientSecret
            val configuration = PaymentSheet.Configuration(
                merchantDisplayName = "GymApp"
            )

            paymentSheet.presentWithPaymentIntent(secret, configuration)
        }
    }

    if (selectedPlan != null) {
        AlertDialog(
            onDismissRequest = { selectedPlan = null },
            title = { Text("Select Payment Method") },
            text = { Text("How would you like to pay for your ${selectedPlan?.first} plan?") },
            confirmButton = {
                Column {
                    Button(onClick = {
                        viewModel.purchase(selectedPlan!!.second, "STRIPE")
                        selectedPlan = null
                    }) { Text("Pay with Card") }

                    Spacer(modifier = Modifier.height(8.dp))

                    TextButton(onClick = {
                        viewModel.purchase(selectedPlan!!.second, "CASH")
                        selectedPlan = null
                    }) { Text("Pay at Reception (Cash)") }
                }
            }
        )
    }

    if (uiEvent is SubscriptionUiEvent.SuccessCash) {
        AlertDialog(
            onDismissRequest = { viewModel.resetEvent() },
            title = { Text("Payment Required") },
            text = { Text("Your request has been sent. Please proceed to the reception to finalize your payment.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.resetEvent()
                        onLogout()
                    }
                ) { Text("OK") }
            }
        )
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFC4E5F5)
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                    title = {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(end = 48.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            BlueprintTitle()

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "Choose your plan",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFF040F4A)
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color(0xFF040F4A)
                            )
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(32.dp))

                error?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                val currentStatus = status.uppercase()
                if (isLoading) {
                    Text("Loading your subscription status...", color = Color(0xFF040F4A))
                } else if (currentStatus == "PENDING") {
                    Text(
                        text = "Your request has been sent. Please proceed to the reception to finalize your payment.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFF040F4A),
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                } else if (currentStatus == "ACTIVE") {
                    Text(
                        "You have an active subscription.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFF040F4A)
                    )
                } else {
                    SubscriptionPlanCard("Day Pass", "20.0 RON", "Access for 24h", isLoading) {
                        selectedPlan = "Day Pass" to "DAY_PASS"
                    }
                    SubscriptionPlanCard("Monthly", "150.0 RON", "Best for starters", isLoading) {
                        selectedPlan = "Monthly" to "MONTHLY"
                    }
                    SubscriptionPlanCard("Yearly", "1500.0 RON", "Best value", isLoading) {
                        selectedPlan = "Yearly" to "YEARLY"
                    }
                }
            }
        }
    }
}

@Composable
fun SubscriptionPlanCard(
    title: String,
    price: String,
    desc: String,
    isLoading: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    color = Color(0xFF040F4A)
                )
                Text(desc, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF0D1B2A))
                Text(
                    price,
                    color = Color(0xFF040F4A),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }

            Button(
                onClick = onClick,
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF89CFF0)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Select", color = Color(0xFF040F4A), fontWeight = FontWeight.Bold)
            }
        }
    }
}