package com.example.urpoapp.ui.screens.equipment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.urpoapp.data.repository.ApiResult
import com.example.urpoapp.data.repository.EquipmentRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class EquipmentDetailsViewModel : ViewModel() {

    private val repository = EquipmentRepository()

    private val _uiState = MutableStateFlow(
        EquipmentDetailsUiState()
    )

    val uiState = _uiState.asStateFlow()

    private var loadJob: Job? = null

    fun loadEquipment(equipmentId: Int) {

        loadJob?.cancel()

        loadJob = viewModelScope.launch {

            _uiState.value = EquipmentDetailsUiState(
                isLoading = true
            )

            when (
                val result = repository.getEquipmentById(
                    equipmentId
                )
            ) {

                is ApiResult.Success -> {
                    _uiState.value = EquipmentDetailsUiState(
                        equipment = result.data,
                        isLoading = false
                    )
                }

                is ApiResult.Error -> {
                    _uiState.value = EquipmentDetailsUiState(
                        isLoading = false,
                        errorMessage = result.message
                    )
                }
            }
        }
    }
}