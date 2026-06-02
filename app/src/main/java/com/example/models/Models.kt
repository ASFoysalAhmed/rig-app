package com.example.models

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class Customer(
    val id: Int? = null,
    val name: String? = null,
    val phone: String? = null,
    val email: String? = null,
    val address: String? = null
)

@JsonClass(generateAdapter = true)
data class Vehicle(
    val id: Int? = null,
    @Json(name = "customer_id") val customerId: Int? = null,
    @Json(name = "number_plate") val numberPlate: String? = null,
    val make: String? = null,
    val model: String? = null,
    val year: String? = null,
    val vin: String? = null,
    val odometer: Int? = null
)

@JsonClass(generateAdapter = true)
data class ProblemItem(
    val name: String? = null,
    val quantity: Int? = null
)

@JsonClass(generateAdapter = true)
data class JobCard(
    val id: Int? = null,
    @Json(name = "job_card_number") val jobCardNumber: String? = null,
    @Json(name = "customer_id") val customerId: Int? = null,
    @Json(name = "vehicle_id") val vehicleId: Int? = null,
    @Json(name = "problem_items") val problemItems: List<ProblemItem>? = null,
    val notes: String? = null,
    val status: String? = null,
    val customer: Customer? = null,
    val vehicle: Vehicle? = null,
    val mechanics: List<Mechanic>? = null,
    @Json(name = "mechanic_team") val mechanicTeam: List<Mechanic>? = null,
    @Json(name = "employee_id") val employeeId: Int? = null,
    @Json(name = "mechanic_ids") val mechanicIds: List<Int>? = null,
    @Json(name = "mechanic_id") val mechanicId: Int? = null,
    @Json(name = "stage_id") val stageId: Int? = null,
    @Json(name = "vehicle_odometer") val vehicleOdometer: Int? = null,
    @Json(name = "created_at") val createdAt: String? = null,
    @Json(name = "check_in") val checkIn: String? = null,
    @Json(name = "check_out") val checkOut: String? = null
)

@JsonClass(generateAdapter = true)
data class CustomerListResponse(
    val data: List<Customer>
)

@JsonClass(generateAdapter = true)
data class VehicleListResponse(
    val data: List<Vehicle>
)

@JsonClass(generateAdapter = true)
data class JobCardListResponse(
    val data: List<JobCard>
)

@JsonClass(generateAdapter = true)
data class JobCardResponse(
    val data: JobCard
)

@JsonClass(generateAdapter = true)
data class Mechanic(
    val id: Int? = null,
    val name: String? = null,
    val phone: String? = null
)

@JsonClass(generateAdapter = true)
data class MechanicListResponse(
    val data: List<Mechanic>
)

@JsonClass(generateAdapter = true)
data class JobCardEditLookups(
    val customers: List<Customer>? = null,
    val mechanics: List<Mechanic>? = null,
    @Json(name = "selected_customer_id") val selectedCustomerId: Int? = null,
    @Json(name = "selected_customer_vehicles") val selectedCustomerVehicles: List<Vehicle>? = null,
    val statuses: List<String>? = null,
    val stages: List<String>? = null // or whatever type stages is
)

@JsonClass(generateAdapter = true)
data class JobCardEditDataSlimResponse(
    @Json(name = "job_card") val jobCard: JobCard,
    val lookups: JobCardEditLookups
)

@JsonClass(generateAdapter = true)
data class JobCardEditDataSlimEnvelope(
    val data: JobCardEditDataSlimResponse
)

@JsonClass(generateAdapter = true)
data class UpdateJobCardRequest(
    @Json(name = "customer_id") val customerId: Int? = null,
    @Json(name = "vehicle_id") val vehicleId: Int? = null,
    @Json(name = "employee_id") val employeeId: Int? = null,
    @Json(name = "mechanic_ids") val mechanicIds: List<Int>? = null,
    @Json(name = "stage_id") val stageId: Int? = null,
    val status: String? = null,
    @Json(name = "check_in") val checkIn: String? = null,
    @Json(name = "check_out") val checkOut: String? = null,
    @Json(name = "problem_items") val problemItems: List<ProblemItem>? = null,
    val notes: String? = null,
    @Json(name = "vehicle_odometer") val vehicleOdometer: Int? = null
)

@JsonClass(generateAdapter = true)
data class JobCardDetailEnvelope(
    val data: JobCard
)

@JsonClass(generateAdapter = true)
data class ApiEnvelope<T>(
    val data: T
)

@JsonClass(generateAdapter = true)
data class JobCardCreateRequest(
    @Json(name = "customer_id") val customerId: Int? = null,
    @Json(name = "vehicle_id") val vehicleId: Int? = null,
    @Json(name = "mechanic_id") val mechanicId: Int? = null,
    @Json(name = "mechanic_team") val mechanicTeam: List<Int>? = null,
    @Json(name = "new_customer") val newCustomer: Customer? = null,
    @Json(name = "new_vehicle") val newVehicle: Vehicle? = null,
    @Json(name = "problem_items") val problemItems: List<ProblemItem>,
    val notes: String,
    val status: String = "pending",
    @Json(name = "check_out") val checkOut: String? = null,
    @Json(name = "check_in") val checkIn: String? = null
)

@JsonClass(generateAdapter = true)
data class PrintPayloadResponse(
    @Json(name = "print_template_hint") val printTemplateHint: String? = null,
    @Json(name = "print_lines") val printLines: List<String>? = null
)
