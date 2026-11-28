package com.gymfitmanager.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.gymfitmanager.app.data.local.entity.SocioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SocioDao {

    // =====================================================
    // OPERACIONES LOCALES
    // =====================================================

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(socio: SocioEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(socios: List<SocioEntity>)

    @Update
    suspend fun actualizar(socio: SocioEntity)

    @Delete
    suspend fun eliminar(socio: SocioEntity)

    // =====================================================
    // ELIMINACIÓN LÓGICA
    // =====================================================

    @Query("""
        UPDATE socios
        SET
            eliminada = 1,
            pendiente_sincronizacion = 1,
            fecha_actualizacion = :fechaActualizacion
        WHERE id = :socioId
        AND eliminada = 0
    """)
    suspend fun marcarComoEliminado(
        socioId: String,
        fechaActualizacion: Long
    ): Int

    @Query("""
        SELECT * FROM socios
        WHERE eliminada = 1
        AND pendiente_sincronizacion = 1
    """)
    suspend fun obtenerPendientesEliminacion(): List<SocioEntity>

    @Query("""
        DELETE FROM socios
        WHERE id = :socioId
        AND eliminada = 1
    """)
    suspend fun eliminarFisicamente(socioId: String): Int

    // =====================================================
    // CONSULTAS GENERALES
    // =====================================================

    @Query("""
        SELECT * FROM socios
        WHERE eliminada = 0
        ORDER BY apellidos ASC, nombres ASC
    """)
    fun obtenerTodos(): Flow<List<SocioEntity>>

    @Query("""
        SELECT * FROM socios
        WHERE id = :socioId
        LIMIT 1
    """)
    suspend fun obtenerPorId(socioId: String): SocioEntity?

    @Query("""
        SELECT * FROM socios
        WHERE sede_id = :sedeId
        AND eliminada = 0
        ORDER BY apellidos ASC, nombres ASC
    """)
    fun obtenerPorSede(sedeId: String): Flow<List<SocioEntity>>

    @Query("""
        SELECT * FROM socios
        WHERE sede_id = :sedeId
        AND estado = 'ACTIVO'
        AND eliminada = 0
        ORDER BY apellidos ASC, nombres ASC
    """)
    fun obtenerActivosPorSede(sedeId: String): Flow<List<SocioEntity>>

    @Query("""
        SELECT * FROM socios
        WHERE sede_id = :sedeId
        AND eliminada = 0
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
    ): Flow<List<SocioEntity>>

    @Query("""
        SELECT * FROM socios
        WHERE sede_id = :sedeId
        AND documento = :documento
        LIMIT 1
    """)
    suspend fun obtenerPorDocumento(
        sedeId: String,
        documento: String
    ): SocioEntity?

    // =====================================================
    // SINCRONIZACIÓN
    // =====================================================

    @Query("""
        SELECT * FROM socios
        WHERE pendiente_sincronizacion = 1
    """)
    suspend fun obtenerPendientesSincronizacion(): List<SocioEntity>

    /**
     * Marca como sincronizado solamente si el registro
     * conserva la misma fecha de actualización.
     *
     * No limpia la marca de una eliminación pendiente.
     */
    @Query("""
        UPDATE socios
        SET pendiente_sincronizacion = 0
        WHERE id = :socioId
        AND fecha_actualizacion = :fechaActualizacion
        AND pendiente_sincronizacion = 1
        AND eliminada = 0
    """)
    suspend fun marcarComoSincronizadoSiNoCambio(
        socioId: String,
        fechaActualizacion: Long
    ): Int

    /**
     * Método de compatibilidad para registros normales.
     * No debe utilizarse para confirmar eliminaciones.
     */
    @Query("""
        UPDATE socios
        SET pendiente_sincronizacion = 0
        WHERE id = :socioId
        AND eliminada = 0
    """)
    suspend fun marcarComoSincronizado(socioId: String)

    // =====================================================
    // IMPORTACIÓN DESDE FIRESTORE
    // =====================================================

    /**
     * Inserta un socio descargado desde Firestore.
     * IGNORE evita reemplazar registros existentes o
     * provocar conflictos con la clave única de la sede.
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarDesdeFirestore(socio: SocioEntity): Long

    /**
     * Actualiza los campos sincronizables.
     *
     * Conserva la fotografía local y no modifica registros
     * con cambios pendientes o eliminaciones locales.
     */
    @Query("""
        UPDATE socios
        SET
            sede_id = :sedeId,
            nombres = :nombres,
            apellidos = :apellidos,
            documento = :documento,
            telefono = :telefono,
            correo = :correo,
            fechaNacimiento = :fechaNacimiento,
            direccion = :direccion,
            estado = :estado,
            fecha_registro = :fechaRegistro,
            fecha_actualizacion = :fechaActualizacion,
            pendiente_sincronizacion = 0
        WHERE id = :id
        AND pendiente_sincronizacion = 0
        AND eliminada = 0
        AND fecha_actualizacion < :fechaActualizacion
    """)
    suspend fun actualizarDesdeFirestore(
        id: String,
        sedeId: String,
        nombres: String,
        apellidos: String,
        documento: String,
        telefono: String,
        correo: String,
        fechaNacimiento: String?,
        direccion: String,
        estado: String,
        fechaRegistro: Long,
        fechaActualizacion: Long
    ): Int

    /**
     * Importación transaccional desde Firestore:
     *
     * 1. Inserta socios que no existen localmente.
     * 2. Conserva los registros con cambios locales pendientes.
     * 3. No recupera registros marcados para eliminación.
     * 4. Actualiza únicamente cuando la versión remota
     *    es más reciente.
     * 5. Evita duplicados por sede y documento.
     */
    @Transaction
    suspend fun importarDesdeFirestore(
        socios: List<SocioEntity>
    ) {
        for (remoto in socios) {

            val socioLocal = obtenerPorId(remoto.id)

            if (socioLocal == null) {

                val duplicado = obtenerPorDocumento(
                    remoto.sedeId,
                    remoto.documento
                )

                if (duplicado == null) {
                    insertarDesdeFirestore(
                        remoto.copy(
                            fotoLocalPath = null,
                            eliminada = false,
                            pendienteSincronizacion = false
                        )
                    )
                }

            } else if (
                !socioLocal.pendienteSincronizacion &&
                !socioLocal.eliminada &&
                remoto.fechaActualizacion > socioLocal.fechaActualizacion
            ) {

                val duplicado = obtenerPorDocumento(
                    remoto.sedeId,
                    remoto.documento
                )

                if (duplicado == null || duplicado.id == remoto.id) {

                    actualizarDesdeFirestore(
                        id = remoto.id,
                        sedeId = remoto.sedeId,
                        nombres = remoto.nombres,
                        apellidos = remoto.apellidos,
                        documento = remoto.documento,
                        telefono = remoto.telefono,
                        correo = remoto.correo,
                        fechaNacimiento = remoto.fechaNacimiento,
                        direccion = remoto.direccion,
                        estado = remoto.estado,
                        fechaRegistro = remoto.fechaRegistro,
                        fechaActualizacion = remoto.fechaActualizacion
                    )
                }
            }
        }
    }
}
