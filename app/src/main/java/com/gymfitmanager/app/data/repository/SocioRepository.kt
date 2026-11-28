package com.gymfitmanager.app.data.repository

import com.gymfitmanager.app.data.local.dao.SocioDao
import com.gymfitmanager.app.data.local.entity.SocioEntity
import kotlinx.coroutines.flow.Flow

class SocioRepository(
    private val socioDao: SocioDao
) {

    // =====================================================
    // CONSULTAS
    // =====================================================

    fun obtenerTodos(): Flow<List<SocioEntity>> =
        socioDao.obtenerTodos()

    fun obtenerPorSede(
        sedeId: String
    ): Flow<List<SocioEntity>> =
        socioDao.obtenerPorSede(sedeId)

    fun obtenerActivosPorSede(
        sedeId: String
    ): Flow<List<SocioEntity>> =
        socioDao.obtenerActivosPorSede(sedeId)

    fun buscarPorSede(
        sedeId: String,
        busqueda: String
    ): Flow<List<SocioEntity>> =
        socioDao.buscarPorSede(sedeId, busqueda)

    suspend fun obtenerPorId(
        socioId: String
    ): SocioEntity? =
        socioDao.obtenerPorId(socioId)

    suspend fun obtenerPorDocumento(
        sedeId: String,
        documento: String
    ): SocioEntity? =
        socioDao.obtenerPorDocumento(sedeId, documento)

    // =====================================================
    // REGISTRO
    // =====================================================

    suspend fun insertar(socio: SocioEntity) {

        val existente = socioDao.obtenerPorDocumento(
            sedeId = socio.sedeId,
            documento = socio.documento
        )

        if (existente != null) {
            throw IllegalArgumentException(
                "Ya existe un socio con ese documento en esta sede."
            )
        }

        socioDao.insertar(
            socio.copy(
                eliminada = false,
                pendienteSincronizacion = true,
                fechaActualizacion = System.currentTimeMillis()
            )
        )
    }

    suspend fun insertarTodos(
        socios: List<SocioEntity>
    ) {
        socioDao.insertarTodos(
            socios.map { socio ->
                socio.copy(
                    eliminada = false,
                    pendienteSincronizacion = true,
                    fechaActualizacion = System.currentTimeMillis()
                )
            }
        )
    }

    // =====================================================
    // ACTUALIZACIÓN
    // =====================================================

    suspend fun actualizar(socio: SocioEntity) {

        val socioActual = socioDao.obtenerPorId(socio.id)
            ?: throw IllegalArgumentException(
                "No se encontró el socio que deseas actualizar."
            )

        if (socioActual.eliminada) {
            throw IllegalArgumentException(
                "No se puede actualizar un socio eliminado."
            )
        }

        val existente = socioDao.obtenerPorDocumento(
            sedeId = socio.sedeId,
            documento = socio.documento
        )

        if (existente != null && existente.id != socio.id) {
            throw IllegalArgumentException(
                "Otro socio de esta sede ya utiliza ese documento."
            )
        }

        socioDao.actualizar(
            socio.copy(
                eliminada = false,
                pendienteSincronizacion = true,
                fechaActualizacion = System.currentTimeMillis()
            )
        )
    }

    // =====================================================
    // ELIMINACIÓN LÓGICA
    // =====================================================

    /**
     * Marca un socio como eliminado en Room.
     *
     * El registro permanece almacenado para que el servicio
     * de sincronización pueda eliminarlo posteriormente
     * de Firestore.
     *
     * Devuelve true si se marcó correctamente.
     */
    suspend fun marcarComoEliminado(
        socioId: String
    ): Boolean {

        val socio = socioDao.obtenerPorId(socioId)
            ?: return false

        if (socio.eliminada) {
            return false
        }

        val resultado = socioDao.marcarComoEliminado(
            socioId = socioId,
            fechaActualizacion = System.currentTimeMillis()
        )

        return resultado > 0
    }

    /**
     * Conserva compatibilidad con llamadas anteriores.
     *
     * IMPORTANTE:
     * Este método ahora realiza una eliminación lógica,
     * no borra físicamente el registro.
     */
    suspend fun eliminarLocalmente(socio: SocioEntity) {
        marcarComoEliminado(socio.id)
    }

    // =====================================================
    // SINCRONIZACIÓN
    // =====================================================

    suspend fun obtenerPendientesSincronizacion(): List<SocioEntity> =
        socioDao.obtenerPendientesSincronizacion()

    suspend fun obtenerPendientesEliminacion(): List<SocioEntity> =
        socioDao.obtenerPendientesEliminacion()

    /**
     * Marca como sincronizado un registro normal,
     * siempre que no haya cambiado desde que comenzó
     * el envío a Firestore.
     */
    suspend fun marcarComoSincronizadoSiNoCambio(
        socioId: String,
        fechaActualizacion: Long
    ): Int =
        socioDao.marcarComoSincronizadoSiNoCambio(
            socioId = socioId,
            fechaActualizacion = fechaActualizacion
        )

    /**
     * Método conservado para compatibilidad con
     * el servicio de sincronización existente.
     */
    suspend fun marcarComoSincronizado(socioId: String) {
        socioDao.marcarComoSincronizado(socioId)
    }

    /**
     * Elimina físicamente el registro de Room.
     *
     * Este método solo debe ejecutarse después de que
     * Firestore confirme la eliminación del documento.
     */
    suspend fun confirmarEliminacionSincronizada(
        socioId: String
    ): Int =
        socioDao.eliminarFisicamente(socioId)
}
