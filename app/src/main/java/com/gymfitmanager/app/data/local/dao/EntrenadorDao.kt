package com.gymfitmanager.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.gymfitmanager.app.data.local.entity.EntrenadorEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EntrenadorDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(entrenador: EntrenadorEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(entrenadores: List<EntrenadorEntity>)

    @Update
    suspend fun actualizar(entrenador: EntrenadorEntity)

    @Delete
    suspend fun eliminar(entrenador: EntrenadorEntity)

    @Query("""
        SELECT * FROM entrenadores
        ORDER BY apellidos ASC, nombres ASC
    """)
    fun obtenerTodos(): Flow<List<EntrenadorEntity>>

    @Query("""
        SELECT * FROM entrenadores
        WHERE id = :entrenadorId
        LIMIT 1
    """)
    suspend fun obtenerPorId(entrenadorId: String): EntrenadorEntity?

    @Query("""
        SELECT * FROM entrenadores
        WHERE sede_id = :sedeId
        ORDER BY apellidos ASC, nombres ASC
    """)
    fun obtenerPorSede(sedeId: String): Flow<List<EntrenadorEntity>>

    @Query("""
        SELECT * FROM entrenadores
        WHERE sede_id = :sedeId
        AND estado = 'ACTIVO'
        ORDER BY apellidos ASC, nombres ASC
    """)
    fun obtenerActivosPorSede(
        sedeId: String
    ): Flow<List<EntrenadorEntity>>

    @Query("""
        SELECT * FROM entrenadores
        WHERE sede_id = :sedeId
        AND (
            nombres LIKE '%' || :busqueda || '%'
            OR apellidos LIKE '%' || :busqueda || '%'
            OR documento LIKE '%' || :busqueda || '%'
        )
        ORDER BY apellidos ASC, nombres ASC
    """)
    fun buscarPorSede(
        sedeId: String,
        busqueda: String
    ): Flow<List<EntrenadorEntity>>

    @Query("""
        SELECT * FROM entrenadores
        WHERE sede_id = :sedeId
        AND documento = :documento
        LIMIT 1
    """)
    suspend fun obtenerPorDocumento(
        sedeId: String,
        documento: String
    ): EntrenadorEntity?

    @Query("""
        SELECT * FROM entrenadores
        WHERE pendiente_sincronizacion = 1
    """)
    suspend fun obtenerPendientesSincronizacion(): List<EntrenadorEntity>

    @Query("""
        UPDATE entrenadores
        SET pendiente_sincronizacion = 0
        WHERE id = :entrenadorId
    """)
    suspend fun marcarComoSincronizado(entrenadorId: String)
}
