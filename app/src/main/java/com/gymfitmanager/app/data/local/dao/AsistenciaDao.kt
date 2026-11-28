package com.gymfitmanager.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.gymfitmanager.app.data.local.entity.AsistenciaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AsistenciaDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(asistencia: AsistenciaEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodas(asistencias: List<AsistenciaEntity>)

    @Update
    suspend fun actualizar(asistencia: AsistenciaEntity)

    @Delete
    suspend fun eliminar(asistencia: AsistenciaEntity)

    @Query("""
        SELECT * FROM asistencias
        ORDER BY fecha_hora_entrada DESC
    """)
    fun obtenerTodas(): Flow<List<AsistenciaEntity>>

    @Query("""
        SELECT * FROM asistencias
        WHERE id = :asistenciaId
        LIMIT 1
    """)
    suspend fun obtenerPorId(
        asistenciaId: String
    ): AsistenciaEntity?

    @Query("""
        SELECT * FROM asistencias
        WHERE sede_id = :sedeId
        ORDER BY fecha_hora_entrada DESC
    """)
    fun obtenerPorSede(
        sedeId: String
    ): Flow<List<AsistenciaEntity>>

    @Query("""
        SELECT * FROM asistencias
        WHERE socio_id = :socioId
        ORDER BY fecha_hora_entrada DESC
    """)
    fun obtenerPorSocio(
        socioId: String
    ): Flow<List<AsistenciaEntity>>

    @Query("""
        SELECT * FROM asistencias
        WHERE sede_id = :sedeId
        AND socio_id = :socioId
        ORDER BY fecha_hora_entrada DESC
    """)
    fun obtenerPorSedeYSocio(
        sedeId: String,
        socioId: String
    ): Flow<List<AsistenciaEntity>>

    @Query("""
        SELECT * FROM asistencias
        WHERE sede_id = :sedeId
        AND fecha_hora_entrada BETWEEN :inicioDia AND :finDia
        ORDER BY fecha_hora_entrada DESC
    """)
    fun obtenerPorFecha(
        sedeId: String,
        inicioDia: Long,
        finDia: Long
    ): Flow<List<AsistenciaEntity>>

    @Query("""
        SELECT * FROM asistencias
        WHERE socio_id = :socioId
        AND fecha_hora_salida IS NULL
        ORDER BY fecha_hora_entrada DESC
        LIMIT 1
    """)
    suspend fun obtenerEntradaAbierta(
        socioId: String
    ): AsistenciaEntity?

    @Query("""
        SELECT * FROM asistencias
        WHERE pendiente_sincronizacion = 1
    """)
    suspend fun obtenerPendientesSincronizacion(): List<AsistenciaEntity>

    @Query("""
        UPDATE asistencias
        SET pendiente_sincronizacion = 0
        WHERE id = :asistenciaId
    """)
    suspend fun marcarComoSincronizada(
        asistenciaId: String
    )
}
