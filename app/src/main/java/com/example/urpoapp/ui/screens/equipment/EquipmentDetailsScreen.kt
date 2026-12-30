package com.example.urpoapp.ui.screens.equipment

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.urpoapp.data.remote.response.Equipment
import com.example.urpoapp.ui.components.EquipmentStatusBadge

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EquipmentDetailsScreen(
    equipmentId: Int,
    onBack: () -> Unit,
    viewModel: EquipmentDetailsViewModel = viewModel()
) {

    val state by viewModel.uiState
        .collectAsStateWithLifecycle()

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    LaunchedEffect(equipmentId) {
        viewModel.loadEquipment(equipmentId)
    }

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(

        topBar = {
            TopAppBar(
                title = {
                    Text("Об оборудовании")
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector =
                                Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад"
                        )
                    }
                }
            )
        },

        snackbarHost = {
            SnackbarHost(snackbarHostState)
        }

    ) { innerPadding ->

        val equipment = state.equipment

        when {

            state.isLoading -> {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            equipment == null -> {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text("Не удалось загрузить информацию")

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            viewModel.loadEquipment(equipmentId)
                        },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Повторить")
                    }
                }
            }

            else -> {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(16.dp)
                ) {

                    EquipmentInformationCard(
                        equipment = equipment
                    )
                }
            }
        }
    }
}

@Composable
private fun EquipmentInformationCard(
    equipment: Equipment
) {

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp)
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = equipment.name,
                style = MaterialTheme.typography.headlineSmall
            )

            EquipmentStatusBadge(
                statusId = equipment.statusId,
                statusName = equipment.statusName
            )

            HorizontalDivider()

            EquipmentInformationField(
                label = "Серийный номер",
                value = equipment.serialNumber
            )

            EquipmentInformationField(
                label = "Тип оборудования",
                value = equipment.typeName
            )

            EquipmentInformationField(
                label = "Описание",
                value = equipment.description
                    ?.takeIf { it.isNotBlank() }
                    ?: "Описание отсутствует"
            )
        }
    }
}

@Composable
private fun EquipmentInformationField(
    label: String,
    value: String
) {

    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {

        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}