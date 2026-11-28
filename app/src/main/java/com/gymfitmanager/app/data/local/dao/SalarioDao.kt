package com.gymfitmanager.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.gymfitmanager.app.data.local.entity.SalarioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SalarioDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(salario: SalarioEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(salarios: List<SalarioEntity>)

    @Update
    suspend fun actualizar(salario: SalarioEntity)

    @Delete
    suspend fun eliminar(salario: SalarioEntity)

    @Query("""
        SELECT * FROM salarios
        ORDER BY periodo DESC
    """)
    fun obtenerTodos(): Flow<List<SalarioEntity>>

    @Query("""
        SELECT * FROM salarios
        WHERE id = :salarioId
        LIMIT 1
    """)
    suspend fun obtenerPorId(salarioId: String): SalarioEntity?

    @Query("""
        SELECT * FROM salarios
        WHERE sede_id = :sedeId
        ORDER BY periodo DESC
    """)
    fun obtenerPorSede(
        sedeId: String
    ): Flow<List<SalarioEntity>>

    @Query("""
        SELECT * FROM salarios
        WHERE usuario_id = :usuarioId
        ORDER BY periodo DESC
    """)
    fun obtenerPorUsuario(
        usuarioId: String
    ): Flow<List<SalarioEntity>>

    @Query("""
        SELECT * FROM salarios
        WHERE sede_id = :sedeId
        AND usuario_id = :usuarioId
        ORDER BY periodo DESC
    """)
    fun obtenerPorSedeYUsuario(
        sedeId: String,
        usuarioId: String
    ): Flow<List<SalarioEntity>>

    @Query("""
        SELECT * FROM salarios
        WHERE pendiente_sincronizacion = 1
    """)
    suspend fun obtenerPendientesSincronizacion():
            List<SalarioEntity>

    @Query("""
        UPDATE salarios
        SET pendiente_sincronizacion = 0
        WHERE id = :salarioId
    """)
    suspend fun marcarComoSincronizado(
        salarioId: String
    )
}
