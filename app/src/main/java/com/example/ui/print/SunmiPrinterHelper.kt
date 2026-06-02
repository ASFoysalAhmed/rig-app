package com.example.ui.print

import android.content.Context
import android.util.Log
import com.sunmi.peripheral.printer.InnerPrinterException
import com.sunmi.peripheral.printer.InnerPrinterManager
import com.sunmi.peripheral.printer.InnerPrinterCallback
import com.sunmi.peripheral.printer.SunmiPrinterService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SunmiPrinterHelper(private val context: Context) {

    private var sunmiPrinterService: SunmiPrinterService? = null
    
    private val _isConnected = MutableStateFlow(false)
    val isConnected = _isConnected.asStateFlow()

    private val innerPrinterCallback = object : InnerPrinterCallback() {
        override fun onConnected(service: SunmiPrinterService) {
            sunmiPrinterService = service
            _isConnected.value = true
        }

        override fun onDisconnected() {
            sunmiPrinterService = null
            _isConnected.value = false
        }
    }

    fun bindService() {
        try {
            InnerPrinterManager.getInstance().bindService(context, innerPrinterCallback)
        } catch (e: Throwable) {
            e.printStackTrace()
        }
    }

    fun unbindService() {
        try {
            InnerPrinterManager.getInstance().unBindService(context, innerPrinterCallback)
        } catch (e: Throwable) {
            e.printStackTrace()
        }
    }

    fun printJobCard(jobCard: com.example.models.JobCard): Boolean {
        val service = sunmiPrinterService
        if (service == null) {
            Log.e("SunmiPrinterHelper", "Printer service not bound")
            return false
        }

        val dummyCallback = object : com.sunmi.peripheral.printer.InnerResultCallback() {
            override fun onRunResult(isSuccess: Boolean) {}
            override fun onReturnString(result: String?) {}
            override fun onRaiseException(code: Int, msg: String?) {}
            override fun onPrintResult(code: Int, msg: String?) {}
        }

        try {
            service.printerInit(dummyCallback)

            val boldOn = byteArrayOf(0x1B, 0x45, 0x01)
            val boldOff = byteArrayOf(0x1B, 0x45, 0x00)

            // Header - Centered
            service.setAlignment(1, dummyCallback) // 1 = Center
            service.sendRAWData(boldOn, dummyCallback)
            service.setFontSize(32f, dummyCallback)
            service.printText("RIG N REPAIR\n", dummyCallback)
            service.sendRAWData(boldOff, dummyCallback)
            
            service.setFontSize(24f, dummyCallback)
            service.printText("79 Yerrick Road, Lakemba NSW 2195\n", dummyCallback)
            service.printText("Tel: +61404525950\n", dummyCallback)
            service.printText("rignrepairlakemba@gmail.com\n", dummyCallback)
            service.printText("ABN: 846455665544\n", dummyCallback)
            service.printText("--------------------------------\n", dummyCallback)

            // Job Card Title - Centered
            service.setAlignment(1, dummyCallback)
            service.sendRAWData(boldOn, dummyCallback)
            service.printText("JOB CARD\n", dummyCallback)
            service.sendRAWData(boldOff, dummyCallback)

            // Job Card Details - Left Aligned
            service.setAlignment(0, dummyCallback) // 0 = Left
            val formattedCheckIn = formatPosDateTime(jobCard.checkIn ?: jobCard.createdAt ?: "")
            val printTime = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
            
            service.printText("Job No:     ${jobCard.jobCardNumber ?: "JC-"}\n", dummyCallback)
            service.printText("Status:     ${(jobCard.status ?: "PENDING").uppercase()}\n", dummyCallback)
            service.printText("Mechanic:   Syed Zabi\n", dummyCallback)
            service.printText("Check In:   $formattedCheckIn\n", dummyCallback)
            service.printText("Check Out:  ${formatPosDateTime(jobCard.checkOut ?: "")}\n", dummyCallback)
            service.printText("Due By:     ${formatPosDateTime(jobCard.checkIn ?: "")}\n", dummyCallback)
            service.printText("Print Time: $printTime\n", dummyCallback)
            service.printText("--------------------------------\n", dummyCallback)

            // Customer
            service.setAlignment(1, dummyCallback)
            service.sendRAWData(boldOn, dummyCallback)
            service.printText("CUSTOMER\n", dummyCallback)
            service.sendRAWData(boldOff, dummyCallback)

            service.setAlignment(0, dummyCallback)
            service.printText("Name: ${jobCard.customer?.name ?: "N/A"}\n", dummyCallback)
            if (!jobCard.customer?.phone.isNullOrBlank()) {
                service.printText("Tel:  ${jobCard.customer?.phone}\n", dummyCallback)
            }
            if (!jobCard.customer?.email.isNullOrBlank()) {
                service.printText("Mail: ${jobCard.customer?.email}\n", dummyCallback)
            }
            service.printText("--------------------------------\n", dummyCallback)

            // Vehicle
            service.setAlignment(1, dummyCallback)
            service.sendRAWData(boldOn, dummyCallback)
            service.printText("VEHICLE\n", dummyCallback)
            service.sendRAWData(boldOff, dummyCallback)

            service.setAlignment(0, dummyCallback)
            service.printText("Make:  ${jobCard.vehicle?.make ?: "N/A"}\n", dummyCallback)
            service.printText("Model: ${jobCard.vehicle?.model ?: "N/A"}\n", dummyCallback)
            service.printText("Year:  ${jobCard.vehicle?.year ?: "N/A"}\n", dummyCallback)
            service.printText("Rego:  ${jobCard.vehicle?.numberPlate ?: "N/A"}\n", dummyCallback)
            service.printText("VIN:   ${jobCard.vehicle?.vin ?: "N/A"}\n", dummyCallback)
            service.printText("--------------------------------\n", dummyCallback)

            // Issues
            service.setAlignment(1, dummyCallback)
            service.sendRAWData(boldOn, dummyCallback)
            service.printText("REPORTED ISSUES\n", dummyCallback)
            service.sendRAWData(boldOff, dummyCallback)

            service.setAlignment(0, dummyCallback)
            if (jobCard.problemItems.isNullOrEmpty()) {
                service.printText("None\n", dummyCallback)
            } else {
                jobCard.problemItems.forEach { problem ->
                    service.printText("- ${problem.name} (x${problem.quantity ?: 1})\n", dummyCallback)
                }
            }
            service.printText("--------------------------------\n", dummyCallback)

            // Notes
            if (!jobCard.notes.isNullOrBlank()) {
                service.setAlignment(1, dummyCallback)
                service.sendRAWData(boldOn, dummyCallback)
                service.printText("NOTES\n", dummyCallback)
                service.sendRAWData(boldOff, dummyCallback)

                service.setAlignment(0, dummyCallback)
                service.printText("${jobCard.notes}\n", dummyCallback)
                service.printText("--------------------------------\n", dummyCallback)
            }

            // Footer - Centered
            service.setAlignment(1, dummyCallback)
            service.sendRAWData(boldOn, dummyCallback)
            service.printText("\nThank you for your business!\n", dummyCallback)
            service.sendRAWData(boldOff, dummyCallback)
            service.lineWrap(3, dummyCallback)

            return true
        } catch (e: Exception) {
            e.printStackTrace()
            return false
        }
    }
}
