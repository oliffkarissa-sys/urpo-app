package com.example.urpoapp.data.remote.response

data class Employee(
    val employeeId: Int,
    val lastName: String,
    val firstName: String,
    val middleName: String?,
    val email: String,
    val positionId: Int,
    val positionName: String
)