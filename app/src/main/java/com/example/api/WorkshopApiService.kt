package com.example.api

import com.example.models.*
import retrofit2.Response
import retrofit2.http.*

interface WorkshopApiService {

    @GET("health")
    suspend fun checkHealth(): Response<Unit>

    @GET("customers")
    suspend fun getCustomers(@Query("search") search: String? = null, @Query("limit") limit: Int = 20): Response<CustomerListResponse>

    @POST("customers")
    suspend fun createCustomer(@Body customer: Customer): Response<Customer>

    @GET("customers/{id}/vehicles")
    suspend fun getCustomerVehicles(@Path("id") customerId: Int): Response<VehicleListResponse>

    @GET("vehicles")
    suspend fun getVehicles(
        @Query("search") search: String? = null,
        @Query("customer_id") customerId: Int? = null,
        @Query("limit") limit: Int = 20
    ): Response<VehicleListResponse>

    @GET("mechanics")
    suspend fun getMechanics(): Response<MechanicListResponse>

    @GET("vehicles/find-by-plate/{plate}")
    suspend fun findVehicleByPlate(@Path("plate") plate: String): Response<Vehicle>

    @POST("vehicles")
    suspend fun createVehicle(@Body vehicle: Vehicle): Response<Vehicle>

    @GET("job-cards")
    suspend fun getJobCards(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null,
        @Query("limit") limit: Int = 20
    ): Response<JobCardListResponse>

    @GET("job-cards/{id}")
    suspend fun getJobCard(@Path("id") id: Int): Response<JobCardResponse>
    
    @GET("job-cards/{id}/edit-data-slim")
    suspend fun getJobCardEditDataSlim(
        @Path("id") id: Int,
        @Query("customer_id") customerId: Int? = null
    ): Response<JobCardEditDataSlimEnvelope>

    @PATCH("job-cards/{id}")
    suspend fun updateJobCard(
        @Path("id") id: Int,
        @Body payload: UpdateJobCardRequest
    ): Response<JobCardDetailEnvelope>

    @POST("job-cards")
    suspend fun createJobCard(@Body request: JobCardCreateRequest): Response<JobCardResponse>

    @GET("job-cards/{id}/print-payload")
    suspend fun getPrintPayload(@Path("id") id: Int): Response<PrintPayloadResponse>
}
