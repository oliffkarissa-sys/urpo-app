package com.example.urpoapp.data.remote.response

data class Equipment(
    val equipmentId: Int,
    val serialNumber: String,
    val name: String,
    val typeId: Int,
    val typeName: String,
    val description: String?,
    val statusId: Int,
    val statusName: String
)