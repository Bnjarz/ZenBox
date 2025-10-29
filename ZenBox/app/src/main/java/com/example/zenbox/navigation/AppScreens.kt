package com.example.zenbox.navigation

sealed class AppScreens(val route: String) {
    object HomeScreen : AppScreens("home_screen")

    object AddEquipoScreen : AppScreens("add_equipo_screen")

}