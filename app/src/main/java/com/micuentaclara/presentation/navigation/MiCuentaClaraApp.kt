package com.micuentaclara.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.micuentaclara.domain.model.MovementType
import com.micuentaclara.presentation.screens.AddMovementScreen
import com.micuentaclara.presentation.screens.DebtsScreen
import com.micuentaclara.presentation.screens.HomeScreen
import com.micuentaclara.presentation.screens.MovementsScreen
import com.micuentaclara.presentation.screens.SummaryScreen
import com.micuentaclara.presentation.viewmodel.MainViewModel

@Composable
fun MiCuentaClaraApp(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsState()
    val bottomItems = listOf(AppRoute.Home, AppRoute.Movements, AppRoute.Debts, AppRoute.Summary)

    Scaffold(
        bottomBar = {
            NavigationBar {
                val backStack by navController.currentBackStackEntryAsState()
                val current = backStack?.destination?.route

                bottomItems.forEach { route ->
                    val (label, icon) = when (route) {
                        AppRoute.Home -> "Inicio" to Icons.Default.Home
                        AppRoute.Movements -> "Movimientos" to Icons.Default.List
                        AppRoute.Debts -> "Deudas" to Icons.Default.Person
                        AppRoute.Summary -> "Resumen" to Icons.Default.PieChart
                        else -> "" to Icons.Default.Home
                    }
                    NavigationBarItem(
                        selected = current == route.route,
                        onClick = {
                            navController.navigate(route.route) {
                                popUpTo(AppRoute.Home.route)
                                launchSingleTop = true
                            }
                        },
                        icon = { Icon(imageVector = icon, contentDescription = label) },
                        label = { Text(label) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = AppRoute.Home.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(AppRoute.Home.route) {
                HomeScreen(
                    dashboard = uiState.dashboard,
                    debts = uiState.debts,
                    movements = uiState.movements,
                    onAddMovement = { movementType ->
                        navController.navigate(AppRoute.AddMovement.createRoute(movementType.name))
                    },
                    onOpenDebts = { navController.navigate(AppRoute.Debts.route) },
                    onOpenMovements = { navController.navigate(AppRoute.Movements.route) }
                )
            }
            composable(AppRoute.Movements.route) {
                MovementsScreen(
                    movements = uiState.movements,
                    onEditAmount = viewModel::updateMovementAmount,
                    onDelete = viewModel::deleteMovement
                )
            }
            composable(AppRoute.Debts.route) {
                DebtsScreen(
                    debts = uiState.debts,
                    onRegisterPayment = viewModel::registerDebtPayment
                )
            }
            composable(AppRoute.Summary.route) {
                SummaryScreen(
                    summary = uiState.summary,
                    debts = uiState.debts,
                    movements = uiState.movements
                )
            }
            composable(
                route = AppRoute.AddMovement.route,
                arguments = listOf(
                    navArgument(AppRoute.AddMovement.typeArg) {
                        type = NavType.StringType
                        defaultValue = MovementType.EXPENSE.name
                    }
                )
            ) { backStackEntry ->
                val movementTypeArg = backStackEntry.arguments?.getString(AppRoute.AddMovement.typeArg)
                val initialType = movementTypeArg
                    ?.let { value -> MovementType.entries.firstOrNull { it.name == value } }
                    ?: MovementType.EXPENSE
                AddMovementScreen(
                    initialType = initialType,
                    onSave = { date, type, amount, description, category, person ->
                        viewModel.addMovement(
                            date = date,
                            type = type,
                            amount = amount,
                            description = description,
                            category = category,
                            personName = person
                        )
                        navController.popBackStack()
                    },
                    onCancel = { navController.popBackStack() }
                )
            }
        }
    }
}
