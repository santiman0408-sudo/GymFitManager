package com.gymfitmanager.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.gymfitmanager.app.data.local.entity.HistorialEntrenamientoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HistorialEntrenamientoDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(
        historial: HistorialEntrenamientoEntity
    )

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(
        historiales: List<HistorialEntrenamientoEntity>
    )

    @Update
    suspend fun actualizar(
        historial: HistorialEntrenamientoEntity
    )

    @Delete
    suspend fun eliminar(
        historial: HistorialEntrenamientoEntity
    )

    @Query("""
        SELECT * FROM historial_entrenamientos
        ORDER BY fecha_entrenamiento DESC
    """)
    fun obtenerTodos(): Flow<List<HistorialEntrenamientoEntity>>

    @Query("""
        SELECT * FROM historial_entrenamientos
        WHERE id = :historialId
        LIMIT 1
    """)
    suspend fun obtenerPorId(
        historialId: String
    ): HistorialEntrenamientoEntity?

    @Query("""
        SELECT * FROM historial_entrenamientos
        WHERE sede_id = :sedeId
        ORDER BY fecha_entrenamiento DESC
    """)
    fun obtenerPorSede(
        sedeId: String
    ): Flow<List<HistorialEntrenamientoEntity>>

    @Query("""
        SELECT * FROM historial_entrenamientos
        WHERE socio_id = :socioId
        ORDER BY fecha_entrenamiento DESC
    """)
    fun obtenerPorSocio(
        socioId: String
    ): Flow<List<HistorialEntrenamientoEntity>>

    @Query("""
        SELECT * FROM historial_entrenamientos
        WHERE sede_id = :sedeId
        AND socio_id = :socioId
        ORDER BY fecha_entrenamiento DESC
    """)
    fun obtenerPorSedeYSocio(
        sedeId: String,
        socioId: String
    ): Flow<List<HistorialEntrenamientoEntity>>

    @Query("""
        SELECT * FROM historial_entrenamientos
        WHERE rutina_id = :rutinaId
        ORDER BY fecha_entrenamiento DESC
    """)
    fun obtenerPorRutina(
        rutinaId: String
    ): Flow<List<HistorialEntrenamientoEntity>>

    @Query("""
        SELECT * FROM historial_entrenamientos
        WHERE pendiente_sincronizacion = 1
    """)
    suspend fun obtenerPendientesSincronizacion():
            List<HistorialEntrenamientoEntity>

    @Query("""
        UPDATE historial_entrenamientos
        SET pendiente_sincronizacion = 0
        WHERE id = :historialId
    """)
    suspend fun marcarComoSincronizado(
        historialId: String
    )
}
