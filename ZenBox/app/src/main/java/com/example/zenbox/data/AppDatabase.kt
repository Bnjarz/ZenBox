package com.example.zenbox.data


import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * La clase principal de la Base de Datos.
 * Le decimos qué 'Entidades' (tablas) tiene y la versión.
 */
@Database(entities = [Equipo::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    // Room implementará esta función por nosotros
    abstract fun equipoDao(): EquipoDao

    // Usamos un 'Companion Object' para crear una instancia "Singleton"
    // Esto asegura que solo exista UNA instancia de la base de datos
    // en toda la app, evitando problemas de memoria.
    companion object {

        @Volatile // Asegura que el valor de INSTANCE esté siempre actualizado
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            // 'synchronized' evita que dos hilos accedan a este código al mismo tiempo
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "zenbox_database" // Nombre del archivo .db en el teléfono
                )
                    // .fallbackToDestructiveMigration() // (Útil para migraciones futuras)
                    .build()

                INSTANCE = instance
                instance // Devuelve la instancia
            }
        }
    }
}