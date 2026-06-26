package com.gymapp.mobile.ui.screen

import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gymapp.mobile.data.SessionCache
import com.gymapp.mobile.data.dto.workout.ExerciseSetResponseDTO
import com.gymapp.mobile.ui.viewmodel.WorkoutSessionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutSessionScreen(
    viewModel: WorkoutSessionViewModel,
    onNavigateBack: () -> Unit
) {
    var showExitDialog by remember { mutableStateOf(false) }
    var isFinishing by remember { mutableStateOf(false) }

    val workout = SessionCache.currentWorkout
    val historicalSets = SessionCache.lastSessionSets ?: emptyList()

    BackHandler {
        showExitDialog = true
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("Finish Session?") },
            text = { Text("Are you sure you want to exit? Your session will be completed automatically.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.finishSession()
                    SessionCache.clearCurrentWorkout()
                    SessionCache.clearLastSessionSets()
                    showExitDialog = false
                    onNavigateBack()
                }) { Text("Finish") }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) { Text("Stay") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Workout Session") },
                navigationIcon = {
                    IconButton(onClick = { showExitDialog = true }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            if (workout != null) {
                Text(
                    text = workout.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (workout != null) {
                    items(workout.workoutExercises) { exercise ->
                        val lastSets = historicalSets.filter { it.workoutExerciseId == exercise.id }
                        ExerciseSessionCard(
                            viewModel = viewModel,
                            workoutExerciseId = exercise.id,
                            exerciseName = exercise.name,
                            historicalSets = lastSets
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    isFinishing = true
                    viewModel.finishSession()
                    SessionCache.clearCurrentWorkout()
                    SessionCache.clearLastSessionSets()
                    onNavigateBack()
                },
                enabled = !isFinishing,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF040F4A))
            ) {
                Text(if (isFinishing) "Finishing..." else "Finish Session", color = Color.White)
            }
        }
    }
}

@Composable
fun ExerciseSessionCard(
    viewModel: WorkoutSessionViewModel,
    workoutExerciseId: Long,
    exerciseName: String,
    historicalSets: List<ExerciseSetResponseDTO>
) {
    var activeSets by remember { mutableStateOf(listOf<SetInputData>()) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            val isLastSetCompleted = activeSets.isEmpty() || activeSets.last().isCompleted

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    exerciseName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                if (activeSets.size < 5) {
                    IconButton(
                        onClick = {
                            val nextSetNumber = activeSets.size + 1
                            val prev = historicalSets.find { it.setNumber == nextSetNumber }
                            activeSets =
                                activeSets + SetInputData(nextSetNumber, prev, "", "", false)
                        },
                        enabled = isLastSetCompleted
                    ) {
                        Icon(
                            Icons.Default.Add,
                            "Add Set",
                            tint = if (isLastSetCompleted) Color.Black else Color.Gray
                        )
                    }
                }
            }
            if (activeSets.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                HeaderRow()
            }

            activeSets.forEachIndexed { index, data ->
                SetRow(
                    data = data,
                    onWeightChange = { w ->
                        activeSets = activeSets.toMutableList().apply {
                            this[index] = this[index].copy(weight = w)
                        }
                    },
                    onRepsChange = { r ->
                        activeSets = activeSets.toMutableList().apply {
                            this[index] = this[index].copy(reps = r)
                        }
                    },
                    onCheck = {
                        viewModel.addSet(
                            workoutExerciseId,
                            data.setNumber,
                            data.reps.toInt(),
                            data.weight.toDouble()
                        )
                        activeSets = activeSets.toMutableList().apply {
                            this[index] = this[index].copy(isCompleted = true)
                        }
                    },
                    onDelete = {
                        activeSets = activeSets.toMutableList().apply {
                            removeAt(index)
                        }
                    }
                )
            }
        }
    }
}

data class SetInputData(
    val setNumber: Int,
    val previous: ExerciseSetResponseDTO?,
    val weight: String,
    val reps: String,
    val isCompleted: Boolean
)

@Composable
fun HeaderRow() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "SET",
            modifier = Modifier.width(30.dp),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Gray
        )
        Text(
            "PREVIOUS",
            modifier = Modifier.weight(1f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Gray
        )
        Text(
            "KG",
            modifier = Modifier.width(60.dp),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Gray
        )
        Text(
            "REPS",
            modifier = Modifier.width(60.dp),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Gray
        )
        Spacer(modifier = Modifier.width(48.dp))
    }
}

@Composable
fun SetRow(
    data: SetInputData,
    onWeightChange: (String) -> Unit,
    onRepsChange: (String) -> Unit,
    onCheck: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            "${data.setNumber}",
            modifier = Modifier.width(30.dp),
            fontWeight = FontWeight.Bold
        )
        Text(
            data.previous?.let { "${it.weight}kg x ${it.reps}" } ?: "-",
            modifier = Modifier.weight(1f),
            color = Color.Gray, fontSize = 12.sp
        )
        OutlinedTextField(
            value = data.weight,
            onValueChange = { input ->
                val formatted = input.replace(',', '.')
                val weightValue = formatted.toDoubleOrNull()
                if (formatted.isEmpty() || formatted.matches(Regex("^\\d*\\.?\\d{0,2}$")) && (weightValue == null || (weightValue > 0 && weightValue <= 1000.0))) {
                    onWeightChange(formatted)
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.width(60.dp),
            enabled = !data.isCompleted,
            singleLine = true
        )

        Spacer(modifier = Modifier.width(8.dp))

        OutlinedTextField(
            value = data.reps,
            onValueChange = { input ->
                val repsValue = input.toIntOrNull()
                if (input.isEmpty() || input.all { it.isDigit() } && (repsValue == null || (repsValue > 0 && repsValue <= 100))) {
                    onRepsChange(input)
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.width(60.dp),
            enabled = !data.isCompleted,
            singleLine = true
        )
        if (!data.isCompleted) {
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, "Delete", tint = Color.Red)
            }
        }
        IconButton(
            onClick = onCheck,
            enabled = !data.isCompleted && data.weight.isNotEmpty() && data.reps.isNotEmpty()
        ) {
            Icon(
                if (data.isCompleted) Icons.Default.Check
                else Icons.Default.Done,

                "Complete",
                tint = if (data.isCompleted) Color.Green else Color.Black
            )
        }
    }
}

