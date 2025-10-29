package com.example.zenbox.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.zenbox.data.Equipo
import com.example.zenbox.data.EquipoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Estado de la UI para el formulario.
 * Ahora incluye la 'fotoUri' Y la 'ubicación'.
 */
data class AddEquipoUiState(
    val nombre: String = "",
    val numeroSerie: String = "",
    val fotoUri: Uri? = null,
    val latitud: Double = 0.0,   // <-- ¡AQUÍ! (Añadido para Ubicación)
    val longitud: Double = 0.0, // <-- ¡AQUÍ! (Añadido para Ubicación)
    val nombreError: String? = null
)

/**
 * El ViewModel (Cerebro).
 */
class EquipoViewModel(
    private val repository: EquipoRepository
) : ViewModel() {

    // --- 1. ESTADO PARA LA LISTA (HomeScreen) ---
    val equiposListState: StateFlow<List<Equipo>> = repository.getAllEquipos()
        .stateIn(
            scope = viewModelScope,
            started = kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // --- 2. ESTADO PARA EL FORMULARIO (AddEquipoScreen) ---
    private val _addUiState = MutableStateFlow(AddEquipoUiState())
    val addUiState: StateFlow<AddEquipoUiState> = _addUiState.asStateFlow()


    // --- 3. LÓGICA Y EVENTOS ---

    fun onNombreChange(nuevoNombre: String) {
        _addUiState.update { currentState ->
            currentState.copy(
                nombre = nuevoNombre,
                nombreError = null
            )
        }
    }

    fun onNumeroSerieChange(nuevoNumSerie: String) {
        _addUiState.update { currentState ->
            currentState.copy(numeroSerie = nuevoNumSerie)
        }
    }

    /**
     * Se llama cuando se toma la foto.
     */
    fun onFotoTomada(uri: Uri?) {
        _addUiState.update { currentState ->
            currentState.copy(fotoUri = uri)
        }
    }

    /**
     * ¡NUEVA FUNCIÓN! Se llama cuando se obtiene la ubicación.
     */
    fun onUbicacionObtenida(lat: Double, lon: Double) { // <-- ¡AQUÍ!
        _addUiState.update { currentState ->
            currentState.copy(
                latitud = lat,
                longitud = lon
            )
        }
    }

    private fun validarCampos(): Boolean {
        if (_addUiState.value.nombre.isBlank()) {
            _addUiState.update { currentState ->
                currentState.copy(nombreError = "El nombre no puede estar vacío")
            }
            return false
        }
        return true
    }

    /**
     * ¡VERSIÓN ACTUALIZADA! Ahora guarda la URI de la foto Y la ubicación.
     */
    fun guardarEquipo() {
        if (validarCampos()) {
            viewModelScope.launch {
                val nuevoEquipo = Equipo(
                    nombre = _addUiState.value.nombre,
                    numeroSerie = _addUiState.value.numeroSerie,
                    // Guarda la URI
                    fotoUri = _addUiState.value.fotoUri?.toString(),
                    // Guarda la Ubicación <-- ¡AQUÍ!
                    latitud = _addUiState.value.latitud,
                    longitud = _addUiState.value.longitud
                )
                repository.insertarEquipo(nuevoEquipo)

                // Limpia el formulario
                _addUiState.value = AddEquipoUiState()
            }
        }
    }

} // --- Fin de la clase EquipoViewModel ---


/**
 * La "Fábrica" (Factory) (igual que antes).
 */
class EquipoViewModelFactory(
    private val repository: EquipoRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(EquipoViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return EquipoViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}