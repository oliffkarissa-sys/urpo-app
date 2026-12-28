package com.example.urpoapp.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.urpoapp.ui.screens.home.HomeScreen
import com.example.urpoapp.ui.screens.login.LoginScreen
import com.example.urpoapp.ui.screens.login.LoginViewModel
import com.example.urpoapp.ui.screens.equipment.EquipmentScreen

@Composable
fun AppNavigation(
    loginViewModel: LoginViewModel = viewModel()
) {

    val navController = rememberNavController()

    val state by loginViewModel.uiState
        .collectAsStateWithLifecycle()

    if (state.isRestoringSession) {

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }

        return
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {

        composable(Screen.Login.route) {
            LoginScreen(
                viewModel = loginViewModel
            )
        }

        composable(Screen.OperatorHome.route) {
            if (state.employee?.positionId == 1) {
                HomeScreen(
                    viewModel = loginViewModel,
                    onEquipmentClick = {
                        navController.navigate(Screen.Equipment.route)
                    }
                )
            }
        }

        composable(Screen.EngineerHome.route) {
            if (state.employee?.positionId == 2) {
                HomeScreen(
                    viewModel = loginViewModel,
                    onEquipmentClick = {
                        navController.navigate(Screen.Equipment.route)
                    }
                )
            }
        }

        composable(Screen.Equipment.route) {

            if (state.employee != null) {

                EquipmentScreen(
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }

    LaunchedEffect(state.employee?.positionId) {

        val destination = when (state.employee?.positionId) {

            1 -> Screen.OperatorHome.route

            2 -> Screen.EngineerHome.route

            else -> Screen.Login.route
        }

        if (navController.currentDestination?.route != destination) {

            navController.navigate(destination) {

                popUpTo(navController.graph.id) {
                    inclusive = false
                }

                launchSingleTop = true
            }
        }
    }
}