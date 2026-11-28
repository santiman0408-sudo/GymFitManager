package com.gymfitmanager.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.gymfitmanager.app.data.local.entity.EjercicioRutinaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EjercicioRutinaDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(ejercicio: EjercicioRutinaEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(ejercicios: List<EjercicioRutinaEntity>)

    @Update
    suspend fun actualizar(ejercicio: EjercicioRutinaEntity)

    @Delete
    suspend fun eliminar(ejercicio: EjercicioRutinaEntity)

    @Query("""
        SELECT * FROM ejercicios_rutina
        ORDER BY orden ASC
    """)
    fun obtenerTodos(): Flow<List<EjercicioRutinaEntity>>

    @Query("""
        SELECT * FROM ejercicios_rutina
        WHERE id = :ejercicioId
        LIMIT 1
    """)
    suspend fun obtenerPorId(
        ejercicioId: String
    ): EjercicioRutinaEntity?

    @Query("""
        SELECT * FROM ejercicios_rutina
        WHERE rutina_id = :rutinaId
        ORDER BY orden ASC
    """)
    fun obtenerPorRutina(
        rutinaId: String
    ): Flow<List<EjercicioRutinaEntity>>

    @Query("""
        SELECT * FROM ejercicios_rutina
        WHERE grupo_muscular = :grupoMuscular
        ORDER BY nombre ASC
    """)
    fun obtenerPorGrupoMuscular(
        grupoMuscular: String
    ): Flow<List<EjercicioRutinaEntity>>

    @Query("""
        SELECT * FROM ejercicios_rutina
        WHERE rutina_id = :rutinaId
        AND nombre LIKE '%' || :busqueda || '%'
        ORDER BY orden ASC
    """)
    fun buscarPorRutina(
        rutinaId: String,
        busqueda: String
    ): Flow<List<EjercicioRutinaEntity>>

    @Query("""
        DELETE FROM ejercicios_rutina
        WHERE rutina_id = :rutinaId
    """)
    suspend fun eliminarPorRutina(rutinaId: String)

    @Query("""
        SELECT * FROM ejercicios_rutina
        WHERE pendiente_sincronizacion = 1
    """)
    suspend fun obtenerPendientesSincronizacion(): List<EjercicioRutinaEntity>

    @Query("""
        UPDATE ejercicios_rutina
        SET pendiente_sincronizacion = 0
        WHERE id = :ejercicioId
    """)
    suspend fun marcarComoSincronizado(
        ejercicioId: String
    )
}
