package com.example.urpoapp.ui.screens.equipment

import com.example.urpoapp.data.remote.response.Equipment

data class EquipmentDetailsUiState(
    val equipment: Equipment? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)