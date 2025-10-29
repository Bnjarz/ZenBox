package com.example.zenbox.data


import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Esta es la "Entidad" o "Tabla" que Room usará.
 * Representa un solo equipo en nuestro inventario.
 */
@Entity(tableName = "tabla_equipos")
data class Equipo(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0, // Clave primaria que se auto-incrementa

    val nombre: String,
    val numeroSerie: String?, // El '?' significa que es opcional (puede ser nulo)
    val fotoUri: String?,     // Guardamos la RUTA (URI) de la foto, no la foto en sí

    // Estos son para el requisito de "Recurso Nativo: Ubicación" [cite: 29, 49]
    val latitud: Double,
    val longitud: Double
)