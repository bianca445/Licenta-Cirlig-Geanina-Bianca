package com.gymapp.mobile.ui.screen.clientTrainer

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.unit.dp
import com.gymapp.mobile.data.dto.clientTrainer.TrainerResponseDTO
import com.gymapp.mobile.ui.viewmodel.ClientTrainerViewModel
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientTrainerScreen(
    viewModel: ClientTrainerViewModel,
    onNavigateBack: () -> Unit
){
    val trainer by viewModel.currentTrainer.collectAsState()
    val allTrainers by viewModel.allTrainers.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val isPending by viewModel.isPending.collectAsState()

    var showListDialog by remember { mutableStateOf(false) }
    var showConfirmDialog by remember { mutableStateOf(false) }
    var selectedTrainer by remember { mutableStateOf<TrainerResponseDTO?>(null) }

    LaunchedEffect(Unit) {
        viewModel.checkTrainerStatus()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Trainer") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(16.dp)
        ) {
            when {
                trainer != null -> {
                    trainer?.let { TrainerCard(name = "${it.firstName} ${it.lastName}") }
                }
                isPending -> {
                    Text("Waiting for confirmation...", fontWeight = FontWeight.Bold, color = Color.Gray)
                }
                else -> {
                    Text("You don't have a trainer yet.")
                    Button(onClick = {
                        viewModel.loadAllTrainers()
                        showListDialog = true
                    }) {
                        Text("Find a Trainer")
                    }
                }
            }
            errorMessage?.let {
                Text(text = it, color = Color.Red, modifier = Modifier.padding(top = 8.dp))
            }
        }

        if (showListDialog) {
            TrainerListDialog(
                trainers = allTrainers,
                onDismiss = { showListDialog = false },
                onTrainerSelected = { id ->
                    selectedTrainer = allTrainers.find { it.id == id }
                    showConfirmDialog = true
                }
            )
        }

        if (showConfirmDialog && selectedTrainer != null) {
            ConfirmRequestDialog(
                trainerName = "${selectedTrainer!!.firstName} ${selectedTrainer!!.lastName}",
                onDismiss = { showConfirmDialog = false },
                onConfirm = {
                    viewModel.sendRequest(selectedTrainer!!.id)
                    showConfirmDialog = false
                }
            )
        }
    }
}

@Composable
fun TrainerCard(name: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Trainer Icon",
                tint = Color(0xFF040F4A),
                modifier = Modifier.padding(end = 16.dp)
            )
            Text(
                text = "Your Trainer: $name",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF040F4A)
            )
        }
    }
}
@Composable
fun TrainerListDialog(
    trainers: List<TrainerResponseDTO>,
    onDismiss: () -> Unit,
    onTrainerSelected: (UUID) -> Unit
){
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select a Trainer") },
        text = {
            LazyColumn {
                items(trainers) { trainer ->
                    TextButton(onClick = {
                        onTrainerSelected(trainer.id)
                        onDismiss()
                    }) {
                        Text("${trainer.firstName} ${trainer.lastName}")
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun ConfirmRequestDialog(
    trainerName: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Send Request") },
        text = { Text("Are you sure you want to send a request to $trainerName?") },
        confirmButton = {
            Button(onClick = { onConfirm(); onDismiss() }) { Text("Yes") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("No") }
        }
    )
}