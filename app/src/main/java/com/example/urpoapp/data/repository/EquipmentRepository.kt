package com.example.urpoapp.data.repository

import com.example.urpoapp.data.remote.RetrofitClient
import com.example.urpoapp.data.remote.response.Equipment
import com.example.urpoapp.data.remote.response.FaultResponse

sealed interface EquipmentResult {

    data class Success(
        val data: List<Equipment>
    ) : EquipmentResult

    data class Error(
        val message: String
    ) : EquipmentResult
}

class EquipmentRepository {

    private val api = RetrofitClient.api

    suspend fun getEquipment(
        search: String? = null,
        typeId: Int? = null,
        statusId: Int? = null
    ): EquipmentResult {

        return when (
            val result = safeApiCall {
                api.getEquipment(
                    search = search,
                    typeId = typeId,
                    statusId = statusId
                )
            }
        ) {

            is ApiResult.Success ->
                EquipmentResult.Success(result.data)

            is ApiResult.Error ->
                EquipmentResult.Error(result.message)
        }
    }

    suspend fun getEquipmentById(
        equipmentId: Int
    ): ApiResult<Equipment> {

        return safeApiCall {
            api.getEquipmentById(equipmentId)
        }
    }

    suspend fun getEquipmentHistory(
        equipmentId: Int
    ): ApiResult<List<FaultResponse>> {

        return safeApiCall {
            api.getEquipmentHistory(equipmentId)
        }
    }
}