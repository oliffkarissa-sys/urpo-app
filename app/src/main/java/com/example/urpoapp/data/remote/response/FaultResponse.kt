package com.example.urpoapp.data.remote.response

data class FaultResponse(
    val faultId: Int,
    val equipmentId: Int,
    val equipmentName: String,
    val serialNumber: String,
    val categoryId: Int,
    val categoryName: String,
    val initiatorId: Int,
    val initiatorName: String,
    val description: String,
    val detectedAt: String,
    val statusId: Int,
    val statusName: String,
    val activeRepairId: Int?,
    val activeEmployeeId: Int?,
    val repairResult: String?,
    val finalStatusId: Int?,
    val finalStatusName: String?
)