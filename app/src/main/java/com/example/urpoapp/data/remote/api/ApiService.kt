package com.example.urpoapp.data.remote.api

import com.example.urpoapp.data.remote.request.LoginRequest
import com.example.urpoapp.data.remote.response.LoginResponse
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import com.example.urpoapp.data.remote.response.Equipment
import retrofit2.http.Query

interface ApiService {

    @GET("health")
    suspend fun getHealth(): Response<ResponseBody>

    @POST("api/auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    @GET("api/equipment")
    suspend fun getEquipment(
        @Query("search") search: String? = null,
        @Query("typeId") typeId: Int? = null,
        @Query("statusId") statusId: Int? = null
    ): Response<List<Equipment>>
}