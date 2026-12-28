package com.example.urpoapp.ui.screens.login

import com.example.urpoapp.data.remote.response.Employee

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val isRestoringSession: Boolean = true,
    val errorMessage: String? = null,
    val employee: Employee? = null
)