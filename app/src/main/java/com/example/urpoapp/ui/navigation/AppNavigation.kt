package com.example.urpoapp.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.urpoapp.ui.screens.home.HomeScreen
import com.example.urpoapp.ui.screens.login.LoginScreen
import com.example.urpoapp.ui.screens.login.LoginViewModel

@Composable
fun AppNavigation(
    loginViewModel: LoginViewModel = viewModel()
) {
    val state by loginViewModel.uiState
        .collectAsStateWithLifecycle()

    when {
        state.isRestoringSession -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        state.employee != null -> {
            HomeScreen(
                viewModel = loginViewModel
            )
        }

        else -> {
            LoginScreen(
                viewModel = loginViewModel
            )
        }
    }
}