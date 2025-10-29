package com.example.zenbox.ui.screens

// --- ¡IMPORTANTE! AÑADE ESTAS IMPORTACIONES ---
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.unit.dp
import com.example.zenbox.data.Equipo
// --- FIN DE IMPORTACIONES NUEVAS ---

// --- Tus importaciones existentes ---
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.example.zenbox.navigation.AppScreens
import com.example.zenbox.ui.viewmodel.EquipoViewModel

@Composable
fun HomeScreen(navController: NavController, viewModel: EquipoViewModel) {

    val listaEquipos by viewModel.equiposListState.collectAsState()

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = {
                navController.navigate(AppScreens.AddEquipoScreen.route)
            }) {
                Icon(Icons.Default.Add, contentDescription = "Agregar Equipo")
            }
        }
    ) { paddingValues ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            if (listaEquipos.isEmpty()) {
                Text("Aún no tienes equipos. ¡Agrega uno!")
            } else {
                // --- ACTUALIZACIÓN ---
                // Se añade 'verticalArrangement' para espaciar las tarjetas
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(listaEquipos) { equipo ->

                        // --- ¡AQUÍ LA ANIMACIÓN! (IL2.5) ---
                        // Esto hace que cada ítem aparezca suavemente
                        AnimatedVisibility(visible = true) {
                            // Usamos el nuevo Composable 'EquipoCard'
                            EquipoCard(equipo = equipo)
                        }
                    }
                }
            }
        }
    }
}

/**
 * ¡NUEVO! Un Composable separado para la "Tarjeta" de cada equipo.
 * Esto hace el código más limpio y se ve más profesional (IL2.1).
 */
@Composable
fun EquipoCard(equipo: Equipo) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Título (Nombre del equipo)
            Text(
                text = equipo.nombre,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(Modifier.height(4.dp)) // Pequeño espacio

            // Mostramos el N/S solo si el usuario lo ingresó
            if (equipo.numeroSerie?.isNotBlank() == true) {
                Text(
                    text = "N/S: ${equipo.numeroSerie}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Mostramos si tiene foto registrada
            if (equipo.fotoUri != null) {
                Text(
                    text = "Foto: Registrada ✓",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary // Color para destacar
                )
            }

            // Mostramos si tiene ubicación registrada
            if (equipo.latitud != 0.0) {
                Text(
                    text = "Ubicación: Registrada ✓",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}