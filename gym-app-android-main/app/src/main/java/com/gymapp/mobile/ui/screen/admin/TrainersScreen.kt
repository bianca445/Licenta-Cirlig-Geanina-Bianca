package com.gymapp.mobile.ui.screen.admin

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gymapp.mobile.data.dto.UserResponseDTO
import com.gymapp.mobile.ui.viewmodel.admin.AdminViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainersScreen(
    viewModel: AdminViewModel,
    onNavigateBack: () -> Unit
) {
    val trainers by viewModel.trainers.collectAsStateWithLifecycle()
    val usersNoSub by viewModel.usersWithoutSub.collectAsStateWithLifecycle()

    var showDialog by remember { mutableStateOf(false) }
    var userToPromote by remember { mutableStateOf<UserResponseDTO?>(null) }

    LaunchedEffect(Unit) {
        viewModel.fetchTrainers()
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFC4E5F5)
    ){
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            "Gym Trainers",
                            color = Color(0xFF040F4A),
                            fontWeight = FontWeight.Bold
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFC4E5F5)),
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF040F4A))
                        }
                    }
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        viewModel.fetchUsersWithoutSubscription()
                        showDialog = true
                    },
                    containerColor = Color(0xFF040F4A)
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Add Trainer",
                        tint = Color.White
                    )
                }
            }
        ) { padding ->
            LazyColumn(modifier = Modifier.padding(padding).padding(16.dp)) {
                items(trainers) { trainer ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFC4E5F5)),
                        elevation = CardDefaults.cardElevation(4.dp),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        ListItem(
                            headlineContent = { Text("${trainer.firstName} ${trainer.lastName}") },
                            supportingContent = { Text(trainer.email) },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                        )
                    }
                }
            }

            if (showDialog) {
                AddTrainerDialog(
                    users = usersNoSub,
                    onDismiss = { showDialog = false },
                    onConfirm = { user ->
                        userToPromote = user
                    }
                )
            }

            if (userToPromote != null) {
                AlertDialog(
                    onDismissRequest = { userToPromote = null },
                    title = { Text("Confirm Promotion") },
                    text = { Text("Are you sure you want to promote ${userToPromote?.firstName} to Trainer?") },
                    confirmButton = {
                        TextButton(onClick = {
                            userToPromote?.let { viewModel.promoteToTrainer(it.id) }
                            userToPromote = null
                            showDialog = false
                        }) { Text("Yes") }
                    },
                    dismissButton = { TextButton(onClick = { userToPromote = null }) { Text("No") } }
                )
            }
        }
    }

}

@Composable
fun AddTrainerDialog(
    users: List<UserResponseDTO>,
    onConfirm: (UserResponseDTO) -> Unit,
    onDismiss: () -> Unit,
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredUsers = users.filter {
        it.firstName.contains(searchQuery, true) || it.lastName.contains(searchQuery, true)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select User") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search by name") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(modifier = Modifier.height(300.dp)) {
                    items(filteredUsers) { user ->
                        ListItem(
                            headlineContent = { Text("${user.firstName} ${user.lastName}") },
                            trailingContent = {
                                TextButton(onClick = { onConfirm(user) }) { Text("Add") }
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}