package com.gymfitmanager.app.data.repository

import com.gymfitmanager.app.data.local.dao.SedeDao
import com.gymfitmanager.app.data.local.entity.SedeEntity
import kotlinx.coroutines.flow.Flow

class SedeRepository(
    private val sedeDao: SedeDao
) {

    // Obtiene todas las sedes disponibles.
    fun obtenerTodas(): Flow<List<SedeEntity>> {
        return sedeDao.obtenerTodas()
    }

    // Obtiene únicamente las sedes activas.
    fun obtenerActivas(): Flow<List<SedeEntity>> {
        return sedeDao.obtenerActivas()
    }

    // Busca una sede por su identificador.
    suspend fun obtenerPorId(id: String): SedeEntity? {
        return sedeDao.obtenerPorId(id)
    }

    // Inserta una nueva sede con sincronización pendiente.
    suspend fun insertar(sede: SedeEntity) {

        val nuevaSede = sede.copy(
            pendienteSincronizacion = true,
            eliminada = false,
            fechaActualizacion = System.currentTimeMillis()
        )

        sedeDao.insertar(nuevaSede)
    }

    // Inserta varias sedes como operaciones locales pendientes.
    suspend fun insertarTodas(sedes: List<SedeEntity>) {

        val nuevasSedes = sedes.map { sede ->
            sede.copy(
                pendienteSincronizacion = true,
                eliminada = false,
                fechaActualizacion = System.currentTimeMillis()
            )
        }

        sedeDao.insertarTodas(nuevasSedes)
    }

    // Actualiza una sede y la marca como pendiente.
    suspend fun actualizar(sede: SedeEntity) {

        if (sede.eliminada) return

        val sedeActualizada = sede.copy(
            fechaActualizacion = System.currentTimeMillis(),
            pendienteSincronizacion = true
        )

        sedeDao.actualizar(sedeActualizada)
    }

    // Marca una sede para eliminación lógica.
    suspend fun eliminar(sede: SedeEntity) {

        val sedeActual = sedeDao.obtenerPorId(sede.id) ?: return

        if (sedeActual.eliminada) return

        sedeDao.marcarComoEliminada(
            sedeId = sede.id,
            fechaActualizacion = System.currentTimeMillis()
        )
    }

    // Obtiene las sedes pendientes de creación o actualización.
    suspend fun obtenerPendientesSincronizacion(): List<SedeEntity> {
        return sedeDao.obtenerPendientesSincronizacion()
    }

    // Obtiene las sedes pendientes de eliminación remota.
    suspend fun obtenerEliminadasPendientes(): List<SedeEntity> {
        return sedeDao.obtenerEliminadasPendientes()
    }

    // Marca una sede como sincronizada.
    suspend fun marcarComoSincronizada(id: String) {
        sedeDao.marcarComoSincronizada(id)
    }

    // Elimina físicamente una sede después de sincronizar su eliminación.
    suspend fun eliminarLocalmente(id: String) {
        sedeDao.eliminarLocalmente(id)
    }

    // Importa y reconcilia las sedes descargadas desde Firestore.
    // También procesa listas vacías para detectar eliminaciones remotas.
    suspend fun importarDesdeFirestore(sedes: List<SedeEntity>) {
        sedeDao.importarDesdeFirestore(sedes)
    }
}
