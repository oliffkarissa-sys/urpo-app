package com.example.urpoapp.data.repository

import com.example.urpoapp.data.remote.RetrofitClient
import com.example.urpoapp.data.remote.request.CreateFaultRequest
import com.example.urpoapp.data.remote.request.AddWorkRequest
import com.example.urpoapp.data.remote.request.CompleteRepairRequest
import com.example.urpoapp.data.remote.response.Fault
import com.example.urpoapp.data.remote.response.FaultResponse
import com.example.urpoapp.data.remote.response.RepairHistoryResponse
import com.example.urpoapp.data.remote.response.MessageResponse

class FaultRepository {

    private val api = RetrofitClient.api

    suspend fun createFault(
        request: CreateFaultRequest
    ): ApiResult<Fault> {

        return safeApiCall {
            api.createFault(request)
        }
    }

    suspend fun getMyFaults(): ApiResult<List<FaultResponse>> {

        return safeApiCall {
            api.getMyFaults()
        }
    }

    suspend fun getFaultQueue(): ApiResult<List<FaultResponse>> {

        return safeApiCall {
            api.getFaultQueue()
        }
    }

    suspend fun getActiveFaults(): ApiResult<List<FaultResponse>> {

        return safeApiCall {
            api.getActiveFaults()
        }
    }

    suspend fun getFaultById(
        faultId: Int
    ): ApiResult<FaultResponse> {

        return safeApiCall {
            api.getFaultById(faultId)
        }
    }

    suspend fun acceptFault(
        faultId: Int
    ): ApiResult<MessageResponse> {

        return safeApiCall {
            api.acceptFault(faultId)
        }
    }

    suspend fun startRepair(
        faultId: Int
    ): ApiResult<MessageResponse> {

        return safeApiCall {
            api.startRepair(faultId)
        }
    }

    suspend fun addWork(
        faultId: Int,
        workDescription: String
    ): ApiResult<MessageResponse> {

        return safeApiCall {
            api.addWork(
                faultId = faultId,
                request = AddWorkRequest(
                    workDescription = workDescription
                )
            )
        }
    }

    suspend fun completeRepair(
        faultId: Int,
        repairResult: String,
        finalStatusId: Int
    ): ApiResult<MessageResponse> {

        return safeApiCall {
            api.completeRepair(
                faultId = faultId,
                request = CompleteRepairRequest(
                    repairResult = repairResult,
                    finalStatusId = finalStatusId
                )
            )
        }
    }

    suspend fun getRepairHistory(
        faultId: Int
    ): ApiResult<List<RepairHistoryResponse>> {

        return safeApiCall {
            api.getRepairHistory(faultId)
        }
    }
}