package com.gymfitmanager.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.gymfitmanager.app.data.local.entity.ObservacionEntrenadorEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ObservacionEntrenadorDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(
        observacion: ObservacionEntrenadorEntity
    )

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodas(
        observaciones: List<ObservacionEntrenadorEntity>
    )

    @Update
    suspend fun actualizar(
        observacion: ObservacionEntrenadorEntity
    )

    @Delete
    suspend fun eliminar(
        observacion: ObservacionEntrenadorEntity
    )

    @Query("""
        SELECT * FROM observaciones_entrenador
        ORDER BY fecha_observacion DESC
    """)
    fun obtenerTodas():
            Flow<List<ObservacionEntrenadorEntity>>

    @Query("""
        SELECT * FROM observaciones_entrenador
        WHERE id = :observacionId
        LIMIT 1
    """)
    suspend fun obtenerPorId(
        observacionId: String
    ): ObservacionEntrenadorEntity?

    @Query("""
        SELECT * FROM observaciones_entrenador
        WHERE sede_id = :sedeId
        ORDER BY fecha_observacion DESC
    """)
    fun obtenerPorSede(
        sedeId: String
    ): Flow<List<ObservacionEntrenadorEntity>>

    @Query("""
        SELECT * FROM observaciones_entrenador
        WHERE socio_id = :socioId
        ORDER BY fecha_observacion DESC
    """)
    fun obtenerPorSocio(
        socioId: String
    ): Flow<List<ObservacionEntrenadorEntity>>

    @Query("""
        SELECT * FROM observaciones_entrenador
        WHERE entrenador_id = :entrenadorId
        ORDER BY fecha_observacion DESC
    """)
    fun obtenerPorEntrenador(
        entrenadorId: String
    ): Flow<List<ObservacionEntrenadorEntity>>

    @Query("""
        SELECT * FROM observaciones_entrenador
        WHERE sede_id = :sedeId
        AND socio_id = :socioId
        ORDER BY fecha_observacion DESC
    """)
    fun obtenerPorSedeYSocio(
        sedeId: String,
        socioId: String
    ): Flow<List<ObservacionEntrenadorEntity>>

    @Query("""
        SELECT * FROM observaciones_entrenador
        WHERE pendiente_sincronizacion = 1
    """)
    suspend fun obtenerPendientesSincronizacion():
            List<ObservacionEntrenadorEntity>

    @Query("""
        UPDATE observaciones_entrenador
        SET pendiente_sincronizacion = 0
        WHERE id = :observacionId
    """)
    suspend fun marcarComoSincronizada(
        observacionId: String
    )
}
