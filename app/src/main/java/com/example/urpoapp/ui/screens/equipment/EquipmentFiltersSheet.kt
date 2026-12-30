package com.example.urpoapp.ui.screens.equipment

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EquipmentFiltersSheet(
    state: EquipmentUiState,
    onDismiss: () -> Unit,
    onApply: (Int?, Int?) -> Unit,
    onReset: () -> Unit,
    onRetry: () -> Unit
) {

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    var selectedTypeId by rememberSaveable {
        mutableStateOf(state.selectedTypeId)
    }

    var selectedStatusId by rememberSaveable {
        mutableStateOf(state.selectedStatusId)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,

        sheetState = sheetState,

        containerColor = MaterialTheme.colorScheme.surface,

        contentColor = MaterialTheme.colorScheme.onSurface,

        tonalElevation = 0.dp,

        shape = RoundedCornerShape(
            topStart = 20.dp,
            topEnd = 20.dp
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp),

            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = "Фильтры",
                style = MaterialTheme.typography.headlineSmall
            )

            when {

                state.isLoadingReferences ||
                        (!state.referencesLoaded &&
                                state.referenceError == null) -> {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),

                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                state.referenceError != null -> {

                    Text(
                        text = state.referenceError,
                        color = MaterialTheme.colorScheme.error
                    )

                    OutlinedButton(
                        onClick = onRetry,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Повторить")
                    }
                }

                else -> {

                    FilterDropdown(
                        label = "Тип оборудования",
                        allLabel = "Все типы",

                        options = state.equipmentTypes.map {
                            it.typeId to it.name
                        },

                        selectedId = selectedTypeId,

                        onSelected = {
                            selectedTypeId = it
                        }
                    )

                    FilterDropdown(
                        label = "Статус оборудования",
                        allLabel = "Все статусы",

                        options = state.equipmentStatuses.map {
                            it.statusId to it.name
                        },

                        selectedId = selectedStatusId,

                        onSelected = {
                            selectedStatusId = it
                        }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                OutlinedButton(
                    onClick = onReset,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Сбросить")
                }

                Button(
                    onClick = {
                        onApply(
                            selectedTypeId,
                            selectedStatusId
                        )
                    },

                    enabled = state.referencesLoaded,

                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Применить")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterDropdown(
    label: String,
    allLabel: String,
    options: List<Pair<Int, String>>,
    selectedId: Int?,
    onSelected: (Int?) -> Unit
) {

    var expanded by remember {
        mutableStateOf(false)
    }

    val selectedName = options
        .firstOrNull { it.first == selectedId }
        ?.second ?: allLabel

    ExposedDropdownMenuBox(
        expanded = expanded,

        onExpandedChange = {
            expanded = it
        }
    ) {

        OutlinedTextField(
            value = selectedName,

            onValueChange = {},

            readOnly = true,

            label = {
                Text(label)
            },

            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(
                    expanded = expanded
                )
            },

            modifier = Modifier
                .menuAnchor(
                    ExposedDropdownMenuAnchorType.PrimaryNotEditable
                )
                .fillMaxWidth()
        )

        ExposedDropdownMenu(
            expanded = expanded,

            onDismissRequest = {
                expanded = false
            },

            containerColor = MaterialTheme.colorScheme.surface,

            tonalElevation = 0.dp,

            shape = RoundedCornerShape(8.dp)
        ) {

            DropdownMenuItem(
                text = {
                    Text(allLabel)
                },

                onClick = {
                    onSelected(null)
                    expanded = false
                }
            )

            options.forEach { option ->

                DropdownMenuItem(
                    text = {
                        Text(option.second)
                    },

                    onClick = {
                        onSelected(option.first)
                        expanded = false
                    }
                )
            }
        }
    }
}