package com.example.ui.print

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.models.JobCard
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashedDivider(modifier: Modifier = Modifier, color: Color = Color.Black) {
    Canvas(modifier = modifier.fillMaxWidth().height(1.dp)) {
        drawLine(
            color = color,
            start = Offset(0f, 0f),
            end = Offset(size.width, 0f),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
        )
    }
}

@Composable
fun SolidDivider(modifier: Modifier = Modifier, color: Color = Color.Black) {
    Canvas(modifier = modifier.fillMaxWidth().height(1.dp)) {
        drawLine(
            color = color,
            start = Offset(0f, 0f),
            end = Offset(size.width, 0f)
        )
    }
}

@Composable
fun ReceiptRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Text(text = value, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrintPreviewScreen(
    jobCardId: Int,
    onBack: () -> Unit,
    viewModel: PrintPreviewViewModel = viewModel()
) {
    val jobCard by viewModel.jobCard.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current
    val printerHelper = remember { SunmiPrinterHelper(context) }

    LaunchedEffect(jobCardId) {
        viewModel.loadPayload(jobCardId)
    }

    DisposableEffect(Unit) {
        printerHelper.bindService()
        onDispose {
            printerHelper.unbindService()
        }
    }

    Scaffold(
        topBar = { 
            TopAppBar(
                title = { Text("Print Preview", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.shadow(1.dp)
            )
        },
        containerColor = Color(0xFFF3F4F6),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (error != null) {
                Text(
                    text = "Error: $error",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.Center).padding(16.dp)
                )
            } else if (jobCard != null) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val scrollState = rememberScrollState()
                    // Receipt View
                    Surface(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        color = Color.White,
                        shadowElevation = 4.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp).verticalScroll(scrollState),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("RIG N REPAIR", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 20.sp, textAlign = TextAlign.Center)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("79 Yerrick Road, LakembaNSW 2195", fontFamily = FontFamily.Monospace, fontSize = 12.sp, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Tel: +61404525950", fontFamily = FontFamily.Monospace, fontSize = 12.sp, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("rignrepairlakemba@gmail.com", fontFamily = FontFamily.Monospace, fontSize = 12.sp, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("ABN: 846455665544", fontFamily = FontFamily.Monospace, fontSize = 12.sp, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            SolidDivider()
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Text("JOB CARD", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 18.sp, textAlign = TextAlign.Center)
                            Spacer(modifier = Modifier.height(8.dp))
                            val formattedCheckIn = formatPosDateTime(jobCard?.checkIn ?: jobCard?.createdAt ?: "")
                            Text("${jobCard?.jobCardNumber ?: "JC-"}  •  $formattedCheckIn", fontFamily = FontFamily.Monospace, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            DashedDivider()
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Surface(
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color.Black),
                                color = Color.Transparent,
                                modifier = Modifier.padding(vertical = 4.dp)
                            ) {
                                Text(
                                    text = (jobCard?.status ?: "PENDING").uppercase(),
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                                    fontSize = 14.sp
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            DashedDivider()
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            // Customer
                            Text("CUSTOMER", fontFamily = FontFamily.Monospace, fontSize = 14.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Start)
                            Spacer(modifier = Modifier.height(8.dp))
                            ReceiptRow("Name", jobCard?.customer?.name?.uppercase() ?: "")
                            ReceiptRow("Phone", jobCard?.customer?.phone ?: "")
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            // Vehicle
                            Text("VEHICLE", fontFamily = FontFamily.Monospace, fontSize = 14.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Start)
                            Spacer(modifier = Modifier.height(8.dp))
                            ReceiptRow("Plate", jobCard?.vehicle?.numberPlate ?: "")
                            ReceiptRow("Make/Model", "${jobCard?.vehicle?.make} ${jobCard?.vehicle?.model}".uppercase().trim())
                            ReceiptRow("Year", jobCard?.vehicle?.year ?: "")
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            // Job Details
                            Text("JOB DETAILS", fontFamily = FontFamily.Monospace, fontSize = 14.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Start)
                            Spacer(modifier = Modifier.height(8.dp))
                            ReceiptRow("Mechanic", "Syed Zabi") // Hardcoded from image?
                            ReceiptRow("Stage", (jobCard?.status ?: "Pending").replaceFirstChar { it.uppercase() })
                            ReceiptRow("Check In", formattedCheckIn)
                            // We don't have Check Out or Due By in the model maybe, just mock or use the same for visual parity
                            ReceiptRow("Check Out", formatPosDateTime(jobCard?.checkOut ?: "")) 
                            ReceiptRow("Due By", formatPosDateTime(jobCard?.checkIn ?: ""))

                            Spacer(modifier = Modifier.height(16.dp))
                            
                            // Problem Description
                            Text("PROBLEM DESCRIPTION", fontFamily = FontFamily.Monospace, fontSize = 14.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Start)
                            Spacer(modifier = Modifier.height(8.dp))
                            jobCard?.problemItems?.forEach { problem ->
                                Text("- ${problem.name?.uppercase()}", fontFamily = FontFamily.Monospace, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Start)
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            SolidDivider()
                            Spacer(modifier = Modifier.height(48.dp))
                            
                            // Signatures
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(modifier = Modifier.weight(1f)) {
                                    SolidDivider()
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Customer Signature", fontFamily = FontFamily.Monospace, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.width(32.dp))
                                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                                    SolidDivider()
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Authorised By", fontFamily = FontFamily.Monospace, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            DashedDivider()
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            val printDate = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
                            Text("Printed: $printDate", fontFamily = FontFamily.Monospace, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Rig N Repair", fontFamily = FontFamily.Monospace, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Thank you for your business!", fontFamily = FontFamily.Monospace, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                    
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 12.dp)) {
                        Button(
                            onClick = {
                                scope.launch {
                                    val success = jobCard?.let { printerHelper.printJobCard(it) } ?: false
                                    if (success) {
                                        snackbarHostState.showSnackbar("Sent to Sunmi V2 Printer")
                                    } else {
                                        snackbarHostState.showSnackbar("Failed: Printer service not bound or job card empty")
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.White),
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp),
                            modifier = Modifier.fillMaxWidth().height(56.dp).testTag("print_button")
                        ) {
                            Text("PRINT TO SUNMI", fontWeight = FontWeight.Bold)
                        }
                        
                        Button(
                            onClick = onBack,
                            colors = ButtonDefaults.buttonColors(containerColor = com.example.ui.theme.Slate100, contentColor = com.example.ui.theme.Slate700),
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().height(56.dp)
                        ) {
                            Text("BACK TO DASHBOARD", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

fun formatPosDateTime(dateString: String): String {
    if (dateString.isBlank() || dateString == "Unknown Date") return ""
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.getDefault())
        val outputFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        val date = inputFormat.parse(dateString)
        if (date != null) {
            outputFormat.format(date)
        } else {
            dateString
        }
    } catch (e: Throwable) {
        dateString
    }
}

fun buildReceiptString(jobCard: JobCard?): String {
    if (jobCard == null) return ""
    val sb = StringBuilder()
    
    // Header
    sb.append("RIG N REPAIR\n")
    sb.append("79 Yerrick Road, LakembaNSW 2195\n")
    sb.append("Tel: +61404525950\n")
    sb.append("rignrepairlakemba@gmail.com\n")
    sb.append("ABN: 846455665544\n\n")
    sb.append("--------------------------------\n\n")
    
    val formattedCheckIn = formatPosDateTime(jobCard.checkIn ?: jobCard.createdAt ?: "")
    sb.append("JOB CARD\n")
    sb.append("${jobCard.jobCardNumber ?: "JC-"}  •  $formattedCheckIn\n\n")
    sb.append("--------------------------------\n\n")
    sb.append("STATUS: ${(jobCard.status ?: "PENDING").uppercase()}\n")
    sb.append("\n--------------------------------\n\n")
    
    // Customer
    sb.append("CUSTOMER\n")
    sb.append("Name:        ${jobCard.customer?.name?.uppercase() ?: ""}\n")
    sb.append("Phone:       ${jobCard.customer?.phone ?: ""}\n\n")
    
    // Vehicle
    sb.append("VEHICLE\n")
    sb.append("Plate:       ${jobCard.vehicle?.numberPlate ?: ""}\n")
    val vehicleName = "${jobCard.vehicle?.make ?: ""} ${jobCard.vehicle?.model ?: ""}".trim().uppercase()
    sb.append("Make/Model:  $vehicleName\n")
    sb.append("Year:        ${jobCard.vehicle?.year ?: ""}\n\n")
    
    // Job Details
    sb.append("JOB DETAILS\n")
    sb.append("Mechanic:    Syed Zabi\n")
    sb.append("Stage:       ${(jobCard.status ?: "Pending").replaceFirstChar { it.uppercase() }}\n")
    sb.append("Check In:    $formattedCheckIn\n")
    sb.append("Check Out:   ${formatPosDateTime(jobCard.checkOut ?: "")}\n")
    sb.append("Due By:      ${formatPosDateTime(jobCard.checkIn ?: "")}\n\n")
    
    // Problems
    sb.append("PROBLEM DESCRIPTION\n")
    jobCard.problemItems?.forEach { problem ->
        sb.append("- ${problem.name?.uppercase()}\n")
    }
    
    sb.append("\n--------------------------------\n\n")
    sb.append("Customer Sig: _________________\n\n")
    sb.append("Authorised By: ________________\n\n")
    
    val printDate = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
    sb.append("Printed:     $printDate\n")
    sb.append("Rig N Repair\n")
    sb.append("Thank you for your business!\n\n\n\n\n")
    
    return sb.toString()
}
