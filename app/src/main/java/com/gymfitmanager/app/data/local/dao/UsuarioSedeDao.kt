package com.gymfitmanager.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.gymfitmanager.app.data.local.entity.UsuarioSedeEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO encargado de administrar las asignaciones
 * entre usuarios y sedes.
 */
@Dao
interface UsuarioSedeDao {

    /**
     * Asigna un usuario a una sede.
     *
     * Si la asignación ya existe, no genera duplicados.
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun asignarSede(
        asignacion: UsuarioSedeEntity
    )

    /**
     * Asigna un usuario a varias sedes.
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun asignarVariasSedes(
        asignaciones: List<UsuarioSedeEntity>
    )

    /**
     * Obtiene todas las sedes asignadas a un usuario.
     */
    @Query("""
        SELECT * FROM usuario_sedes
        WHERE usuario_id = :usuarioId
        ORDER BY sede_id ASC
    """)
    fun obtenerSedesDeUsuario(
        usuarioId: String
    ): Flow<List<UsuarioSedeEntity>>

    /**
     * Obtiene todos los usuarios asignados a una sede.
     */
    @Query("""
        SELECT * FROM usuario_sedes
        WHERE sede_id = :sedeId
        ORDER BY usuario_id ASC
    """)
    fun obtenerUsuariosDeSede(
        sedeId: String
    ): Flow<List<UsuarioSedeEntity>>

    /**
     * Obtiene las asignaciones de un usuario.
     */
    @Query("""
        SELECT * FROM usuario_sedes
        WHERE usuario_id = :usuarioId
    """)
    suspend fun obtenerAsignacionesDeUsuario(
        usuarioId: String
    ): List<UsuarioSedeEntity>

    /**
     * Retira la asignación de un usuario a una sede.
     */
    @Query("""
        DELETE FROM usuario_sedes
        WHERE usuario_id = :usuarioId
        AND sede_id = :sedeId
    """)
    suspend fun retirarAsignacion(
        usuarioId: String,
        sedeId: String
    )

    /**
     * Retira todas las asignaciones de un usuario.
     */
    @Query("""
        DELETE FROM usuario_sedes
        WHERE usuario_id = :usuarioId
    """)
    suspend fun retirarTodasLasAsignaciones(
        usuarioId: String
    )

    /**
     * Comprueba si un usuario está asignado a una sede.
     */
    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM usuario_sedes
            WHERE usuario_id = :usuarioId
            AND sede_id = :sedeId
        )
    """)
    suspend fun existeAsignacion(
        usuarioId: String,
        sedeId: String
    ): Boolean
}
