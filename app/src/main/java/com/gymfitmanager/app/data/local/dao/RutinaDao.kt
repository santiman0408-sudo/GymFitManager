package com.gymfitmanager.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.gymfitmanager.app.data.local.entity.RutinaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RutinaDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(rutina: RutinaEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodas(rutinas: List<RutinaEntity>)

    @Update
    suspend fun actualizar(rutina: RutinaEntity)

    @Delete
    suspend fun eliminar(rutina: RutinaEntity)

    @Query("""
        SELECT * FROM rutinas
        ORDER BY fecha_inicio DESC
    """)
    fun obtenerTodas(): Flow<List<RutinaEntity>>

    @Query("""
        SELECT * FROM rutinas
        WHERE id = :rutinaId
        LIMIT 1
    """)
    suspend fun obtenerPorId(rutinaId: String): RutinaEntity?

    @Query("""
        SELECT * FROM rutinas
        WHERE sede_id = :sedeId
        ORDER BY fecha_inicio DESC
    """)
    fun obtenerPorSede(
        sedeId: String
    ): Flow<List<RutinaEntity>>

    @Query("""
        SELECT * FROM rutinas
        WHERE socio_id = :socioId
        ORDER BY fecha_inicio DESC
    """)
    fun obtenerPorSocio(
        socioId: String
    ): Flow<List<RutinaEntity>>

    @Query("""
        SELECT * FROM rutinas
        WHERE sede_id = :sedeId
        AND socio_id = :socioId
        ORDER BY fecha_inicio DESC
    """)
    fun obtenerPorSedeYSocio(
        sedeId: String,
        socioId: String
    ): Flow<List<RutinaEntity>>

    @Query("""
        SELECT * FROM rutinas
        WHERE sede_id = :sedeId
        AND estado = 'ACTIVA'
        ORDER BY fecha_inicio DESC
    """)
    fun obtenerActivasPorSede(
        sedeId: String
    ): Flow<List<RutinaEntity>>

    @Query("""
        SELECT * FROM rutinas
        WHERE entrenador_id = :entrenadorId
        ORDER BY fecha_inicio DESC
    """)
    fun obtenerPorEntrenador(
        entrenadorId: String
    ): Flow<List<RutinaEntity>>

    @Query("""
        SELECT * FROM rutinas
        WHERE pendiente_sincronizacion = 1
    """)
    suspend fun obtenerPendientesSincronizacion(): List<RutinaEntity>

    @Query("""
        UPDATE rutinas
        SET pendiente_sincronizacion = 0
        WHERE id = :rutinaId
    """)
    suspend fun marcarComoSincronizada(
        rutinaId: String
    )
}
