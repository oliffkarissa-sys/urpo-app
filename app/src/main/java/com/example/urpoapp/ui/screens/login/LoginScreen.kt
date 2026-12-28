package com.example.urpoapp.ui.screens.login

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.shape.RoundedCornerShape


@Composable
fun LoginScreen(
    viewModel: LoginViewModel = viewModel()
) {

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    LaunchedEffect(state.errorMessage) {

        val message = state.errorMessage

        if (message != null) {

            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )

            viewModel.onErrorShown(message)
        }
    }

    var passwordVisible by remember {
        mutableStateOf(false)
    }
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),

        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState
            )
        },

        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .imePadding()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {

                if (state.isRestoringSession) {

                    CircularProgressIndicator()

                } else {

                    Column(
                        modifier = Modifier
                            .widthIn(max = 420.dp)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        val employee = state.employee

                        if (employee != null) {

                            Text(
                                text = "Авторизация успешна",
                                style = MaterialTheme.typography.headlineSmall
                            )

                            Text(
                                text = listOfNotNull(
                                    employee.lastName,
                                    employee.firstName,
                                    employee.middleName
                                ).joinToString(" ")
                            )

                            Text(
                                text = employee.positionName
                            )

                            Button(
                                onClick = viewModel::logout,
                                enabled = !state.isLoading,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Выйти")
                            }

                        } else {

                            Text(
                                text = "Авторизация",
                                style = MaterialTheme.typography.titleLarge
                            )

                            OutlinedTextField(
                                value = state.email,
                                onValueChange = viewModel::onEmailChange,
                                label = {
                                    Text("Электронная почта")
                                },
                                enabled = !state.isLoading,
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Email,
                                    imeAction = ImeAction.Next
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = state.password,
                                onValueChange = viewModel::onPasswordChange,
                                label = {
                                    Text("Пароль")
                                },
                                enabled = !state.isLoading,
                                singleLine = true,
                                visualTransformation =
                                    if (passwordVisible) {
                                        VisualTransformation.None
                                    } else {
                                        PasswordVisualTransformation()
                                    },
                                trailingIcon = {
                                    TextButton(
                                        onClick = {
                                            passwordVisible = !passwordVisible
                                        }
                                    ) {
                                        Text(
                                            if (passwordVisible) {
                                                "Скрыть"
                                            } else {
                                                "Показать"
                                            }
                                        )
                                    }
                                },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Password,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        viewModel.login()
                                    }
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Button(
                                onClick = viewModel::login,
                                enabled = !state.isLoading,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                            ) {

                                if (state.isLoading) {

                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        strokeWidth = 2.dp
                                    )

                                } else {

                                    Text("Войти")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}