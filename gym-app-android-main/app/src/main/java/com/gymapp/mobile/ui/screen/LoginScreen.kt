package com.gymapp.mobile.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gymapp.mobile.ui.isValidEmail
import com.gymapp.mobile.ui.viewmodel.UiState
import com.gymapp.mobile.ui.viewmodel.UserViewModel

@Composable
fun LoginScreen(
    viewModel: UserViewModel,
    onNavigateToRegister: () -> Unit,
    onLoginSuccess: (String) -> Unit
) {

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var showPendingDialog by remember { mutableStateOf(false) }

    val isFormValid = email.contains("@") && password.length >= 8
    val state by viewModel.loginState.collectAsState()

    LaunchedEffect(state) {
        if (state is UiState.SuccessLogin) {
            val loginResult = state as UiState.SuccessLogin
            val role = loginResult.user.role

            when {
                role == "ADMIN" -> onLoginSuccess("admin_home")
                role == "TRAINER" -> onLoginSuccess("home")
                loginResult.isActive == "PENDING" -> showPendingDialog = true
                loginResult.isActive == "ACTIVE" -> onLoginSuccess("home")
                else -> onLoginSuccess("subscription")
            }
        }
    }

    if (showPendingDialog) {
        AlertDialog(
            onDismissRequest = { showPendingDialog = false },
            title = { Text("Payment Pending") },
            text = { Text("Your subscription is pending. Please proceed to the reception to finalize payment.") },
            confirmButton = {
                Button(onClick = { showPendingDialog = false }) { Text("OK") }
            }
        )
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFC4E5F5)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally

        ) {
            Box(
                modifier = Modifier.weight(0.4f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "BLUEPRINT",
                    style = MaterialTheme.typography.displayMedium,
                    color = Color(0xFF040F4A),
                    fontWeight = FontWeight.Black
                )
            }

            Column(
                modifier = Modifier.weight(0.6f),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                OutlinedTextField(
                    value = email,
                    onValueChange = {if (it.length <= 100) email = it },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth(0.8f),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFFE3F2FD),
                        unfocusedContainerColor = Color(0xFFE3F2FD),
                        focusedBorderColor = Color(0xFF0D1B2A),
                        unfocusedBorderColor = Color(0xFF0D1B2A)
                    ),
                    isError = email.isNotEmpty() && !isValidEmail(email)
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { if (it.length <= 50) password = it },
                    label = { Text("Password") },
                    modifier = Modifier.fillMaxWidth(0.8f),
                    shape = RoundedCornerShape(12.dp),
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                contentDescription = if (passwordVisible) "Hide password" else "Show password"
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFFE3F2FD),
                        unfocusedContainerColor = Color(0xFFE3F2FD),
                        focusedBorderColor = Color(0xFF0D1B2A),
                        unfocusedBorderColor = Color(0xFF0D1B2A)
                    ),
                    isError = password.isNotEmpty() && password.length < 8
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { viewModel.login(email, password) },
                    enabled = isFormValid && state !is UiState.Loading,
                    modifier = Modifier
                        .height(45.dp)
                        .padding(horizontal = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF89CFF0),
                        disabledContainerColor = Color(0xFFB0C4DE)
                    ),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        "Login",
                        color = Color(0xFF040F4A),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .padding(horizontal = 8.dp)
                    )
                }

                Text(
                    text = "Don't have an account? Register here",
                    modifier = Modifier
                        .clickable { onNavigateToRegister() }
                        .padding(top = 16.dp),
                    color = Color(0xFF040F4A),
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
            }

            when (val currentState = state) {
                is UiState.Loading -> CircularProgressIndicator()
                is UiState.Error -> Text(
                    "Error: ${currentState.message}",
                    color = MaterialTheme.colorScheme.error
                )

                is UiState.SuccessLogin -> Text("Welcome back!")
                is UiState.SuccessRegistration -> Text("Account created")
                is UiState.Idle -> {}
            }
        }
    }
}

