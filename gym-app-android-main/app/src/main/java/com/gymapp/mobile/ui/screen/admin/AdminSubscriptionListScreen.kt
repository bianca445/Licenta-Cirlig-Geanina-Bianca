package com.gymapp.mobile.ui.screen.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gymapp.mobile.ui.viewmodel.admin.AdminViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminSubscriptionListScreen(
    viewModel: AdminViewModel,
    onNavigateBack: () -> Unit
){
    val subscriptions by viewModel.subscriptions.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf("ALL") }
    val statusOptions = listOf("ALL", "ACTIVE", "PENDING", "FAILED", "EXPIRED")

    val filteredSubscriptions = subscriptions.filter { sub ->
        val matchesStatus = (selectedStatus == "ALL" || sub.status == selectedStatus)
        val matchesName = sub.userName.contains(searchQuery, ignoreCase = true)
        matchesStatus && matchesName
    }

    var showDialog by remember { mutableStateOf(false) }
    var selectedAction by remember { mutableStateOf<Pair<() -> Unit, String>?>(null) }

    LaunchedEffect(Unit) {
        viewModel.fetchSubscriptions()
    }

    if (showDialog && selectedAction != null) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Confirm action") },
            text = { Text("Do you want to ${selectedAction!!.second}?") },
            confirmButton = {
                Button(onClick = {
                    selectedAction!!.first()
                    showDialog = false
                }) { Text("Yes") }
            },
            dismissButton = {
                Button(onClick = { showDialog = false }) { Text("No") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Customer Subscriptions", color = Color(0xFF040F4A)) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFC4E5F5)),
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF040F4A))
                    }
                }
            )
        }
    ){
        innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFC4E5F5))
                .padding(innerPadding)
        ){
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                placeholder = { Text("Search subscription by customer name") },
                singleLine = true,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp)
            )
            LazyRow(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(statusOptions) { status ->
                    androidx.compose.material3.FilterChip(
                        selected = selectedStatus == status,
                        onClick = { selectedStatus = status },
                        label = { Text(status) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ){
                items(filteredSubscriptions, key = {sub -> "${sub.id}-${sub.status}" }){sub ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ){
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ){
                            Text(
                                text = sub.userName,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF040F4A)
                            )
                            Text(
                                "Type: ${sub.type}"
                            )
                            Text(
                                "Payment Method: ${sub.paymentMethod ?: "N/A"}",
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                "Status: ${sub.status}",
                                color = if (sub.status == "PENDING") Color.Red else Color(0xFF040F4A)
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ){
                                if (sub.status == "PENDING" && sub.paymentMethod == "CASH"){
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(
                                        onClick = {
                                            selectedAction = Pair({ viewModel.approveCashPayment(sub.id) }, "approve cash payment")
                                            showDialog = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF89CFF0)),
                                        modifier = Modifier.weight(1f)
                                    ){
                                        Text("Approve Payment", color = Color(0xFF040F4A))
                                    }
                                }
                                Button(
                                    onClick = { selectedAction = Pair({ viewModel.deleteSubscription(sub.id) }, "delete subscription")
                                        showDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6961)),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Delete", color = Color.White)
                                }
                            }

                        }
                    }
                }
            }
        }
    }
}