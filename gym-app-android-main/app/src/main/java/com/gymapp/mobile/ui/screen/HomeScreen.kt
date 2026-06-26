package com.gymapp.mobile.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.gymapp.mobile.ui.FeatureCard
import com.gymapp.mobile.ui.components.BlueprintTitle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    userRole: String?,
    onNavigateToProfile: () -> Unit,
    onNavigateToWorkouts: () -> Unit,
    onNavigateToStats: () -> Unit,
    onNavigateToClientTrainer: () -> Unit,
    onNavigateToTrainerClients: () -> Unit
) {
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
                        ){
                            BlueprintTitle()
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Design your strength",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFF040F4A)
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onNavigateToProfile) {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = "Profile",
                                tint = Color(0xFF040F4A)
                            )
                        }
                    }
                )
            }

        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ){
                Spacer(modifier = Modifier.height(16.dp))

                FeatureCard(
                    label = "Workouts",
                    icon = Icons.Default.Favorite,
                    onClick = onNavigateToWorkouts,
                    modifier = Modifier.fillMaxWidth().height(150.dp)
                )

                if (userRole != "TRAINER"){
                    FeatureCard(
                        label = "Workout History Stats",
                        icon = Icons.Default.History,
                        onClick = onNavigateToStats,
                        modifier = Modifier.fillMaxWidth().height(150.dp)
                    )
                }

                if (userRole == "TRAINER") {
                    FeatureCard(
                        label = "My Clients",
                        icon = Icons.Default.Person,
                        onClick = onNavigateToTrainerClients,
                        modifier = Modifier.fillMaxWidth().height(150.dp)
                    )
                }

                if (userRole != "TRAINER") {
                    FeatureCard(
                        label = "My Trainer",
                        icon = Icons.Default.Person,
                        onClick = onNavigateToClientTrainer,
                        modifier = Modifier.fillMaxWidth().height(150.dp)
                    )
                }
            }
        }
    }
}