package com.gymapp.mobile.ui.screen

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.gymapp.mobile.data.dto.UserRegistrationDTO
import com.gymapp.mobile.ui.isValidEmail
import com.gymapp.mobile.ui.viewmodel.UiState
import com.gymapp.mobile.ui.viewmodel.UserViewModel

@Composable

fun RegisterScreen(
    navController: NavController,
    viewModel: UserViewModel,
    onNavigateBack: () -> Unit
) {

    val context = LocalContext.current

    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    val isFormValid = email.contains("@") &&
            password.length >= 8 &&
            password == confirmPassword &&
            firstName.isNotEmpty() &&
            lastName.isNotEmpty()

    val state by viewModel.loginState.collectAsState()

    LaunchedEffect(state) {
        if (state is UiState.SuccessRegistration) {
            Toast.makeText(context, "Registration successful! Please log in.", Toast.LENGTH_LONG)
                .show()
            navController.navigate("login") {
                popUpTo("register") { inclusive = true }
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFC4E5F5)
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            IconButton(
                onClick = { onNavigateBack() },
                modifier = Modifier
                    .padding(16.dp)
                    .align(Alignment.TopStart)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to Login",
                    tint = Color(0xFF040F4A)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "REGISTER",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFF040F4A),
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(top = 48.dp, bottom = 16.dp)
                )

                OutlinedTextField(
                    value = firstName,
                    onValueChange = { if (it.length <= 20) firstName = it },
                    label = { Text("First Name") },
                    modifier = Modifier.fillMaxWidth(0.8f),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFFE3F2FD),
                        unfocusedContainerColor = Color(0xFFE3F2FD),
                        focusedBorderColor = Color(0xFF0D1B2A),
                        unfocusedBorderColor = Color(0xFF0D1B2A)
                    )
                )

                OutlinedTextField(
                    value = lastName,
                    onValueChange = { if (it.length <= 20) lastName = it },
                    label = { Text("Last Name") },
                    modifier = Modifier.fillMaxWidth(0.8f),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFFE3F2FD),
                        unfocusedContainerColor = Color(0xFFE3F2FD),
                        focusedBorderColor = Color(0xFF0D1B2A),
                        unfocusedBorderColor = Color(0xFF0D1B2A)
                    )
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { if (it.length <= 100) email = it },
                    label = { Text("Email") },
                    isError = email.isNotEmpty() && !isValidEmail(email),
                    modifier = Modifier.fillMaxWidth(0.8f),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFFE3F2FD),
                        unfocusedContainerColor = Color(0xFFE3F2FD),
                        focusedBorderColor = Color(0xFF0D1B2A),
                        unfocusedBorderColor = Color(0xFF0D1B2A)
                    )
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { if (it.length <= 50) password = it },
                    label = { Text("Password") },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                contentDescription = if (passwordVisible) "Hide password" else "Show password"
                            )
                        }
                    },
                    isError = password.isNotEmpty() && password.length < 8,
                    modifier = Modifier.fillMaxWidth(0.8f),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFFE3F2FD),
                        unfocusedContainerColor = Color(0xFFE3F2FD),
                        focusedBorderColor = Color(0xFF0D1B2A),
                        unfocusedBorderColor = Color(0xFF0D1B2A)
                    )
                )

                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { if (it.length <= 50) confirmPassword = it },
                    label = { Text("Confirm Password") },
                    visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                            Icon(
                                imageVector = if (confirmPasswordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                contentDescription = if (confirmPasswordVisible) "Hide confirm password" else "Show confirm password"
                            )
                        }
                    },
                    isError = password != confirmPassword && confirmPassword.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth(0.8f),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFFE3F2FD),
                        unfocusedContainerColor = Color(0xFFE3F2FD),
                        focusedBorderColor = Color(0xFF0D1B2A),
                        unfocusedBorderColor = Color(0xFF0D1B2A)
                    )
                )

                Button(
                    onClick = {
                        viewModel.register(
                            UserRegistrationDTO(
                                firstName,
                                lastName,
                                email,
                                password,
                                confirmPassword
                            )
                        )
                    },
                    enabled = isFormValid && state !is UiState.Loading,
                    modifier = Modifier
                        .height(45.dp)
                        .fillMaxWidth(0.8f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF89CFF0),
                        disabledContainerColor = Color(0xFFB0C4DE)
                    ),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        "Register",
                        color = Color(0xFF040F4A),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }

                when (state) {
                    is UiState.Loading -> CircularProgressIndicator()
                    is UiState.Error -> Text(
                        "Error: ${(state as UiState.Error).message}",
                        color = MaterialTheme.colorScheme.error
                    )

                    else -> {}
                }
            }
        }
    }
}