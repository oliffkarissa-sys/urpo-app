package com.example.urpoapp.ui.screens.home

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.urpoapp.ui.navigation.Screen
import com.example.urpoapp.ui.screens.equipment.EquipmentScreen
import com.example.urpoapp.ui.screens.equipment.EquipmentDetailsScreen
import com.example.urpoapp.ui.screens.login.LoginViewModel
import com.example.urpoapp.ui.screens.profile.ProfileScreen

private data class NavigationItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector
)

@Composable
fun HomeScreen(
    viewModel: LoginViewModel
) {

    val state by viewModel.uiState
        .collectAsStateWithLifecycle()

    val employee = state.employee ?: return

    val navController = rememberNavController()

    val backStackEntry by navController
        .currentBackStackEntryAsState()

    val currentRoute = backStackEntry?.destination?.route

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    LaunchedEffect(state.errorMessage) {

        state.errorMessage?.let { message ->

            snackbarHostState.showSnackbar(message)

            viewModel.onErrorShown(message)
        }
    }

    val navigationItems = if (employee.positionId == 1) {

        listOf(
            NavigationItem(
                Screen.Equipment,
                "Оборудование",
                Icons.Default.Settings
            ),
            NavigationItem(
                Screen.MyFaults,
                "Мои заявки",
                Icons.AutoMirrored.Filled.List
            ),
            NavigationItem(
                Screen.Profile,
                "Профиль",
                Icons.Default.Person
            )
        )

    } else {

        listOf(
            NavigationItem(
                Screen.Queue,
                "Заявки",
                Icons.AutoMirrored.Filled.List
            ),
            NavigationItem(
                Screen.Repairs,
                "Ремонты",
                Icons.Default.Build
            ),
            NavigationItem(
                Screen.Equipment,
                "Оборуд.",
                Icons.Default.Settings
            ),
            NavigationItem(
                Screen.Reports,
                "Отчёты",
                Icons.Default.DateRange
            ),
            NavigationItem(
                Screen.Profile,
                "Профиль",
                Icons.Default.Person
            )
        )
    }

    val showBottomBar = navigationItems.any {
        it.screen.route == currentRoute
    }

    Scaffold(

        modifier = Modifier.fillMaxSize(),

        contentWindowInsets = WindowInsets(0, 0, 0, 0),

        snackbarHost = {
            SnackbarHost(snackbarHostState)
        },

        bottomBar = {

            if (showBottomBar) {

                Column {

                    HorizontalDivider()

                    NavigationBar(
                        containerColor =
                            MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp
                    ) {

                        navigationItems.forEach { item ->

                            NavigationBarItem(

                                selected =
                                    currentRoute == item.screen.route,

                                onClick = {

                                    navController.navigate(
                                        item.screen.route
                                    ) {

                                        popUpTo(
                                            navController.graph
                                                .findStartDestination().id
                                        ) {
                                            saveState = true
                                        }

                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },

                                icon = {

                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.label
                                    )
                                },

                                label = {

                                    Text(
                                        text = item.label,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },

                                colors =
                                    NavigationBarItemDefaults.colors(
                                        selectedIconColor =
                                            MaterialTheme.colorScheme
                                                .onPrimaryContainer,

                                        selectedTextColor =
                                            MaterialTheme.colorScheme.primary,

                                        indicatorColor =
                                            MaterialTheme.colorScheme
                                                .primaryContainer,

                                        unselectedIconColor =
                                            MaterialTheme.colorScheme
                                                .onSurfaceVariant,

                                        unselectedTextColor =
                                            MaterialTheme.colorScheme
                                                .onSurfaceVariant
                                    )
                            )
                        }
                    }
                }
            }
        }

    ) { innerPadding ->

        NavHost(

            navController = navController,

            startDestination = Screen.Equipment.route,

            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)

        ) {

            composable(Screen.Equipment.route) {

                EquipmentScreen(
                    onEquipmentClick = { equipmentId ->

                        navController.navigate(
                            Screen.EquipmentDetails.route.replace(
                                "{equipmentId}",
                                equipmentId.toString()
                            )
                        )
                    }
                )
            }

            composable(
                route = Screen.EquipmentDetails.route,
                arguments = listOf(
                    navArgument("equipmentId") {
                        type = NavType.IntType
                    }
                )
            ) { entry ->

                val equipmentId = entry.arguments
                    ?.getInt("equipmentId")
                    ?: return@composable

                EquipmentDetailsScreen(
                    equipmentId = equipmentId,
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Screen.Profile.route) {

                ProfileScreen(
                    employee = employee,
                    isLoading = state.isLoading,
                    onLogout = viewModel::logout
                )
            }

            if (employee.positionId == 1) {

                composable(Screen.MyFaults.route) {
                    PendingSectionScreen("Мои заявки")
                }

            } else {

                composable(Screen.Queue.route) {
                    PendingSectionScreen("Заявки")
                }

                composable(Screen.Repairs.route) {
                    PendingSectionScreen("Ремонты")
                }

                composable(Screen.Reports.route) {
                    PendingSectionScreen("Отчёты")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PendingSectionScreen(
    title: String
) {

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(title)
                }
            )
        }
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),

            contentAlignment = Alignment.Center
        ) {

            Text(
                text = "Раздел в разработке",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}