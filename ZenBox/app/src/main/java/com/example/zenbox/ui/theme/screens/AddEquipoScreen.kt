package com.example.zenbox.ui.screens

// --- IMPORTACIONES NECESARIAS (TODAS) ---
import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState // ¡NUEVO! Para que la pantalla haga scroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll // ¡NUEVO!
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.GpsFixed // ¡NUEVO!
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.zenbox.ui.viewmodel.EquipoViewModel
import com.google.android.gms.location.LocationServices // ¡NUEVO!
import com.google.android.gms.tasks.CancellationTokenSource // ¡NUEVO!
import java.util.Objects
// --- FIN DE IMPORTACIONES ---

@SuppressLint("MissingPermission") // Suprimimos el warning, ya que chequeamos el permiso
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEquipoScreen(navController: NavController, viewModel: EquipoViewModel) {

    val uiState by viewModel.addUiState.collectAsState()
    val context = LocalContext.current

    // --- LÓGICA DE CÁMARA (Igual que antes) ---
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
        onResult = { success ->
            if (success) {
                Log.d("AddEquipoScreen", "Foto tomada con éxito")
            } else {
                viewModel.onFotoTomada(null)
            }
        }
    )
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) {
                val uri = getTmpFileUri(context)
                viewModel.onFotoTomada(uri)
                cameraLauncher.launch(uri)
            } else {
                Log.e("AddEquipoScreen", "Permiso de cámara denegado")
            }
        }
    )

    // --- LÓGICA DE UBICACIÓN (¡NUEVO!) ---
    val locationClient = LocationServices.getFusedLocationProviderClient(context)

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = { permissions ->
            if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
            ) {
                // Permiso OTORGADO. Obtenemos la ubicación.
                locationClient.getCurrentLocation(
                    com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY,
                    CancellationTokenSource().token
                ).addOnSuccessListener { location ->
                    if (location != null) {
                        viewModel.onUbicacionObtenida(location.latitude, location.longitude)
                    }
                }
            } else {
                Log.e("AddEquipoScreen", "Permiso de ubicación denegado")
            }
        }
    )

    val permisosDeUbicacion = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )
    // --- FIN DE LÓGICA DE UBICACIÓN ---


    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Agregar Equipo") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { paddingValues ->
        // ¡ACTUALIZADO! Añadimos 'verticalScroll' para que la pantalla no colapse
        // cuando aparezcan los teclados o haya mucho contenido.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()), // <-- ¡AQUÍ!
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            // --- BOTÓN Y VISOR DE FOTO (Igual que antes) ---
            Box(
                modifier = Modifier
                    .size(150.dp)
                    .clip(CircleShape)
            ) {
                AsyncImage(
                    model = uiState.fotoUri,
                    contentDescription = "Foto del Equipo",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            Button(onClick = {
                if (context.checkSelfPermission(Manifest.permission.CAMERA) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                    val uri = getTmpFileUri(context)
                    viewModel.onFotoTomada(uri)
                    cameraLauncher.launch(uri)
                } else {
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                }
            }) {
                Icon(Icons.Default.CameraAlt, contentDescription = "Cámara")
                Spacer(Modifier.width(8.dp))
                Text("Tomar Foto")
            }

            // --- ¡NUEVO! BOTÓN DE UBICACIÓN ---
            Button(onClick = {
                if (context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                    // Permiso YA DADO.
                    locationClient.getCurrentLocation(
                        com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY,
                        CancellationTokenSource().token
                    ).addOnSuccessListener { location ->
                        if (location != null) {
                            viewModel.onUbicacionObtenida(location.latitude, location.longitude)
                        }
                    }
                } else {
                    // Permiso NO DADO. Lo solicita.
                    locationPermissionLauncher.launch(permisosDeUbicacion)
                }
            }) {
                Icon(Icons.Default.GpsFixed, contentDescription = "Ubicación")
                Spacer(Modifier.width(8.dp))
                Text("Registrar Ubicación Actual")
            }

            // --- ¡NUEVO! Texto para mostrar si la ubicación se obtuvo ---
            if (uiState.latitud != 0.0) {
                Text(
                    // Formatea la latitud y longitud a 6 decimales
                    text = "Ubicación: ${String.format("%.6f", uiState.latitud)}, ${String.format("%.6f", uiState.longitud)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary // Color para destacar
                )
            }

            Spacer(Modifier.height(8.dp)) // Espacio extra

            // --- FORMULARIO VALIDADO (Igual que antes) ---
            OutlinedTextField(
                value = uiState.nombre,
                onValueChange = { viewModel.onNombreChange(it) },
                label = { Text("Nombre del Equipo") },
                modifier = Modifier.fillMaxWidth(),
                isError = uiState.nombreError != null,
                supportingText = {
                    if (uiState.nombreError != null) {
                        Text(uiState.nombreError, color = MaterialTheme.colorScheme.error)
                    }
                }
            )
            OutlinedTextField(
                value = uiState.numeroSerie,
                onValueChange = { viewModel.onNumeroSerieChange(it) },
                label = { Text("Número de Serie (Opcional)") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))

            // --- BOTÓN "GUARDAR" (Igual que antes) ---
            Button(
                onClick = {
                    viewModel.guardarEquipo()
                    if (uiState.nombre.isNotBlank()) {
                        navController.popBackStack()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar Equipo")
            }
        }
    }
}

// --- FUNCIÓN HELPER (Igual que antes) ---
private fun getTmpFileUri(context: Context): Uri {
    val tmpFile = java.io.File.createTempFile(
        "tmp_image_file",
        ".png",
        context.cacheDir
    ).apply {
        createNewFile()
        deleteOnExit()
    }

    return FileProvider.getUriForFile(
        Objects.requireNonNull(context),
        "${context.packageName}.provider",
        tmpFile
    )
}