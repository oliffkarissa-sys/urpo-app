package com.example.urpoapp.data.remote.response

data class RepairWork(
    val repairId: Int,
    val employeeId: Int,
    val employeeName: String,
    val startedAt: String?,
    val finishedAt: String?,
    val workDescription: String?,
    val repairResult: String?,
    val finalStatusName: String?
)