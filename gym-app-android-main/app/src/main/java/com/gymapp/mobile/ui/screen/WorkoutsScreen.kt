package com.gymapp.mobile.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gymapp.mobile.data.SessionCache
import com.gymapp.mobile.data.dto.workout.CreateWorkoutRequestDTO
import com.gymapp.mobile.data.dto.workout.EditWorkoutRequestDTO
import com.gymapp.mobile.data.dto.workout.ExerciseSearchResultDTO
import com.gymapp.mobile.data.dto.workout.ExerciseSelectionDTO
import com.gymapp.mobile.data.dto.workout.WorkoutResponseDTO
import com.gymapp.mobile.domain.model.MuscleGroup
import com.gymapp.mobile.ui.components.BlueprintTitle
import com.gymapp.mobile.ui.viewmodel.WorkoutUiState
import com.gymapp.mobile.ui.viewmodel.WorkoutViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutsScreen(
    viewModel: WorkoutViewModel,
    userRole: String?,
    onNavigateBack: () -> Unit,
    onNavigateToSession: (Long) -> Unit
){
    val uiState by viewModel.uiState.collectAsState()
    var showCreateDialog by remember { mutableStateOf(false) }

    var showDeleteDialog by remember { mutableStateOf(false) }
    var workoutToDelete by remember { mutableStateOf<WorkoutResponseDTO?>(null) }

    var showEditDialog by remember { mutableStateOf(false) }
    var editingWorkout by remember { mutableStateOf<WorkoutResponseDTO?>(null) }

    var showDetailDialog by remember { mutableStateOf(false) }
    var selectedWorkout by remember { mutableStateOf<WorkoutResponseDTO?>(null) }

    LaunchedEffect(Unit) {
        viewModel.getUserWorkouts()
    }

    if (uiState is WorkoutUiState.Error) {
        AlertDialog(
            onDismissRequest = { viewModel.resetError() },
            title = { Text("Error") },
            text = { Text((uiState as WorkoutUiState.Error).message) },
            confirmButton = {
                TextButton(onClick = { viewModel.resetError() }) {
                    Text("OK")
                }
            }
        )
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFC4E5F5)
    ){
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                    title = {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(end = 48.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            BlueprintTitle()
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color(0xFF040F4A))
                        }
                    }
                )
            }
        ){ padding ->
            Box(modifier = Modifier.fillMaxSize().padding(padding)
            ){
                when (val state = uiState) {
                    is WorkoutUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                    is WorkoutUiState.SuccessList -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(state.workouts) { workout ->
                                WorkoutCard(
                                    workout = workout,
                                    onClick = {
                                      selectedWorkout = workout
                                      showDetailDialog = true

                                    },
                                    onEdit = {
                                        editingWorkout = workout
                                        showEditDialog = true
                                    },
                                    onDelete = {
                                        workoutToDelete = workout
                                        showDeleteDialog = true
                                    }
                                )
                            }
                        }
                    }
                    else -> {}
                }

                FloatingActionButton(
                    onClick = { showCreateDialog = true },
                    containerColor = Color(0xFF040F4A),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 16.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Workout", tint = Color.White)
                }
            }

            if (showDetailDialog && selectedWorkout != null){
                WorkoutDetailDialog(
                    workout = selectedWorkout!!,
                    onDismiss = { showDetailDialog = false },
                    onStart = {
                        SessionCache.currentWorkout = selectedWorkout
                        viewModel.startSession(selectedWorkout!!.id) {response ->
                            showDetailDialog = false
                            if (response != null) {
                                SessionCache.activeSessionId = response.sessionId
                                SessionCache.lastSessionSets = response.lastSessionSets
                                onNavigateToSession(response.sessionId)
                            }
                        }
                    },
                    userRole = userRole
                )
            }

            if (showDeleteDialog && workoutToDelete != null) {
                AlertDialog(
                    onDismissRequest = { showDeleteDialog = false },
                    title = { Text("Delete Workout") },
                    text = { Text("Are you sure you want to delete '${workoutToDelete?.name}'? This action cannot be undone.") },
                    confirmButton = {
                        TextButton(onClick = {
                            viewModel.deleteWorkout(workoutToDelete!!.id)
                            showDeleteDialog = false
                            workoutToDelete = null
                        }) {
                            Text("Yes", color = Color.Red)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDeleteDialog = false }) {
                            Text("No")
                        }
                    }
                )
            }

            if (showCreateDialog) {
                CreateWorkoutDialog(
                    onDismiss = {
                        showCreateDialog = false
                                viewModel.getUserWorkouts()
                                },
                    onSave = { name, desc, ids ->
                        viewModel.createWorkout(CreateWorkoutRequestDTO(name, desc, ids))
                        showCreateDialog = false
                        viewModel.getUserWorkouts()
                    },
                    searchExercises = { dto -> viewModel.searchExercises(dto) },
                    clearSearchResults = { viewModel.clearSearchResults() },
                    searchResults = (uiState as? WorkoutUiState.SuccessSearchResults)?.exercises ?: emptyList()
                )
            }

            if (showEditDialog && editingWorkout != null) {

                val currentWorkout = (uiState as? WorkoutUiState.SuccessList)?.workouts
                    ?.find { it.id == editingWorkout!!.id } ?: editingWorkout!!

                EditWorkoutDialog(
                    workout = currentWorkout,
                    onDismiss = {
                        showEditDialog = false
                        editingWorkout = null
                    },
                    onEditAction = { wId, eId, isAdd ->
                        viewModel.editWorkoutExercise(EditWorkoutRequestDTO(wId, eId, isAdd))

                    },
                    searchExercises = { dto -> viewModel.searchExercises(dto) },
                    clearSearchResults = { viewModel.clearSearchResults() },
                    searchResults = (uiState as? WorkoutUiState.SuccessSearchResults)?.exercises ?: emptyList()
                )
            }
        }
    }
}

@Composable
fun CreateWorkoutDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, List<Long>) -> Unit,
    searchExercises: (ExerciseSelectionDTO) -> Unit,
    clearSearchResults: () -> Unit,
    searchResults: List<ExerciseSearchResultDTO>
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedMuscleGroup by remember { mutableStateOf<MuscleGroup?>(null) }
    var expanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    val selectedExercises = remember { mutableStateListOf<ExerciseSearchResultDTO>() }

    fun resetFilters() {
        searchQuery = ""
        selectedMuscleGroup = null
        expanded = false
        clearSearchResults()
    }

    LaunchedEffect(Unit) {
        resetFilters()
    }

    LaunchedEffect(searchQuery, selectedMuscleGroup) {
        if (selectedMuscleGroup != null && searchQuery.length >= 2) {
            kotlinx.coroutines.delay(500)
            searchExercises(ExerciseSelectionDTO(searchQuery, selectedMuscleGroup!!.displayName))
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "New Workout",
                fontSize = 18.sp)
                },
        text = {
            Column(modifier = Modifier.fillMaxWidth().heightIn(max = 550.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name*", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth().height(56.dp))

                Spacer(modifier = Modifier.height(6.dp))

                Text("Search Exercises:", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))

                Spacer(modifier = Modifier.height(4.dp))

                if (selectedExercises.size < 20) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ){
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = { Text("Exercise", fontSize = 12.sp) },
                            modifier = Modifier.weight(1f).height(56.dp),
                            enabled = selectedMuscleGroup != null,
                        )

                        Box {
                            TextButton(
                                onClick = { expanded = true },
                                modifier = Modifier.height(56.dp)
                            ) {
                                Text(selectedMuscleGroup?.displayName?.take(6) ?: "Group ▼")
                            }

                            DropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false },
                                modifier = Modifier.heightIn(max = 300.dp)
                            ) {
                                MuscleGroup.entries.forEach { group ->
                                    androidx.compose.material3.DropdownMenuItem(
                                        text = { Text(group.displayName) },
                                        onClick = {
                                            selectedMuscleGroup = group
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    LazyColumn(modifier = Modifier.heightIn(max = 150.dp)) {
                        items(searchResults) { ex ->
                            TextButton(onClick = {
                                if (!selectedExercises.contains(ex)) selectedExercises.add(ex)
                                resetFilters()
                            }) { Text(ex.name) }
                        }
                    }

                } else{
                    Text(
                        "Max number of exercises reached!",
                        color = Color.Red,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                }


                Spacer(modifier = Modifier.height(6.dp))

                Text("Selected Exercises:", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 200.dp)
                        .padding(vertical = 4.dp)
                ){
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ){
                        items(selectedExercises) { ex ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = ex.name, modifier = Modifier.weight(1f))
                                    IconButton(onClick = { selectedExercises.remove(ex) }) {
                                        Icon(Icons.Default.Close, contentDescription = "Remove")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, description, selectedExercises.map { it.id }) },
                enabled = name.isNotEmpty() && selectedExercises.isNotEmpty()
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun EditWorkoutDialog(
    workout: WorkoutResponseDTO,
    onDismiss: () -> Unit,
    onEditAction: (Long, Long, Boolean) -> Unit,
    searchExercises: (ExerciseSelectionDTO) -> Unit,
    clearSearchResults: () -> Unit,
    searchResults: List<ExerciseSearchResultDTO>
) {
    var currentExercises by remember(workout) { mutableStateOf(workout.workoutExercises) }

    var searchQuery by remember { mutableStateOf("") }
    var selectedMuscleGroup by remember { mutableStateOf<MuscleGroup?>(null) }
    var expanded by remember { mutableStateOf(false) }
    var isModified by remember { mutableStateOf(false) }

    LaunchedEffect(workout) {
        currentExercises = workout.workoutExercises
    }

    fun resetFilters() {
        searchQuery = ""
        selectedMuscleGroup = null
        expanded = false
        clearSearchResults()
    }

    LaunchedEffect(searchQuery, selectedMuscleGroup) {
        if (selectedMuscleGroup != null && searchQuery.length >= 2) {
            kotlinx.coroutines.delay(500)
            searchExercises(ExerciseSelectionDTO(searchQuery, selectedMuscleGroup!!.displayName))
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit: ${workout.name}", fontSize = 18.sp) },
        text = {
            Column(modifier = Modifier.fillMaxWidth().heightIn(max = 600.dp)) {
                Text("Current Exercises:", fontWeight = FontWeight.Bold)
                Column(modifier = Modifier.fillMaxWidth().heightIn(max = 200.dp)) {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(workout.workoutExercises) { ex ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.padding(8.dp).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = ex.name, modifier = Modifier.weight(1f))

                                    if(workout.workoutExercises.size > 1){
                                        IconButton(onClick = {
                                            isModified = true
                                            currentExercises = currentExercises.filter { it.id != ex.id }
                                            onEditAction(workout.id, ex.id, false)
                                        }) {
                                            Icon(Icons.Default.Close, contentDescription = "Remove")
                                        }
                                    } else{
                                        Spacer(modifier = Modifier.height(48.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (workout.workoutExercises.size < 20) {
                    Text("Search Exercises:", fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = { Text("Exercise", fontSize = 12.sp) },
                            modifier = Modifier.weight(1f).height(56.dp),
                            enabled = selectedMuscleGroup != null,
                        )
                        Box {
                            TextButton(onClick = { expanded = true }, modifier = Modifier.height(56.dp)) {
                                Text(selectedMuscleGroup?.displayName?.take(6) ?: "Group ▼")
                            }
                            DropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false },
                                modifier = Modifier.heightIn(max = 300.dp)
                                ) {
                                MuscleGroup.entries.forEach { group ->
                                    androidx.compose.material3.DropdownMenuItem(
                                        text = { Text(group.displayName) },
                                        onClick = { selectedMuscleGroup = group; expanded = false }
                                    )
                                }
                            }
                        }
                    }

                    LazyColumn(modifier = Modifier.heightIn(max = 150.dp)) {
                        items(searchResults) { ex ->
                            TextButton(onClick = {
                                isModified = true
                                if (currentExercises.none { it.id == ex.id }) {
                                    onEditAction(workout.id, ex.id, true)
                                }
                                resetFilters()
                            }) { Text("${ex.name}") }
                        }
                    }
                } else {
                    Text("Max number of exercises reached!", color = Color.Red, fontWeight = FontWeight.Bold)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isModified) "Finish" else "Done")
            }
        }
    )
}

@Composable
fun WorkoutCard(
    workout: WorkoutResponseDTO,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp).clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ){
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            ) {
                Text(text = workout.name, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color(0xFF040F4A))
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = workout.description, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF0D1B2A))
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "${workout.workoutExercises.size} Exercises", color = Color(0xFF040F4A), fontWeight = FontWeight.SemiBold)
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                IconButton(onClick = onEdit, modifier = Modifier.height(32.dp)) {
                    Icon(androidx.compose.material.icons.Icons.Default.Edit, contentDescription = "Edit", tint = Color(0xFF040F4A))
                }
                IconButton(onClick = onDelete, modifier = Modifier.height(32.dp)) {
                    Icon(androidx.compose.material.icons.Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                }
            }
        }
    }
}

@Composable
fun WorkoutDetailDialog(
    workout: WorkoutResponseDTO,
    onDismiss: () -> Unit,
    onStart: () -> Unit,
    userRole: String?
){
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(workout.name, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text(workout.description)
                Spacer(modifier = Modifier.height(16.dp))
                Text("Exercises:", fontWeight = FontWeight.SemiBold)
                LazyColumn(modifier = Modifier.heightIn(max = 200.dp)){
                    items(workout.workoutExercises){ ex ->
                        Text("${ex.name}")
                    }
                }
            }
        },
        confirmButton = {
            if(userRole != "TRAINER"){
                Button(onClick = onStart) { Text("Start Session") }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}