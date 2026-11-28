package com.gymfitmanager.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.gymfitmanager.app.data.local.entity.MembresiaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MembresiaDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(membresia: MembresiaEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodas(membresias: List<MembresiaEntity>)

    @Update
    suspend fun actualizar(membresia: MembresiaEntity)

    @Delete
    suspend fun eliminar(membresia: MembresiaEntity)

    @Query("""
        SELECT * FROM membresias
        ORDER BY fecha_inicio DESC
    """)
    fun obtenerTodas(): Flow<List<MembresiaEntity>>

    @Query("""
        SELECT * FROM membresias
        WHERE id = :membresiaId
        LIMIT 1
    """)
    suspend fun obtenerPorId(
        membresiaId: String
    ): MembresiaEntity?

    @Query("""
        SELECT * FROM membresias
        WHERE sede_id = :sedeId
        ORDER BY fecha_inicio DESC
    """)
    fun obtenerPorSede(
        sedeId: String
    ): Flow<List<MembresiaEntity>>

    @Query("""
        SELECT * FROM membresias
        WHERE socio_id = :socioId
        ORDER BY fecha_inicio DESC
    """)
    fun obtenerPorSocio(
        socioId: String
    ): Flow<List<MembresiaEntity>>

    @Query("""
        SELECT * FROM membresias
        WHERE sede_id = :sedeId
        AND socio_id = :socioId
        ORDER BY fecha_inicio DESC
    """)
    fun obtenerPorSedeYSocio(
        sedeId: String,
        socioId: String
    ): Flow<List<MembresiaEntity>>

    @Query("""
        SELECT * FROM membresias
        WHERE sede_id = :sedeId
        AND estado = 'ACTIVA'
        ORDER BY fecha_fin ASC
    """)
    fun obtenerActivasPorSede(
        sedeId: String
    ): Flow<List<MembresiaEntity>>

    @Query("""
        SELECT * FROM membresias
        WHERE socio_id = :socioId
        AND estado = 'ACTIVA'
        ORDER BY fecha_fin DESC
        LIMIT 1
    """)
    suspend fun obtenerMembresiaActiva(
        socioId: String
    ): MembresiaEntity?

    @Query("""
        SELECT * FROM membresias
        WHERE fecha_fin <= :fechaActual
        AND estado = 'ACTIVA'
    """)
    suspend fun obtenerVencidas(
        fechaActual: Long
    ): List<MembresiaEntity>

    @Query("""
        SELECT * FROM membresias
        WHERE pendiente_sincronizacion = 1
    """)
    suspend fun obtenerPendientesSincronizacion(): List<MembresiaEntity>

    @Query("""
        UPDATE membresias
        SET pendiente_sincronizacion = 0
        WHERE id = :membresiaId
    """)
    suspend fun marcarComoSincronizada(
        membresiaId: String
    )
}
