package com.example.urpoapp.data.remote.response

data class Fault(
    val faultId: Int,
    val equipmentId: Int,
    val categoryId: Int,
    val initiatorId: Int,
    val description: String,
    val detectedAt: String
)