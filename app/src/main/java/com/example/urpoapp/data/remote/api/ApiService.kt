package com.example.urpoapp.data.remote.api

import com.example.urpoapp.data.remote.request.*
import com.example.urpoapp.data.remote.response.*
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @GET("health")
    suspend fun getHealth(): Response<ResponseBody>

    @POST("api/auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    // Справочники

    @GET("api/equipment-types")
    suspend fun getEquipmentTypes():
            Response<List<EquipmentType>>

    @GET("api/equipment-statuses")
    suspend fun getEquipmentStatuses():
            Response<List<EquipmentStatus>>

    // Оборудование

    @GET("api/equipment")
    suspend fun getEquipment(
        @Query("search") search: String? = null,
        @Query("typeId") typeId: Int? = null,
        @Query("statusId") statusId: Int? = null
    ): Response<List<Equipment>>

    @GET("api/equipment/{id}")
    suspend fun getEquipmentById(
        @Path("id") equipmentId: Int
    ): Response<Equipment>

    @GET("api/equipment/{id}/history")
    suspend fun getEquipmentHistory(
        @Path("id") equipmentId: Int
    ): Response<List<FaultResponse>>

    // Неисправности

    @POST("api/faults")
    suspend fun createFault(
        @Body request: CreateFaultRequest
    ): Response<Fault>

    @GET("api/faults/my")
    suspend fun getMyFaults():
            Response<List<FaultResponse>>

    @GET("api/faults/queue")
    suspend fun getFaultQueue():
            Response<List<FaultResponse>>

    @GET("api/faults/active")
    suspend fun getActiveFaults():
            Response<List<FaultResponse>>

    @GET("api/faults/{id}")
    suspend fun getFaultById(
        @Path("id") faultId: Int
    ): Response<FaultResponse>

    // Ремонты

    @POST("api/faults/{id}/accept")
    suspend fun acceptFault(
        @Path("id") faultId: Int
    ): Response<MessageResponse>

    @POST("api/faults/{id}/start")
    suspend fun startRepair(
        @Path("id") faultId: Int
    ): Response<MessageResponse>

    @POST("api/faults/{id}/work")
    suspend fun addWork(
        @Path("id") faultId: Int,
        @Body request: AddWorkRequest
    ): Response<MessageResponse>

    @POST("api/faults/{id}/complete")
    suspend fun completeRepair(
        @Path("id") faultId: Int,
        @Body request: CompleteRepairRequest
    ): Response<MessageResponse>

    @GET("api/faults/{id}/history")
    suspend fun getRepairHistory(
        @Path("id") faultId: Int
    ): Response<List<RepairHistoryResponse>>

    // Отчёты

    @GET("api/reports")
    suspend fun getReports():
            Response<List<FaultResponse>>

    @GET("api/reports/{id}")
    suspend fun getReportById(
        @Path("id") faultId: Int
    ): Response<RepairReportResponse>
}