package com.example.urpoapp.data.repository

import com.example.urpoapp.data.remote.RetrofitClient
import com.example.urpoapp.data.remote.response.EquipmentStatus
import com.example.urpoapp.data.remote.response.EquipmentType

class ReferenceRepository {

    private val api = RetrofitClient.api

    suspend fun getEquipmentTypes():
            ApiResult<List<EquipmentType>> {

        return safeApiCall {
            api.getEquipmentTypes()
        }
    }

    suspend fun getEquipmentStatuses():
            ApiResult<List<EquipmentStatus>> {

        return safeApiCall {
            api.getEquipmentStatuses()
        }
    }
}