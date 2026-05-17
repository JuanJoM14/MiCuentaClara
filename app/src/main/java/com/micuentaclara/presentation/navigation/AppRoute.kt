package com.micuentaclara.presentation.navigation

sealed class AppRoute(val route: String) {
    data object Home : AppRoute("home")
    data object Movements : AppRoute("movements")
    data object Debts : AppRoute("debts")
    data object Summary : AppRoute("summary")
    data object AddMovement : AppRoute("add_movement?type={type}") {
        const val typeArg = "type"

        fun createRoute(type: String): String = "add_movement?type=$type"
    }
}
