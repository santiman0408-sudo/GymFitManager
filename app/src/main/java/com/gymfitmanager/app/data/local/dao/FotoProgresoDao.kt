package com.gymfitmanager.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.gymfitmanager.app.data.local.entity.FotoProgresoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FotoProgresoDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(foto: FotoProgresoEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodas(fotos: List<FotoProgresoEntity>)

    @Update
    suspend fun actualizar(foto: FotoProgresoEntity)

    @Delete
    suspend fun eliminar(foto: FotoProgresoEntity)

    @Query("""
        SELECT * FROM fotos_progreso
        ORDER BY fecha_registro DESC
    """)
    fun obtenerTodas(): Flow<List<FotoProgresoEntity>>

    @Query("""
        SELECT * FROM fotos_progreso
        WHERE id = :fotoId
        LIMIT 1
    """)
    suspend fun obtenerPorId(fotoId: String): FotoProgresoEntity?

    @Query("""
        SELECT * FROM fotos_progreso
        WHERE sede_id = :sedeId
        ORDER BY fecha_registro DESC
    """)
    fun obtenerPorSede(
        sedeId: String
    ): Flow<List<FotoProgresoEntity>>

    @Query("""
        SELECT * FROM fotos_progreso
        WHERE socio_id = :socioId
        ORDER BY fecha_registro DESC
    """)
    fun obtenerPorSocio(
        socioId: String
    ): Flow<List<FotoProgresoEntity>>

    @Query("""
        SELECT * FROM fotos_progreso
        WHERE progreso_id = :progresoId
        ORDER BY fecha_registro DESC
    """)
    fun obtenerPorProgreso(
        progresoId: String
    ): Flow<List<FotoProgresoEntity>>

    @Query("""
        SELECT * FROM fotos_progreso
        WHERE pendiente_sincronizacion = 1
    """)
    suspend fun obtenerPendientesSincronizacion():
            List<FotoProgresoEntity>

    @Query("""
        UPDATE fotos_progreso
        SET pendiente_sincronizacion = 0
        WHERE id = :fotoId
    """)
    suspend fun marcarComoSincronizada(fotoId: String)
}
