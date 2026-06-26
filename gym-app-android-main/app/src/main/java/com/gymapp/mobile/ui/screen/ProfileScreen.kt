package com.gymapp.mobile.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.unit.dp
import com.gymapp.mobile.data.dto.UpdateUserRequest
import com.gymapp.mobile.ui.components.BlueprintTitle
import com.gymapp.mobile.ui.isValidEmail
import com.gymapp.mobile.ui.viewmodel.UiState
import com.gymapp.mobile.ui.viewmodel.UserViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    userRole: String?,
    viewModel: UserViewModel,
    onLogout: () -> Unit,
    onNavigateBack: () -> Unit,
    onUpdateProfile: (UpdateUserRequest) -> Unit
){
    val user by viewModel.currentUser.collectAsState()
    val subscription by viewModel.subscription.collectAsState()
    val updateState by viewModel.updateState.collectAsState()

    var isLoading by remember { mutableStateOf(true) }
    var isEditing by remember { mutableStateOf(false) }

    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmNewPassword by remember { mutableStateOf("") }

    var currentPasswordVisible by remember { mutableStateOf(false) }
    var newPasswordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    val isEmailValid = isValidEmail(email)
    val isCurrentPasswordValid = currentPassword.length >= 8
    val isNewPasswordValid = newPassword.isEmpty() || newPassword.length >= 8
    val doPasswordsMatch = newPassword == confirmNewPassword

    val isSaveEnabled = isEmailValid &&
            isCurrentPasswordValid &&
            isNewPasswordValid &&
            doPasswordsMatch

    var initialEmail by remember { mutableStateOf("") }

    if (updateState is UiState.Error){
        val error = (updateState as UiState.Error).message
        AlertDialog(
            onDismissRequest = { viewModel.resetUpdateState() },
            title = { Text("Update failed") },
            text = { Text(error) },
            confirmButton = {
                TextButton(onClick = { viewModel.resetUpdateState() }) {
                    Text("OK")
                }

            }
        )
    }

    LaunchedEffect(updateState) {
        if (updateState is UiState.SuccessRegistration) {
            if (email != initialEmail){
                onLogout()
            }else{
                isEditing = false
                viewModel.resetUpdateState()
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.fetchCurrentUser()
        viewModel.fetchSubscription()
        isLoading = false
    }

    LaunchedEffect(isEditing) {
        if (isEditing) {
            currentPassword = ""
            newPassword = ""
            confirmNewPassword = ""
            firstName = user?.firstName ?: ""
            lastName = user?.lastName ?: ""
            initialEmail = user?.email ?: ""
        } else{
            currentPassword = ""
            newPassword = ""
            confirmNewPassword = ""
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFC4E5F5)
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            BlueprintTitle(modifier = Modifier.padding(top = 8.dp))
                        } },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back")
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            viewModel.performLogout()
                            onLogout()
                        }) {
                            Icon(
                                Icons.AutoMirrored.Filled.ExitToApp,
                                contentDescription = "Logout")
                        }
                    },
                    colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)),
                    elevation = CardDefaults.cardElevation(4.dp)
                ){
                    Column(modifier = Modifier.padding(8.dp)) {
                        user?.let{ currentUser ->
                            if (!isEditing) {
                                Text("Name: ${currentUser.firstName} ${currentUser.lastName}", style = MaterialTheme.typography.bodyLarge)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Email: ${currentUser.email}", style = MaterialTheme.typography.bodyLarge)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Created at: ${currentUser.createdAt?.toLocalDate() ?: "N/A"}", style = MaterialTheme.typography.bodyMedium)

                                Spacer(modifier = Modifier.height(16.dp))

                                Button(
                                    onClick = { isEditing = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Color(0xFF89CFF0)),
                                    shape = RoundedCornerShape(20.dp)
                                ){
                                    Icon(Icons.Default.Edit, contentDescription = null)
                                    Spacer(modifier = Modifier.padding(4.dp))
                                    Text(
                                        "Edit Profile",
                                        color = Color(0xFF040F4A),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            } else{
                                OutlinedTextField(
                                    value = currentPassword,
                                    onValueChange = { if (it.length <= 50) currentPassword = it },
                                    label = {
                                        Text("Current Password (Required)") },
                                    isError = (currentPassword.isEmpty() || currentPassword.length < 8) && isEditing, modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    visualTransformation = if (currentPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                    trailingIcon = {
                                        IconButton(onClick = { currentPasswordVisible = !currentPasswordVisible }) {
                                            Icon(
                                                imageVector = if (currentPasswordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                                contentDescription = null
                                            )
                                        }
                                    },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color(0xFFE3F2FD),
                                        unfocusedContainerColor = Color(0xFFE3F2FD),
                                        focusedBorderColor = Color(0xFF0D1B2A),
                                        unfocusedBorderColor = Color(0xFF0D1B2A)
                                    )
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = firstName,
                                    onValueChange = { if (it.length <= 20) firstName = it },
                                    label = { Text("First Name") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color(0xFFE3F2FD),
                                        unfocusedContainerColor = Color(0xFFE3F2FD),
                                        focusedBorderColor = Color(0xFF0D1B2A),
                                        unfocusedBorderColor = Color(0xFF0D1B2A)
                                    )
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = lastName,
                                    onValueChange = { if (it.length <= 20) lastName = it },
                                    label = { Text("Last Name") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color(0xFFE3F2FD),
                                        unfocusedContainerColor = Color(0xFFE3F2FD),
                                        focusedBorderColor = Color(0xFF0D1B2A),
                                        unfocusedBorderColor = Color(0xFF0D1B2A)
                                    )
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = email,
                                    onValueChange = { if (it.length <= 100) email = it },
                                    label = { Text("Email") },
                                    isError = !isEmailValid && email.isNotEmpty(),
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color(0xFFE3F2FD),
                                        unfocusedContainerColor = Color(0xFFE3F2FD),
                                        focusedBorderColor = Color(0xFF0D1B2A),
                                        unfocusedBorderColor = Color(0xFF0D1B2A)
                                    )
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = newPassword,
                                    onValueChange = { if (it.length <= 50) newPassword = it },
                                    label = { Text("New Password") },
                                    isError = newPassword.isNotEmpty() && !isNewPasswordValid,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    visualTransformation = if (newPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                    trailingIcon = {
                                        IconButton(onClick = { newPasswordVisible = !newPasswordVisible }) {
                                            Icon(
                                                imageVector = if (newPasswordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                                contentDescription = null
                                            )
                                        }
                                    },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color(0xFFE3F2FD),
                                        unfocusedContainerColor = Color(0xFFE3F2FD),
                                        focusedBorderColor = Color(0xFF0D1B2A),
                                        unfocusedBorderColor = Color(0xFF0D1B2A)
                                    )
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = confirmNewPassword,
                                    onValueChange = { if (it.length <= 50) confirmNewPassword = it },
                                    label = { Text("Confirm New Password") },
                                    isError = confirmNewPassword.isNotEmpty() && newPassword != confirmNewPassword,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                    trailingIcon = {
                                        IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                                            Icon(
                                                imageVector = if (confirmPasswordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                                contentDescription = null
                                            )
                                        }
                                    },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color(0xFFE3F2FD),
                                        unfocusedContainerColor = Color(0xFFE3F2FD),
                                        focusedBorderColor = Color(0xFF0D1B2A),
                                        unfocusedBorderColor = Color(0xFF0D1B2A)
                                    )
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                Button(
                                    onClick = {
                                        onUpdateProfile(UpdateUserRequest(firstName, lastName, email, currentPassword, newPassword, confirmNewPassword))
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(45.dp),
                                    enabled = isSaveEnabled,
                                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF89CFF0),
                                        disabledContainerColor = Color(0xFFB0C4DE)
                                    ),
                                    shape = RoundedCornerShape(20.dp)
                                ){
                                    Text(
                                        "Save Changes",
                                        color = Color(0xFF040F4A),
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                TextButton(
                                    onClick = { isEditing = false }
                                ) {
                                    Text("Cancel", color = Color(0xFF0D1B2A))
                                }
                            }
                        } ?: Text("Loading user data ...")
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                if (userRole != "TRAINER") {
                    Text("Your subscription:", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))

                    if (isLoading) {
                        CircularProgressIndicator()
                    } else if (subscription != null) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)),
                            elevation = CardDefaults.cardElevation(4.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    "Type: ${subscription?.type}",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    "Status: ${subscription?.status}",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (subscription?.status == "ACTIVE") Color(0xFF388E3C) else Color(0xFFD32F2F)
                                )
                                Text(
                                    "Start date: ${subscription?.startDate?.take(10) ?: "N/A"}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    "Expiration date: ${subscription?.endDate?.take(10) ?: "N/A"}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    } else {
                        Text("No active subscription found.")
                    }
                }
            }
        }
    }
}