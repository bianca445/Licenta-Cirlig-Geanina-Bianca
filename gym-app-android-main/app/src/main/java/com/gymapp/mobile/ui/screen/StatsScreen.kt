package com.gymapp.mobile.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gymapp.mobile.data.dto.stats.PersonalBestDTO
import com.gymapp.mobile.domain.model.MuscleGroup
import com.gymapp.mobile.ui.viewmodel.StatsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    viewModel: StatsViewModel,
    onNavigateBack: () -> Unit
){
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    val selectedGroup by viewModel.selectedMuscleGroup.collectAsStateWithLifecycle()
    val weeklyActivity by viewModel.weeklyActivity.collectAsStateWithLifecycle()
    val selectedWeek by viewModel.selectedWeek.collectAsStateWithLifecycle()

    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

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
                            "YOUR GYM STATS",
                            color = Color(0xFF040F4A),
                            fontWeight = FontWeight.Black
                        ) },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color(0xFF040F4A)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            }
        ){padding ->
            if(isLoading){
                Box(
                    modifier = Modifier.fillMaxSize()
                ){
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = Color(0xFF040F4A)
                        )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item{
                        Text(
                            "Personal Records",
                            color = Color(0xFF040F4A),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    item {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item {
                                CustomFilterChip(
                                    selected = selectedGroup == null,
                                    onClick = { viewModel.filterByMuscleGroup(null) },
                                    label = "All"
                                )
                            }
                            items(MuscleGroup.entries) { group ->
                                CustomFilterChip(
                                    selected = selectedGroup == group,
                                    onClick = { viewModel.filterByMuscleGroup(group) },
                                    label = group.displayName
                                )
                            }
                        }
                    }
                    items(stats) { pb -> PersonalBestItem(pb) }

                    item{Spacer(modifier = Modifier.height(8.dp))}

                    item {
                        Text(
                            "Weekly Activity",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color(0xFF040F4A),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    item {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CustomFilterChip(
                                selected = selectedWeek == "current",
                                onClick = { viewModel.setWeekFilter("current") },
                                label = "This Week"
                            )
                            CustomFilterChip(
                                selected = selectedWeek == "previous",
                                onClick = { viewModel.setWeekFilter("previous") },
                                label = "Last Week"
                            )
                        }
                    }

                    item {
                        weeklyActivity?.let { activity ->
                            val data = if (selectedWeek == "current") activity.currentWeek else activity.previousWeek
                            WeeklyChart(data)
                        } ?: Text(
                            "loading activities",
                            color = Color(0xFF040F4A)
                            )
                    }
                }
            }
        }
    }
}

@Composable
fun PersonalBestItem(pb: PersonalBestDTO){
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ){
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = pb.exerciseName,
                color = Color(0xFF040F4A),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Muscle: ${pb.muscleGroup}",
                color = Color(0xFF040F4A).copy(alpha = 0.7f),
                style = MaterialTheme.typography.bodySmall
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Max Weight: ${pb.maxWeight} kg",
                    color = Color(0xFF040F4A),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Reps: ${pb.reps}",
                    color = Color(0xFF040F4A),
                )
            }
            Text(
                text = "Date: ${pb.date.take(10)}",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF040F4A).copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun WeeklyChart(data: Map<String, Long>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            if (data.isEmpty())
                Text(
                    "No activity recorded for this period.",
                    color = Color(0xFF040F4A)
                )
            else data.forEach { (muscle, count) ->
                Column(
                    modifier = Modifier.padding(vertical = 4.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            muscle,
                            color = Color(0xFF040F4A),
                            fontWeight = FontWeight.Bold)
                        Text(
                            "$count sets",
                            color = Color(0xFF040F4A)
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (count.toFloat() / 10f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(8.dp),
                        color = Color(0xFF89CFF0),
                        trackColor = Color(0xFFE3F2FD)
                    )
                }
            }
        }
    }
}

@Composable
fun CustomFilterChip(selected: Boolean, onClick: () -> Unit, label: String) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = Color(0xFFE3F2FD),
            selectedContainerColor = Color(0xFF89CFF0),
            selectedLabelColor = Color(0xFF040F4A)
        )
    )
}
