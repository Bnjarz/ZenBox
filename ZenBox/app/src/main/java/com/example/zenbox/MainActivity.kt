package com.example.zenbox // O como se llame tu paquete

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.zenbox.data.AppDatabase
import com.example.zenbox.data.EquipoRepository
import com.example.zenbox.navigation.AppScreens
import com.example.zenbox.ui.screens.AddEquipoScreen
import com.example.zenbox.ui.screens.HomeScreen
import com.example.zenbox.ui.theme.ZenBoxTheme
import com.example.zenbox.ui.viewmodel.EquipoViewModel
import com.example.zenbox.ui.viewmodel.EquipoViewModelFactory

class MainActivity : ComponentActivity() {

    // --- ¡AQUÍ ESTÁ LA MAGIA! ---
    // 1. Creamos la instancia de la Base de Datos (necesita el Context)
    private val database by lazy { AppDatabase.getInstance(this) }
    // 2. Creamos la instancia del Repositorio (necesita el DAO)
    private val repository by lazy { EquipoRepository(database.equipoDao()) }
    // 3. Creamos la Fábrica (Factory) que sabe cómo crear nuestro ViewModel
    private val viewModelFactory by lazy { EquipoViewModelFactory(repository) }
    // --- FIN DE LA MAGIA ---

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ZenBoxTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Le pasamos la fábrica a nuestro sistema de navegación
                    AppNavigation(viewModelFactory = viewModelFactory)
                }
            }
        }
    }
}

@Composable
fun AppNavigation(viewModelFactory: EquipoViewModelFactory) {
    val navController = rememberNavController()

    // --- IMPORTANTE ---
    // Creamos UNA SOLA instancia del ViewModel aquí.
    // Esta instancia se compartirá entre HomeScreen y AddEquipoScreen.
    val viewModel: EquipoViewModel = viewModel(factory = viewModelFactory)

    NavHost(
        navController = navController,
        startDestination = AppScreens.HomeScreen.route
    ) {
        composable(route = AppScreens.HomeScreen.route) {
            // Le pasamos el ViewModel y el NavController
            HomeScreen(
                navController = navController,
                viewModel = viewModel
            )
        }

        composable(route = AppScreens.AddEquipoScreen.route) {
            // Le pasamos los mismos
            AddEquipoScreen(
                navController = navController,
                viewModel = viewModel
            )
        }
    }
}