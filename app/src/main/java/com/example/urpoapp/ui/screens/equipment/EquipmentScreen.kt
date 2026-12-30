package com.example.urpoapp.ui.screens.equipment

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.urpoapp.R
import com.example.urpoapp.data.remote.response.Equipment
import com.example.urpoapp.ui.components.EquipmentStatusBadge

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EquipmentScreen(
    onEquipmentClick: (Int) -> Unit,
    viewModel: EquipmentViewModel = viewModel()
) {

    val state by viewModel.uiState
        .collectAsStateWithLifecycle()

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    var showFilters by rememberSaveable {
        mutableStateOf(false)
    }

    LaunchedEffect(state.errorMessage) {

        state.errorMessage?.let { message ->

            snackbarHostState.showSnackbar(message)

            viewModel.onErrorShown(message)
        }
    }

    LaunchedEffect(showFilters) {

        if (showFilters) {
            viewModel.loadReferences()
        }
    }

    if (showFilters) {

        EquipmentFiltersSheet(
            state = state,

            onDismiss = {
                showFilters = false
            },

            onApply = { typeId, statusId ->

                viewModel.applyFilters(
                    typeId = typeId,
                    statusId = statusId
                )

                showFilters = false
            },

            onReset = {

                viewModel.resetFilters()

                showFilters = false
            },

            onRetry = viewModel::loadReferences
        )
    }

    Scaffold(

        topBar = {

            TopAppBar(
                title = {
                    Text("Оборудование")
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

            Row(
                modifier = Modifier.fillMaxWidth(),

                verticalAlignment = Alignment.CenterVertically,

                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                OutlinedTextField(
                    value = state.search,

                    onValueChange = viewModel::onSearchChange,

                    label = {
                        Text("Поиск оборудования")
                    },

                    singleLine = true,

                    modifier = Modifier.weight(1f)
                )

                OutlinedIconButton(
                    onClick = {
                        showFilters = true
                    },

                    modifier = Modifier.size(52.dp),

                    shape = RoundedCornerShape(8.dp),

                    colors = IconButtonDefaults.outlinedIconButtonColors(

                        containerColor =
                            if (state.activeFilterCount > 0) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surface
                            },

                        contentColor =
                            if (state.activeFilterCount > 0) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                    )
                ) {

                    BadgedBox(
                        badge = {

                            if (state.activeFilterCount > 0) {

                                Badge {
                                    Text(
                                        state.activeFilterCount.toString()
                                    )
                                }
                            }
                        }
                    ) {

                        Icon(
                            painter = painterResource(
                                R.drawable.ic_filter_list
                            ),

                            contentDescription = "Фильтры"
                        )
                    }
                }
            }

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

                                key = {
                                    it.equipmentId
                                }
                            ) { item ->

                                EquipmentCard(
                                    equipment = item,

                                    onClick = {
                                        onEquipmentClick(
                                            item.equipmentId
                                        )
                                    }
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
    equipment: Equipment,
    onClick: () -> Unit
) {

    OutlinedCard(
        onClick = onClick,

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(8.dp)
    ) {

        Column(
            modifier = Modifier.padding(16.dp),

            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement = Arrangement.spacedBy(12.dp),

                verticalAlignment = Alignment.Top
            ) {

                Text(
                    text = equipment.name,

                    style = MaterialTheme.typography.titleMedium,

                    modifier = Modifier.weight(1f)
                )

                EquipmentStatusBadge(
                    statusId = equipment.statusId,
                    statusName = equipment.statusName
                )
            }

            Text(
                text = "Серийный номер: ${equipment.serialNumber}",

                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = "Тип: ${equipment.typeName}",

                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}