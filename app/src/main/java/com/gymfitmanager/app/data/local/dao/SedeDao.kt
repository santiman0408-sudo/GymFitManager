package com.gymfitmanager.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.gymfitmanager.app.data.local.entity.SedeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SedeDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(sede: SedeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodas(sedes: List<SedeEntity>)

    @Update
    suspend fun actualizar(sede: SedeEntity)

    // Obtiene todas las sedes visibles.
    @Query("""
        SELECT * FROM sedes
        WHERE eliminada = 0
        ORDER BY nombre ASC
    """)
    fun obtenerTodas(): Flow<List<SedeEntity>>

    // Obtiene todos los registros locales, incluidos los eliminados.
    // Se utiliza internamente para reconciliar con Firestore.
    @Query("SELECT * FROM sedes")
    suspend fun obtenerTodasLocales(): List<SedeEntity>

    // Busca una sede por su identificador.
    @Query("""
        SELECT * FROM sedes
        WHERE id = :sedeId
        LIMIT 1
    """)
    suspend fun obtenerPorId(sedeId: String): SedeEntity?

    // Obtiene únicamente las sedes activas.
    @Query("""
        SELECT * FROM sedes
        WHERE activa = 1
        AND eliminada = 0
        ORDER BY nombre ASC
    """)
    fun obtenerActivas(): Flow<List<SedeEntity>>

    // Obtiene altas y modificaciones pendientes.
    @Query("""
        SELECT * FROM sedes
        WHERE pendiente_sincronizacion = 1
        AND eliminada = 0
    """)
    suspend fun obtenerPendientesSincronizacion(): List<SedeEntity>

    // Obtiene eliminaciones pendientes de enviar a Firestore.
    @Query("""
        SELECT * FROM sedes
        WHERE pendiente_sincronizacion = 1
        AND eliminada = 1
    """)
    suspend fun obtenerEliminadasPendientes(): List<SedeEntity>

    // Marca una sede como eliminada sin borrarla físicamente.
    @Query("""
        UPDATE sedes
        SET eliminada = 1,
            pendiente_sincronizacion = 1,
            fecha_actualizacion = :fechaActualizacion
        WHERE id = :sedeId
    """)
    suspend fun marcarComoEliminada(
        sedeId: String,
        fechaActualizacion: Long = System.currentTimeMillis()
    )

    // Marca una sede como sincronizada.
    @Query("""
        UPDATE sedes
        SET pendiente_sincronizacion = 0
        WHERE id = :sedeId
        AND eliminada = 0
    """)
    suspend fun marcarComoSincronizada(sedeId: String)

    // Elimina localmente después de completar el borrado remoto.
    @Query("""
        DELETE FROM sedes
        WHERE id = :sedeId
        AND eliminada = 1
        AND pendiente_sincronizacion = 1
    """)
    suspend fun eliminarLocalmente(sedeId: String)

    // Elimina un registro sincronizado que ya no existe en Firestore.
    @Query("""
        DELETE FROM sedes
        WHERE id = :sedeId
        AND pendiente_sincronizacion = 0
        AND eliminada = 0
    """)
    suspend fun eliminarSiNoExisteEnFirestore(sedeId: String)

    // Importa y reconcilia los registros con Firestore.
    // Conserva los cambios locales que todavía no se han sincronizado.
    @Transaction
    suspend fun importarDesdeFirestore(sedes: List<SedeEntity>) {

        // 1. Obtener los identificadores existentes en Firestore.
        val idsRemotos = sedes.map { it.id }.toSet()

        // 2. Importar o actualizar los registros remotos.
        for (sedeRemota in sedes) {

            val sedeLocal = obtenerPorId(sedeRemota.id)

            // No sobrescribir modificaciones locales pendientes.
            if (sedeLocal?.pendienteSincronizacion == true) {
                continue
            }

            // Importar como registro sincronizado.
            val sedeImportada = sedeRemota.copy(
                pendienteSincronizacion = false,
                eliminada = false
            )

            insertar(sedeImportada)
        }

        // 3. Buscar registros locales que ya no existen en Firestore.
        val sedesLocales = obtenerTodasLocales()

        for (sedeLocal in sedesLocales) {

            val noExisteEnFirestore = sedeLocal.id !in idsRemotos

            val estaSincronizada =
                !sedeLocal.pendienteSincronizacion

            val noEstaEliminada =
                !sedeLocal.eliminada

            // Eliminar únicamente registros sincronizados y obsoletos.
            if (
                noExisteEnFirestore &&
                estaSincronizada &&
                noEstaEliminada
            ) {
                eliminarSiNoExisteEnFirestore(sedeLocal.id)
            }
        }
    }

    // Método temporal de compatibilidad.
    // No utilizar para eliminaciones que deban sincronizarse.
    @Delete
    suspend fun eliminar(sede: SedeEntity)
}
