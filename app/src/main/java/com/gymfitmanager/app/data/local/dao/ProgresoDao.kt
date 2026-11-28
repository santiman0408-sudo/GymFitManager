package com.gymfitmanager.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.gymfitmanager.app.data.local.entity.ProgresoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgresoDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(progreso: ProgresoEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(progresos: List<ProgresoEntity>)

    @Update
    suspend fun actualizar(progreso: ProgresoEntity)

    @Delete
    suspend fun eliminar(progreso: ProgresoEntity)

    @Query("""
        SELECT * FROM progresos
        ORDER BY fecha_evaluacion DESC
    """)
    fun obtenerTodos(): Flow<List<ProgresoEntity>>

    @Query("""
        SELECT * FROM progresos
        WHERE id = :progresoId
        LIMIT 1
    """)
    suspend fun obtenerPorId(
        progresoId: String
    ): ProgresoEntity?

    @Query("""
        SELECT * FROM progresos
        WHERE sede_id = :sedeId
        ORDER BY fecha_evaluacion DESC
    """)
    fun obtenerPorSede(
        sedeId: String
    ): Flow<List<ProgresoEntity>>

    @Query("""
        SELECT * FROM progresos
        WHERE socio_id = :socioId
        ORDER BY fecha_evaluacion DESC
    """)
    fun obtenerPorSocio(
        socioId: String
    ): Flow<List<ProgresoEntity>>

    @Query("""
        SELECT * FROM progresos
        WHERE sede_id = :sedeId
        AND socio_id = :socioId
        ORDER BY fecha_evaluacion DESC
    """)
    fun obtenerPorSedeYSocio(
        sedeId: String,
        socioId: String
    ): Flow<List<ProgresoEntity>>

    @Query("""
        SELECT * FROM progresos
        WHERE socio_id = :socioId
        ORDER BY fecha_evaluacion DESC
        LIMIT 1
    """)
    suspend fun obtenerUltimoProgreso(
        socioId: String
    ): ProgresoEntity?

    @Query("""
        SELECT * FROM progresos
        WHERE pendiente_sincronizacion = 1
    """)
    suspend fun obtenerPendientesSincronizacion(): List<ProgresoEntity>

    @Query("""
        UPDATE progresos
        SET pendiente_sincronizacion = 0
        WHERE id = :progresoId
    """)
    suspend fun marcarComoSincronizado(
        progresoId: String
    )
}
