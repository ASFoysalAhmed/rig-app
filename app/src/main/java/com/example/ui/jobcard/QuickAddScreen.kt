package com.example.ui.jobcard

import android.Manifest
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.NumberPlateScanner
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import kotlinx.coroutines.launch

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun QuickAddScreen(
    onJobCardSubmitted: (Int) -> Unit,
    onOpenDrawer: () -> Unit,
    viewModel: QuickAddViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)
    
    var showCamera by remember { mutableStateOf(false) }
    var manualPlate by remember { mutableStateOf("") }
    
    LaunchedEffect(uiState) {
        if (uiState is QuickAddUiState.SubmitSuccess) {
            onJobCardSubmitted((uiState as QuickAddUiState.SubmitSuccess).jobCardId)
        }
    }

    if (showCamera && cameraPermissionState.status.isGranted) {
        Box(modifier = Modifier.fillMaxSize()) {
            NumberPlateScanner(
                onPlateDetected = { detectedPlate ->
                    showCamera = false
                    manualPlate = detectedPlate
                }
            )
            Button(
                onClick = { showCamera = false },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(32.dp)
            ) {
                Text("Cancel Scan")
            }
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.CameraAlt, contentDescription = null, tint = androidx.compose.ui.graphics.Color.White)
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Job Card", style = MaterialTheme.typography.titleMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(8.dp).background(com.example.ui.theme.Emerald500, androidx.compose.foundation.shape.CircleShape))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("API ONLINE", style = MaterialTheme.typography.labelSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = com.example.ui.theme.Slate500, letterSpacing = 1.sp)
                            }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier.shadow(1.dp)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (uiState is QuickAddUiState.Idle || uiState is QuickAddUiState.Error) {
                item {
                    Surface(
                        onClick = {
                            if (cameraPermissionState.status.isGranted) {
                                showCamera = true
                            } else {
                                cameraPermissionState.launchPermissionRequest()
                            }
                        },
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
                        border = androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth().testTag("scan_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primary,
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                                shadowElevation = 4.dp
                            ) {
                                Box(modifier = Modifier.padding(12.dp)) {
                                    Icon(Icons.Default.CameraAlt, contentDescription = "Scan", tint = androidx.compose.ui.graphics.Color.White, modifier = Modifier.size(28.dp))
                                }
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("ML KIT OCR", style = MaterialTheme.typography.labelSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = MaterialTheme.colorScheme.primary, letterSpacing = 1.25.sp)
                                Text("SCAN PLATE", style = MaterialTheme.typography.titleLarge, fontWeight = androidx.compose.ui.text.font.FontWeight.Black, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                        }
                    }
                }
                
                item {
                    Text("OR ENTER MANUALLY", style = MaterialTheme.typography.labelSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = com.example.ui.theme.Slate500, modifier = Modifier.padding(top = 8.dp, bottom = 4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = manualPlate,
                            onValueChange = { manualPlate = it.uppercase() },
                            placeholder = { Text("ABC1234") },
                            modifier = Modifier.weight(1f).testTag("plate_input"),
                            singleLine = true,
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = com.example.ui.theme.Slate200
                            )
                        )
                        Button(
                            onClick = { viewModel.searchPlate(manualPlate) },
                            modifier = Modifier.testTag("search_button").height(56.dp),
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Default.Search, contentDescription = "Search Plate")
                        }
                    }
                }
                if (uiState is QuickAddUiState.Error) {
                    item {
                        Text(
                            text = (uiState as QuickAddUiState.Error).message,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            if (uiState is QuickAddUiState.Loading) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }

            if (uiState is QuickAddUiState.FoundExisting) {
                val state = uiState as QuickAddUiState.FoundExisting
                item {
                    Surface(
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, com.example.ui.theme.Slate200),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column {
                                    Text("CURRENT VEHICLE", style = MaterialTheme.typography.labelSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = com.example.ui.theme.Slate400, letterSpacing = 1.sp)
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(state.vehicle.numberPlate ?: "Unknown", style = MaterialTheme.typography.titleLarge, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                                        Surface(color = com.example.ui.theme.Slate100, shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp)) {
                                            Text("${state.vehicle.make} ${state.vehicle.model}", style = MaterialTheme.typography.labelSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = com.example.ui.theme.Slate600, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                        }
                                    }
                                }
                            }
                            HorizontalDivider(color = com.example.ui.theme.Slate100)
                            
                            Column {
                                Text("CUSTOMER", style = MaterialTheme.typography.labelSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = com.example.ui.theme.Slate500, modifier = Modifier.padding(start = 4.dp, bottom = 4.dp))
                                Surface(color = com.example.ui.theme.Slate50, border = androidx.compose.foundation.BorderStroke(1.dp, com.example.ui.theme.Slate200), shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                    Text(state.customer.name ?: "Unknown", style = MaterialTheme.typography.bodyMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.Medium, modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp))
                                }
                            }
                            
                            JobCardForm(viewModel)
                        }
                    }
                }
            }

            if (uiState is QuickAddUiState.NeedsNew) {
                val state = uiState as QuickAddUiState.NeedsNew
                item {
                    Surface(
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, com.example.ui.theme.Slate200),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Column {
                                Text("NEW VEHICLE", style = MaterialTheme.typography.labelSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = com.example.ui.theme.Slate400, letterSpacing = 1.sp)
                                Text(state.plate, style = MaterialTheme.typography.titleLarge, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                            }
                            HorizontalDivider(color = com.example.ui.theme.Slate100)
                            
                            NewCustomerForm(viewModel)
                            NewVehicleForm(state.plate, viewModel)
                            JobCardForm(viewModel)
                        }
                    }
                }
            }
            
            if (uiState is QuickAddUiState.FoundExisting || uiState is QuickAddUiState.NeedsNew) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 32.dp)) {
                        Button(
                            onClick = { viewModel.reset() },
                            colors = ButtonDefaults.buttonColors(containerColor = com.example.ui.theme.Slate100, contentColor = com.example.ui.theme.Slate700),
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f).height(56.dp)
                        ) {
                            Text("CANCEL", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                        }
                        Button(
                            onClick = { viewModel.submitJobCard() },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = androidx.compose.ui.graphics.Color.White),
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp),
                            modifier = Modifier.weight(1.5f).height(56.dp).testTag("submit_job_card")
                        ) {
                            Text("SAVE & PRINT", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewCustomerForm(viewModel: QuickAddViewModel) {
    val customers by viewModel.customers.collectAsState()
    val selectedId by viewModel.selectedExistingCustomerId.collectAsState()
    var expanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("CUSTOMER DETAILS", style = MaterialTheme.typography.labelSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = com.example.ui.theme.Slate500, modifier = Modifier.padding(start = 4.dp))
        
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            val selectedCustomer = customers.find { it.id == selectedId }
            OutlinedTextField(
                value = selectedCustomer?.name ?: "Search existing or ignore to add new",
                onValueChange = {},
                readOnly = true,
                placeholder = { Text("Search Existing Customer") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                DropdownMenuItem(
                    text = { Text("-- Add New Customer --", color = MaterialTheme.colorScheme.primary) },
                    onClick = {
                        viewModel.onCustomerSelected(null)
                        expanded = false
                    }
                )
                customers.forEach { customer ->
                    DropdownMenuItem(
                        text = { Text("${customer.name} - ${customer.phone ?: ""}") },
                        onClick = {
                            viewModel.onCustomerSelected(customer.id)
                            expanded = false
                        }
                    )
                }
            }
        }

        if (selectedId == null) {
            OutlinedTextField(
                value = viewModel.newCustomerName.collectAsState().value,
                onValueChange = { viewModel.newCustomerName.value = it },
                placeholder = { Text("Name (Required)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = com.example.ui.theme.Slate200)
            )
            OutlinedTextField(
                value = viewModel.newCustomerPhone.collectAsState().value,
                onValueChange = { viewModel.newCustomerPhone.value = it },
                placeholder = { Text("Phone") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = com.example.ui.theme.Slate200)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewVehicleForm(plate: String, viewModel: QuickAddViewModel) {
    val customerVehicles by viewModel.customerVehicles.collectAsState()
    val selectedVehicleId by viewModel.selectedCustomerVehicleId.collectAsState()
    var expanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("VEHICLE DETAILS", style = MaterialTheme.typography.labelSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = com.example.ui.theme.Slate500, modifier = Modifier.padding(start = 4.dp, top = 8.dp))
        
        if (customerVehicles.isNotEmpty()) {
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                val selectedVehicle = customerVehicles.find { it.id == selectedVehicleId }
                OutlinedTextField(
                    value = selectedVehicle?.let { "${it.numberPlate} (${it.make} ${it.model})" } ?: "Select an existing vehicle or add new",
                    onValueChange = {},
                    readOnly = true,
                    placeholder = { Text("Search Existing Vehicle") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("-- Add New Vehicle --", color = MaterialTheme.colorScheme.primary) },
                        onClick = {
                            viewModel.selectedCustomerVehicleId.value = null
                            expanded = false
                        }
                    )
                    customerVehicles.forEach { vehicle ->
                        DropdownMenuItem(
                            text = { Text("${vehicle.numberPlate} - ${vehicle.make} ${vehicle.model}") },
                            onClick = {
                                viewModel.selectedCustomerVehicleId.value = vehicle.id
                                expanded = false
                            }
                        )
                    }
                }
            }
        }

        if (customerVehicles.isEmpty() || selectedVehicleId == null) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = viewModel.newVehicleMake.collectAsState().value,
                    onValueChange = { viewModel.newVehicleMake.value = it },
                    placeholder = { Text("Make") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = com.example.ui.theme.Slate200)
                )
                OutlinedTextField(
                    value = viewModel.newVehicleModel.collectAsState().value,
                    onValueChange = { viewModel.newVehicleModel.value = it },
                    placeholder = { Text("Model") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = com.example.ui.theme.Slate200)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = viewModel.newVehicleYear.collectAsState().value,
                    onValueChange = { viewModel.newVehicleYear.value = it },
                    placeholder = { Text("Year") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = com.example.ui.theme.Slate200)
                )
                OutlinedTextField(
                    value = viewModel.newVehicleOdometer.collectAsState().value,
                    onValueChange = { viewModel.newVehicleOdometer.value = it },
                    placeholder = { Text("Odometer (km)") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    singleLine = true,
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = com.example.ui.theme.Slate200)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobCardForm(viewModel: QuickAddViewModel) {
    val mechanics by viewModel.mechanics.collectAsState()
    val selectedMechanicId by viewModel.selectedMechanicId.collectAsState()
    val status by viewModel.status.collectAsState()
    
    var expandedMechanic by remember { mutableStateOf(false) }
    var expandedStatus by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            // Mechanic
            Column(modifier = Modifier.weight(1f)) {
                Text("PRIMARY MECHANIC", style = MaterialTheme.typography.labelSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = com.example.ui.theme.Slate500, modifier = Modifier.padding(start = 4.dp, bottom = 4.dp))
                ExposedDropdownMenuBox(
                    expanded = expandedMechanic,
                    onExpandedChange = { expandedMechanic = !expandedMechanic }
                ) {
                    OutlinedTextField(
                        value = mechanics.find { it.id == selectedMechanicId }?.name ?: "Select Mechanic",
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedMechanic) },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedMechanic,
                        onDismissRequest = { expandedMechanic = false }
                    ) {
                        mechanics.forEach { mechanic ->
                            DropdownMenuItem(
                                text = { Text("${mechanic.name} ${mechanic.phone?.let { "- $it" } ?: ""}") },
                                onClick = {
                                    viewModel.selectedMechanicId.value = mechanic.id
                                    expandedMechanic = false
                                }
                            )
                        }
                    }
                }
            }

            // Mechanic Team
            val selectedTeam by viewModel.selectedMechanicTeam.collectAsState()
            var expandedTeam by remember { mutableStateOf(false) }
            Column(modifier = Modifier.weight(1f)) {
                Text("MECHANIC TEAM (MULTIPLE)", style = MaterialTheme.typography.labelSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = com.example.ui.theme.Slate500, modifier = Modifier.padding(start = 4.dp, bottom = 4.dp))
                ExposedDropdownMenuBox(
                    expanded = expandedTeam,
                    onExpandedChange = { expandedTeam = !expandedTeam }
                ) {
                    OutlinedTextField(
                        value = if (selectedTeam.isEmpty()) "Select Additional Mechanics" else "${selectedTeam.size} Selected",
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedTeam) },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedTeam,
                        onDismissRequest = { expandedTeam = false }
                    ) {
                        mechanics.forEach { mechanic ->
                            if (mechanic.id != null) {
                                val isSelected = selectedTeam.contains(mechanic.id)
                                DropdownMenuItem(
                                    text = { 
                                        Row(
                                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            androidx.compose.material3.Checkbox(
                                                checked = isSelected,
                                                onCheckedChange = null
                                            )
                                            Text("${mechanic.name} ${mechanic.phone?.let { "- $it" } ?: ""}")
                                        }
                                    },
                                    onClick = {
                                        val newTeam = selectedTeam.toMutableSet()
                                        if (isSelected) {
                                            newTeam.remove(mechanic.id)
                                        } else {
                                            newTeam.add(mechanic.id)
                                        }
                                        viewModel.selectedMechanicTeam.value = newTeam
                                        // Don't close for multi-select
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
        
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            // Status
            Column(modifier = Modifier.weight(1f)) {
                Text("STATUS", style = MaterialTheme.typography.labelSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = com.example.ui.theme.Slate500, modifier = Modifier.padding(start = 4.dp, bottom = 4.dp))
                ExposedDropdownMenuBox(
                    expanded = expandedStatus,
                    onExpandedChange = { expandedStatus = !expandedStatus }
                ) {
                    OutlinedTextField(
                        value = status.uppercase(),
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedStatus) },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedStatus,
                        onDismissRequest = { expandedStatus = false }
                    ) {
                        val statuses = listOf("pending", "in-progress", "completed")
                        statuses.forEach { s ->
                            DropdownMenuItem(
                                text = { Text(s.uppercase()) },
                                onClick = {
                                    viewModel.status.value = s
                                    expandedStatus = false
                                }
                            )
                        }
                    }
                }
            }
        }
        
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(modifier = Modifier.weight(1f)) {
                Text("CHECK IN (YYYY-MM-DD)", style = MaterialTheme.typography.labelSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = com.example.ui.theme.Slate500, modifier = Modifier.padding(start = 4.dp, bottom = 4.dp))
                OutlinedTextField(
                    value = viewModel.checkIn.collectAsState().value,
                    onValueChange = { viewModel.checkIn.value = it },
                    placeholder = { Text("e.g. 2026-06-01") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("CHECK OUT (YYYY-MM-DD)", style = MaterialTheme.typography.labelSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = com.example.ui.theme.Slate500, modifier = Modifier.padding(start = 4.dp, bottom = 4.dp))
                OutlinedTextField(
                    value = viewModel.checkOut.collectAsState().value,
                    onValueChange = { viewModel.checkOut.value = it },
                    placeholder = { Text("e.g. 2026-06-01") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
                )
            }
        }
        
        Text("PROBLEMS / ITEMS", style = MaterialTheme.typography.labelSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = com.example.ui.theme.Slate500, modifier = Modifier.padding(start = 4.dp, top = 8.dp))
        val problems by viewModel.problemItems.collectAsState()
        
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            problems.forEach { item ->
                Surface(color = com.example.ui.theme.Slate50, border = androidx.compose.foundation.BorderStroke(1.dp, com.example.ui.theme.Slate100), shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(item.name ?: "Unknown", style = MaterialTheme.typography.bodyMedium)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Text("x${item.quantity}", style = MaterialTheme.typography.labelMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = com.example.ui.theme.Slate400, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
                            IconButton(onClick = { viewModel.removeProblem(item) }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Default.Delete, contentDescription = "Remove", tint = com.example.ui.theme.Slate400, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
            
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = viewModel.currentProblemInput.collectAsState().value,
                    onValueChange = { viewModel.currentProblemInput.value = it },
                    placeholder = { Text("Add new item...") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = com.example.ui.theme.Slate200, unfocusedContainerColor = com.example.ui.theme.Slate50)
                )
                Button(
                    onClick = { viewModel.addProblem() },
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = com.example.ui.theme.Slate100, contentColor = com.example.ui.theme.Slate500),
                    modifier = Modifier.height(56.dp)
                ) {
                    Text("ADD", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                }
            }
        }
        
        Text("NOTES", style = MaterialTheme.typography.labelSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = com.example.ui.theme.Slate500, modifier = Modifier.padding(start = 4.dp, top = 8.dp))
        OutlinedTextField(
            value = viewModel.notes.collectAsState().value,
            onValueChange = { viewModel.notes.value = it },
            placeholder = { Text("Optional notes...") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = com.example.ui.theme.Slate200)
        )
    }
}
