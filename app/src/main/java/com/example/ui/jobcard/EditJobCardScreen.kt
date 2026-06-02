package com.example.ui.jobcard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.models.ProblemItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditJobCardScreen(
    jobId: Int,
    onBack: () -> Unit,
    onPrint: () -> Unit,
    viewModel: EditJobCardViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val saveState by viewModel.saveState.collectAsState()

    LaunchedEffect(jobId) {
        viewModel.loadJobCard(jobId)
    }

    LaunchedEffect(saveState) {
        if (saveState == true) {
            // Optional: Show snackbar
            viewModel.saveState.value = null
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Job Card #$jobId") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onPrint) {
                        Icon(Icons.Default.Print, contentDescription = "Print")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            when (val state = uiState) {
                is EditJobCardUiState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is EditJobCardUiState.Error -> {
                    Text(state.message, color = MaterialTheme.colorScheme.error, modifier = Modifier.align(Alignment.Center))
                }
                is EditJobCardUiState.Success -> {
                    EditJobCardForm(state.data, viewModel)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditJobCardForm(
    data: com.example.models.JobCardEditDataSlimResponse,
    viewModel: EditJobCardViewModel
) {
    val selectedCustomerId by viewModel.selectedCustomerId.collectAsState()
    val selectedVehicleId by viewModel.selectedVehicleId.collectAsState()
    val selectedMechanicIds by viewModel.selectedMechanicIds.collectAsState()
    val selectedStatus by viewModel.selectedStatus.collectAsState()
    val problemItems by viewModel.problemItems.collectAsState()
    val notes by viewModel.notes.collectAsState()
    val vehicleOdometer by viewModel.vehicleOdometer.collectAsState()

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            var expandedCustomer by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = expandedCustomer,
                onExpandedChange = { expandedCustomer = !expandedCustomer }
            ) {
                val selectedCustomer = data.lookups.customers?.find { it.id == selectedCustomerId }
                OutlinedTextField(
                    value = selectedCustomer?.name ?: "Select Customer",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Customer") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCustomer) },
                    modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = expandedCustomer,
                    onDismissRequest = { expandedCustomer = false }
                ) {
                    data.lookups.customers?.forEach { customer ->
                        DropdownMenuItem(
                            text = { Text("${customer.name} - ${customer.phone ?: ""}") },
                            onClick = {
                                customer.id?.let {
                                    viewModel.onCustomerChanged(it)
                                }
                                expandedCustomer = false
                            }
                        )
                    }
                }
            }
        }

        item {
            var expandedVehicle by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = expandedVehicle,
                onExpandedChange = { expandedVehicle = !expandedVehicle }
            ) {
                val selectedVehicle = data.lookups.selectedCustomerVehicles?.find { it.id == selectedVehicleId }
                OutlinedTextField(
                    value = selectedVehicle?.let { "${it.numberPlate} (${it.make} ${it.model})" } ?: "Select Vehicle",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Vehicle") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedVehicle) },
                    modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = expandedVehicle,
                    onDismissRequest = { expandedVehicle = false }
                ) {
                    data.lookups.selectedCustomerVehicles?.forEach { vehicle ->
                        DropdownMenuItem(
                            text = { Text("${vehicle.numberPlate} - ${vehicle.make} ${vehicle.model}") },
                            onClick = {
                                viewModel.selectedVehicleId.value = vehicle.id
                                expandedVehicle = false
                            }
                        )
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = vehicleOdometer,
                onValueChange = { viewModel.vehicleOdometer.value = it },
                label = { Text("Odometer") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
            )
        }

        item {
            var expandedStatus by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = expandedStatus,
                onExpandedChange = { expandedStatus = !expandedStatus }
            ) {
                OutlinedTextField(
                    value = selectedStatus.replaceFirstChar { it.uppercase() },
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Status") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedStatus) },
                    modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = expandedStatus,
                    onDismissRequest = { expandedStatus = false }
                ) {
                    data.lookups.statuses?.forEach { status ->
                        DropdownMenuItem(
                            text = { Text(status.replaceFirstChar { it.uppercase() }) },
                            onClick = {
                                viewModel.selectedStatus.value = status
                                expandedStatus = false
                            }
                        )
                    }
                }
            }
        }

        item {
            // Mechanic Multiple
            var expandedMechanic by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = expandedMechanic,
                onExpandedChange = { expandedMechanic = !expandedMechanic }
            ) {
                OutlinedTextField(
                    value = if (selectedMechanicIds.isEmpty()) "Select Mechanics" else "${selectedMechanicIds.size} Selected",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Mechanics (Multiple)") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedMechanic) },
                    modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = expandedMechanic,
                    onDismissRequest = { expandedMechanic = false }
                ) {
                    data.lookups.mechanics?.forEach { mechanic ->
                        if (mechanic.id != null) {
                            val isSelected = selectedMechanicIds.contains(mechanic.id)
                            DropdownMenuItem(
                                text = { 
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Checkbox(checked = isSelected, onCheckedChange = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("${mechanic.name} - ${mechanic.phone ?: ""}")
                                    }
                                },
                                onClick = {
                                    val current = selectedMechanicIds.toMutableSet()
                                    if (isSelected) current.remove(mechanic.id) else current.add(mechanic.id)
                                    viewModel.selectedMechanicIds.value = current
                                }
                            )
                        }
                    }
                }
            }
        }
        
        item {
            Text("PROBLEM ITEMS", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(8.dp))
        }

        itemsIndexed(problemItems) { index, item ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = item.name ?: "",
                    onValueChange = { newName ->
                        val newList = problemItems.toMutableList()
                        newList[index] = item.copy(name = newName)
                        viewModel.problemItems.value = newList
                    },
                    modifier = Modifier.weight(1f),
                    label = { Text("Problem Name") }
                )
                OutlinedTextField(
                    value = item.quantity.toString(),
                    onValueChange = { newVal ->
                        val qty = newVal.toIntOrNull() ?: 1
                        val newList = problemItems.toMutableList()
                        newList[index] = item.copy(quantity = qty)
                        viewModel.problemItems.value = newList
                    },
                    modifier = Modifier.width(80.dp),
                    label = { Text("Qty") },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                )
                IconButton(onClick = {
                    val newList = problemItems.toMutableList()
                    newList.removeAt(index)
                    viewModel.problemItems.value = newList
                }) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                }
            }
        }

        item {
            Button(
                onClick = {
                    viewModel.problemItems.value = problemItems + ProblemItem(name = "", quantity = 1)
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Text("Add Problem Item")
            }
        }

        item {
            OutlinedTextField(
                value = notes,
                onValueChange = { viewModel.notes.value = it },
                label = { Text("Notes") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )
        }

        item {
            Button(
                onClick = { viewModel.saveChanges() },
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text("Save Changes")
            }
        }
    }
}
