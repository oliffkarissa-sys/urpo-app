package com.example.urpoapp.ui.screens.equipment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.urpoapp.data.repository.ApiResult
import com.example.urpoapp.data.repository.EquipmentRepository
import com.example.urpoapp.data.repository.EquipmentResult
import com.example.urpoapp.data.repository.ReferenceRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class EquipmentViewModel : ViewModel() {

    private val repository = EquipmentRepository()

    private val referenceRepository = ReferenceRepository()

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

        val state = _uiState.value

        val search = state.search
            .trim()
            .ifBlank { null }

        val typeId = state.selectedTypeId
        val statusId = state.selectedStatusId

        _uiState.update {
            it.copy(
                isLoading = true,
                errorMessage = null
            )
        }

        searchJob = viewModelScope.launch {

            delay(searchDelay)

            val result = repository.getEquipment(
                search = search,
                typeId = typeId,
                statusId = statusId
            )

            coroutineContext.ensureActive()

            when (result) {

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
                            equipment = null,
                            isLoading = false,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun loadReferences() {

        if (
            _uiState.value.referencesLoaded ||
            _uiState.value.isLoadingReferences
        ) {
            return
        }

        _uiState.update {
            it.copy(
                isLoadingReferences = true,
                referenceError = null
            )
        }

        viewModelScope.launch {

            val types = when (
                val result =
                    referenceRepository.getEquipmentTypes()
            ) {

                is ApiResult.Success -> result.data

                is ApiResult.Error -> {

                    _uiState.update {
                        it.copy(
                            isLoadingReferences = false,
                            referenceError = result.message
                        )
                    }

                    return@launch
                }
            }

            val statuses = when (
                val result =
                    referenceRepository.getEquipmentStatuses()
            ) {

                is ApiResult.Success -> result.data

                is ApiResult.Error -> {

                    _uiState.update {
                        it.copy(
                            isLoadingReferences = false,
                            referenceError = result.message
                        )
                    }

                    return@launch
                }
            }

            _uiState.update {
                it.copy(
                    equipmentTypes = types,
                    equipmentStatuses = statuses,
                    isLoadingReferences = false,
                    referencesLoaded = true,
                    referenceError = null
                )
            }
        }
    }

    fun applyFilters(
        typeId: Int?,
        statusId: Int?
    ) {

        if (
            _uiState.value.selectedTypeId == typeId &&
            _uiState.value.selectedStatusId == statusId
        ) {
            return
        }

        _uiState.update {
            it.copy(
                selectedTypeId = typeId,
                selectedStatusId = statusId
            )
        }

        loadEquipment()
    }

    fun resetFilters() {

        applyFilters(
            typeId = null,
            statusId = null
        )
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