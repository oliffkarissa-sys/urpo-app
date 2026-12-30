package com.example.urpoapp.data.remote.response

data class RepairHistoryResponse(
    val repairId: Int,
    val faultId: Int,
    val statusId: Int,
    val statusName: String,
    val employeeId: Int,
    val employeeName: String,
    val startedAt: String?,
    val finishedAt: String?,
    val workDescription: String?,
    val repairResult: String?,
    val finalStatusId: Int?,
    val finalStatusName: String?
)