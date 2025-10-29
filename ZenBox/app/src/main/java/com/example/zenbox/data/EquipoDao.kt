package com.example.zenbox.data


import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * El DAO (Data Access Object).
 * Aquí ponemos nuestras consultas SQL.
 */
@Dao
interface EquipoDao {

    /**
     * Inserta un nuevo equipo.
     * 'suspend' significa que debe ser llamada desde una Coroutine (asíncrona).
     */
    @Insert
    suspend fun insert(equipo: Equipo)

    /**
     * Obtiene TODOS los equipos, ordenados por nombre.
     * Devuelve un 'Flow', que permite que la UI se actualice
     * automáticamente cuando los datos cambien.
     */
    @Query("SELECT * FROM tabla_equipos ORDER BY nombre ASC")
    fun getAllEquipos(): Flow<List<Equipo>>

    // (Más adelante puedes agregar @Update y @Delete aquí)
}