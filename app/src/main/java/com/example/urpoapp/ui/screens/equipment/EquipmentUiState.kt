package com.example.urpoapp.ui.screens.equipment

import com.example.urpoapp.data.remote.response.Equipment

data class EquipmentUiState(
    val search: String = "",
    val equipment: List<Equipment>? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)