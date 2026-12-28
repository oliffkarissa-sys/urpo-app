package com.example.urpoapp.ui.screens.equipment

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.urpoapp.data.remote.response.Equipment

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EquipmentScreen(
    onBack: () -> Unit,
    viewModel: EquipmentViewModel = viewModel()
) {

    val state by viewModel.uiState
        .collectAsStateWithLifecycle()

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    LaunchedEffect(state.errorMessage) {

        state.errorMessage?.let { message ->

            snackbarHostState.showSnackbar(message)

            viewModel.onErrorShown(message)
        }
    }

    Scaffold(

        topBar = {

            TopAppBar(
                title = {
                    Text("Оборудование")
                },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("Назад")
                    }
                }
            )
        },

        snackbarHost = {
            SnackbarHost(snackbarHostState)
        }

    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {

            OutlinedTextField(
                value = state.search,
                onValueChange = viewModel::onSearchChange,
                label = {
                    Text("Поиск оборудования")
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            val equipment = state.equipment

            when {

                state.isLoading && equipment == null -> {

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                equipment == null -> {

                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Не удалось загрузить оборудование")

                        Button(
                            onClick = {
                                viewModel.loadEquipment()
                            },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Повторить")
                        }
                    }
                }

                else -> {

                    if (state.isLoading) {

                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (equipment.isEmpty()) {

                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Оборудование не найдено")
                        }

                    } else {

                        LazyColumn(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement =
                                Arrangement.spacedBy(12.dp),
                            contentPadding =
                                PaddingValues(bottom = 16.dp)
                        ) {

                            items(
                                items = equipment,
                                key = { it.equipmentId }
                            ) { item ->

                                EquipmentCard(
                                    equipment = item
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EquipmentCard(
    equipment: Equipment
) {

    val statusColor = when (equipment.statusId) {

        2 -> MaterialTheme.colorScheme.error

        3 -> MaterialTheme.colorScheme.primary

        else -> MaterialTheme.colorScheme.onSurface
    }

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp)
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {

            Text(
                text = equipment.name,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = "Серийный номер: ${equipment.serialNumber}",
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = "Тип: ${equipment.typeName}",
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = "Статус: ${equipment.statusName}",
                color = statusColor,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}