package com.example.urpoapp.data.repository

import com.example.urpoapp.data.remote.RetrofitClient
import com.example.urpoapp.data.remote.response.FaultResponse
import com.example.urpoapp.data.remote.response.RepairReportResponse

class ReportRepository {

    private val api = RetrofitClient.api

    suspend fun getReports(): ApiResult<List<FaultResponse>> {

        return safeApiCall {
            api.getReports()
        }
    }

    suspend fun getReportById(
        faultId: Int
    ): ApiResult<RepairReportResponse> {

        return safeApiCall {
            api.getReportById(faultId)
        }
    }
}