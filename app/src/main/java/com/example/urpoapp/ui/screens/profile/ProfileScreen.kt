package com.example.urpoapp.ui.screens.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.urpoapp.data.remote.response.Employee

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    employee: Employee,
    isLoading: Boolean,
    onLogout: () -> Unit
) {

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Профиль")
                }
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            OutlinedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            ) {

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(16.dp)
                ) {

                    Text(
                        text = listOfNotNull(
                            employee.lastName,
                            employee.firstName,
                            employee.middleName
                        ).joinToString(" "),
                        style = MaterialTheme.typography.headlineSmall
                    )

                    HorizontalDivider()

                    ProfileField(
                        label = "Должность",
                        value = employee.positionName
                    )

                    ProfileField(
                        label = "Электронная почта",
                        value = employee.email
                    )
                }
            }

            Button(
                onClick = onLogout,
                enabled = !isLoading,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text("Выйти из аккаунта")
            }
        }
    }
}

@Composable
private fun ProfileField(
    label: String,
    value: String
) {

    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {

        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}