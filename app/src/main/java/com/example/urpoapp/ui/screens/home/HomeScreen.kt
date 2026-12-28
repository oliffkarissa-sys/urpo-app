package com.example.urpoapp.ui.screens.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.urpoapp.ui.screens.login.LoginViewModel

@Composable
fun HomeScreen(
    viewModel: LoginViewModel,
    onEquipmentClick: () -> Unit
) {

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val employee = state.employee ?: return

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
        snackbarHost = {
            SnackbarHost(snackbarHostState)
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),

            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = employee.positionName,
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = listOfNotNull(
                    employee.lastName,
                    employee.firstName,
                    employee.middleName
                ).joinToString(" ")
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onEquipmentClick,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Оборудование")
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = viewModel::logout,
                enabled = !state.isLoading,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Выйти")
            }
        }
    }
}