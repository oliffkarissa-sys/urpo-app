package com.example.urpoapp.data.remote.request

data class CreateFaultRequest(
    val equipmentId: Int,
    val categoryId: Int,
    val description: String,
    val detectedAt: String
)