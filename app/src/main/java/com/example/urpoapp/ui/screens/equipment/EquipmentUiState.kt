package com.example.urpoapp.ui.screens.equipment

import com.example.urpoapp.data.remote.response.Equipment
import com.example.urpoapp.data.remote.response.EquipmentStatus
import com.example.urpoapp.data.remote.response.EquipmentType

data class EquipmentUiState(

    val search: String = "",

    val equipment: List<Equipment>? = null,

    val equipmentTypes: List<EquipmentType> = emptyList(),

    val equipmentStatuses: List<EquipmentStatus> = emptyList(),

    val selectedTypeId: Int? = null,

    val selectedStatusId: Int? = null,

    val isLoading: Boolean = true,

    val isLoadingReferences: Boolean = false,

    val referencesLoaded: Boolean = false,

    val referenceError: String? = null,

    val errorMessage: String? = null

) {

    val activeFilterCount: Int
        get() = listOfNotNull(
            selectedTypeId,
            selectedStatusId
        ).size
}