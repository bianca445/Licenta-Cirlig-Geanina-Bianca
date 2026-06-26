package com.gymapp.mobile.ui.screen.clientTrainer

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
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
import com.gymapp.mobile.data.dto.clientTrainer.ClientLastSessionSummaryDTO
import com.gymapp.mobile.data.dto.clientTrainer.ClientResponseDTO
import com.gymapp.mobile.ui.viewmodel.ClientTrainerViewModel
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainerClientsScreen(
    viewModel: ClientTrainerViewModel,
    onNavigateBack: () -> Unit
){
    val activeClients by viewModel.activeClients.collectAsState()
    val pendingRequests by viewModel.pendingRequests.collectAsState()
    var showDialog by remember { mutableStateOf(false) }

    val lastSession by viewModel.lastSession.collectAsState()
    val showLastSessionDialog by viewModel.showLastSessionDialog.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadTrainerData()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Clients") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showDialog = true }){
                        BadgedBox(
                            badge = { if (pendingRequests.isNotEmpty())
                                Badge { Text("${pendingRequests.size}") }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Pending Requests"
                            )
                        }
                    }

                }
            )
        }
    ){padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
        ){
            item {
                Text(
                    "Active Clients", style
                    = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp))
            }

            items(activeClients) { client ->
                ClientCard(
                    client = client,
                    onClick = {
                        viewModel.loadClientLastSession(client.id)
                    }
                )
            }
        }

        if (showDialog) {
            RequestsDialog(
                requests = pendingRequests,
                onDismiss = { showDialog = false },
                onDecision = { clientId, accepted ->
                    viewModel.handleDecision(clientId, accepted)
                }
            )
        }

        if (showLastSessionDialog && lastSession != null) {
            ClientLastSessionDialog(
                session = lastSession!!,
                onDismiss = { viewModel.dismissLastSessionDialog() }
            )
        }
    }
}

@Composable
fun ClientCard(
    client: ClientResponseDTO,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "${client.firstName} ${client.lastName}",
                fontWeight = FontWeight.Bold
            )
            Text(client.email, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun RequestsDialog(
    requests: List<ClientResponseDTO>,
    onDismiss: () -> Unit,
    onDecision: (UUID, Boolean) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pending Requests") },
        text = {
            LazyColumn {
                items(requests) { request ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${request.firstName} ${request.lastName}", modifier = Modifier.weight(1f))
                        TextButton(onClick = { onDecision(request.id, false) }) { Text("Reject", color = Color.Red) }
                        Button(onClick = { onDecision(request.id, true) }) { Text("Accept") }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}

@Composable
fun ClientLastSessionDialog(
    session: ClientLastSessionSummaryDTO,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Last Workout: ${session.workoutName}")
        },
        text = {
            Column {
                Text("Date: ${session.sessionDate}")
                Text("Duration: ${session.durationMinutes} min")

                Spacer(modifier = Modifier.height(8.dp))

                Text("Exercises:", fontWeight = FontWeight.Bold)

                session.exercises.forEach {
                    Text("• ${it.name} (${it.muscleGroup})")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}