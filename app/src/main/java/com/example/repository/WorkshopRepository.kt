package com.example.repository

import com.example.api.ApiClient
import com.example.models.*
import retrofit2.Response

class WorkshopRepository {
    private val api get() = ApiClient.service

    suspend fun getVehicles() = try {
        val res = api.getVehicles()
        if (res.isSuccessful && res.body() != null) Response.success(res.body()!!.data)
        else Response.error(400, okhttp3.ResponseBody.create(null, "Error"))
    } catch (e: Exception) {
        Response.error(400, okhttp3.ResponseBody.create(null, e.message ?: "Unknown error"))
    }
    
    suspend fun findVehicleByPlate(plate: String): Result<Vehicle> {
        return try {
            val response = api.findVehicleByPlate(plate)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Not found or error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCustomers(): Result<List<Customer>> {
        return try {
            val res = api.getCustomers()
            if (res.isSuccessful && res.body() != null) {
                Result.success(res.body()!!.data)
            } else {
                Result.failure(Exception("Failed to load customers"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCustomerVehicles(customerId: Int): Result<List<Vehicle>> {
        return try {
            val res = api.getCustomerVehicles(customerId)
            if (res.isSuccessful && res.body() != null) {
                Result.success(res.body()!!.data)
            } else {
                Result.failure(Exception("Failed to load customer vehicles"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loadCustomer(customerId: Int): Result<Customer> {
        return try {
            // Note: The API doesn't list a GET /customers/{id} in the prompt, but we can search for it if needed.
            // Wait, we might need a list and then filter, or maybe there's a find endpoint.
            // But let's assume we can get customers list or perhaps we already have customer info.
            val res = api.getCustomers()
            if (res.isSuccessful) {
                val match = res.body()?.data?.find { it.id == customerId }
                if (match != null) Result.success(match)
                else Result.failure(Exception("Customer not found"))
            } else {
                Result.failure(Exception("Error fetching customers"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getMechanics(): Result<List<Mechanic>> {
        return try {
            val res = api.getMechanics()
            if (res.isSuccessful && res.body() != null) {
                Result.success(res.body()!!.data)
            } else {
                Result.failure(Exception("Failed to load mechanics"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getJobCardEditDataSlim(id: Int, customerId: Int? = null): Result<JobCardEditDataSlimResponse> {
        return try {
            val response = api.getJobCardEditDataSlim(id, customerId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception("Failed to get job card edit data: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateJobCard(id: Int, request: UpdateJobCardRequest): Result<JobCard> {
        return try {
            val res = api.updateJobCard(id, request)
            if (res.isSuccessful && res.body() != null) {
                Result.success(res.body()!!.data)
            } else {
                Result.failure(Exception("Failed to update job card: ${res.code()} - ${res.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createJobCard(request: JobCardCreateRequest): Result<JobCard> {
        return try {
            val res = api.createJobCard(request)
            if (res.isSuccessful && res.body() != null) {
                Result.success(res.body()!!.data)
            } else {
                Result.failure(Exception("Failed to create job card: ${res.errorBody()?.string()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getJobCards(search: String? = null, status: String? = null): Result<List<JobCard>> {
        return try {
            val res = api.getJobCards(search = search, status = status, limit = 50)
            if (res.isSuccessful && res.body() != null) {
                Result.success(res.body()!!.data)
            } else {
                Result.failure(Exception("Failed to load job cards"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getJobCard(id: Int): Result<JobCard> {
        return try {
            val res = api.getJobCard(id)
            if (res.isSuccessful && res.body() != null) {
                Result.success(res.body()!!.data)
            } else {
                Result.failure(Exception("Failed to load job card"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getPrintPayload(jobCardId: Int): Result<PrintPayloadResponse> {
        return try {
            val res = api.getPrintPayload(jobCardId)
            if (res.isSuccessful && res.body() != null) {
                Result.success(res.body()!!)
            } else {
                Result.failure(Exception("Failed to load print payload"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
