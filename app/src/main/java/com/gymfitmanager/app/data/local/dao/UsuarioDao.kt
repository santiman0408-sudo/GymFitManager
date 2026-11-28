package com.gymfitmanager.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Transaction
import com.gymfitmanager.app.data.local.entity.UsuarioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UsuarioDao {

    // =====================================================
    // INSERTAR USUARIOS
    // =====================================================

    /**
     * Inserta un usuario nuevo.
     * ABORT evita reemplazar registros existentes y perder
     * relaciones con la tabla usuario_sedes.
     */
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(usuario: UsuarioEntity)

    /**
     * Inserta varios usuarios nuevos.
     * Si existe un conflicto, la operación se cancela.
     */
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertarTodos(usuarios: List<UsuarioEntity>)


    // =====================================================
    // ACTUALIZAR Y ELIMINAR USUARIOS
    // =====================================================

    /**
     * Actualiza un usuario existente sin eliminarlo.
     * Conserva las relaciones de usuario_sedes.
     */
    @Update
    suspend fun actualizar(usuario: UsuarioEntity): Int

    /**
     * Eliminación física.
     * Reservada para operaciones controladas después
     * de confirmar la eliminación remota.
     *
     * La clave foránea eliminará las relaciones de usuario_sedes.
     */
    @Delete
    suspend fun eliminar(usuario: UsuarioEntity): Int

    /**
     * Marca un usuario como eliminado.
     * No elimina físicamente el registro.
     */
    @Query("""
        UPDATE usuarios
        SET eliminado = 1,
            pendiente_sincronizacion = 1,
            fecha_actualizacion = :fechaActualizacion
        WHERE id = :usuarioId
          AND eliminado = 0
    """)
    suspend fun marcarComoEliminado(
        usuarioId: String,
        fechaActualizacion: Long = System.currentTimeMillis()
    ): Int


    // =====================================================
    // CONSULTAR USUARIOS
    // =====================================================

    @Query("""
        SELECT * FROM usuarios
        WHERE eliminado = 0
        ORDER BY correo ASC
    """)
    fun obtenerTodos(): Flow<List<UsuarioEntity>>

    @Query("""
        SELECT * FROM usuarios
        WHERE id = :usuarioId
          AND eliminado = 0
        LIMIT 1
    """)
    suspend fun obtenerPorId(
        usuarioId: String
    ): UsuarioEntity?

    @Query("""
        SELECT * FROM usuarios
        WHERE firebase_uid = :firebaseUid
          AND eliminado = 0
        LIMIT 1
    """)
    suspend fun obtenerPorFirebaseUid(
        firebaseUid: String
    ): UsuarioEntity?

    @Query("""
        SELECT * FROM usuarios
        WHERE correo = :correo
          AND eliminado = 0
        LIMIT 1
    """)
    suspend fun obtenerPorCorreo(
        correo: String
    ): UsuarioEntity?


    // =====================================================
    // CONSULTAR USUARIOS POR SEDE
    // =====================================================

    /**
     * Obtiene los usuarios asignados a una sede
     * mediante la tabla intermedia usuario_sedes.
     */
    @Query("""
        SELECT usuarios.*
        FROM usuarios
        INNER JOIN usuario_sedes
            ON usuarios.id = usuario_sedes.usuario_id
        WHERE usuario_sedes.sede_id = :sedeId
          AND usuarios.eliminado = 0
        ORDER BY usuarios.correo ASC
    """)
    fun obtenerPorSede(
        sedeId: String
    ): Flow<List<UsuarioEntity>>


    // =====================================================
    // CONTROL DE SINCRONIZACIÓN
    // =====================================================

    /**
     * Recupera todos los usuarios pendientes.
     * Incluye los usuarios marcados para eliminación.
     */
    @Query("""
        SELECT * FROM usuarios
        WHERE pendiente_sincronizacion = 1
    """)
    suspend fun obtenerPendientesSincronizacion(): List<UsuarioEntity>

    /**
     * Recupera los usuarios cuya eliminación
     * todavía debe enviarse a Firestore.
     */
    @Query("""
        SELECT * FROM usuarios
        WHERE eliminado = 1
          AND pendiente_sincronizacion = 1
    """)
    suspend fun obtenerPendientesEliminacion(): List<UsuarioEntity>

    /**
     * Confirma la sincronización únicamente si
     * el usuario no cambió durante el envío.
     */
    @Query("""
        UPDATE usuarios
        SET pendiente_sincronizacion = 0
        WHERE id = :usuarioId
          AND fecha_actualizacion = :fechaActualizacion
          AND pendiente_sincronizacion = 1
          AND eliminado = 0
    """)
    suspend fun marcarComoSincronizadoSiNoCambio(
        usuarioId: String,
        fechaActualizacion: Long
    ): Int

    /**
     * Elimina físicamente un usuario marcado como eliminado
     * únicamente si su fecha no cambió durante la operación.
     */
    @Query("""
        DELETE FROM usuarios
        WHERE id = :usuarioId
          AND eliminado = 1
          AND pendiente_sincronizacion = 1
          AND fecha_actualizacion = :fechaActualizacion
    """)
    suspend fun eliminarFisicamenteSiNoCambio(
        usuarioId: String,
        fechaActualizacion: Long
    ): Int
}
