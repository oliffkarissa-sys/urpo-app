package com.example.urpoapp.ui.screens.equipment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.urpoapp.data.repository.EquipmentRepository
import com.example.urpoapp.data.repository.EquipmentResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class EquipmentViewModel : ViewModel() {

    private val repository = EquipmentRepository()

    private val _uiState =
        MutableStateFlow(EquipmentUiState())

    val uiState = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadEquipment()
    }

    fun onSearchChange(value: String) {

        _uiState.update {
            it.copy(search = value)
        }

        loadEquipment(searchDelay = 350)
    }

    fun loadEquipment(searchDelay: Long = 0) {

        searchJob?.cancel()

        val search = _uiState.value.search
            .trim()
            .ifBlank { null }

        _uiState.update {
            it.copy(
                isLoading = true,
                errorMessage = null
            )
        }

        searchJob = viewModelScope.launch {

            delay(searchDelay)

            when (
                val result = repository.getEquipment(
                    search = search
                )
            ) {
                is EquipmentResult.Success -> {

                    _uiState.update {
                        it.copy(
                            equipment = result.data,
                            isLoading = false
                        )
                    }
                }

                is EquipmentResult.Error -> {

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun onErrorShown(message: String) {

        _uiState.update {
            if (it.errorMessage == message) {
                it.copy(errorMessage = null)
            } else {
                it
            }
        }
    }
}