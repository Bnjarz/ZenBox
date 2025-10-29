package com.example.zenbox.data

import kotlinx.coroutines.flow.Flow

/**
 * El Repositorio. Sirve como intermediario entre el ViewModel y el DAO.
 * Esto nos permite tener una arquitectura limpia (IL2.3).
 */
class EquipoRepository(private val equipoDao: EquipoDao) {

    // Obtiene el "Flow" de equipos desde el DAO
    fun getAllEquipos(): Flow<List<Equipo>> {
        return equipoDao.getAllEquipos()
    }

    // Llama a la función 'suspend' del DAO para insertar
    suspend fun insertarEquipo(equipo: Equipo) {
        equipoDao.insert(equipo)
    }
}