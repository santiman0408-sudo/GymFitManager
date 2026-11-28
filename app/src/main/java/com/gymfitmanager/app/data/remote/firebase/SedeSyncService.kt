package com.gymfitmanager.app.data.remote.firebase

import com.gymfitmanager.app.data.local.entity.SedeEntity
import com.gymfitmanager.app.data.repository.SedeRepository

data class ResultadoSincronizacionSedes(
    val sedesGuardadas: Int,
    val sedesEliminadas: Int,
    val sedesDescargadas: Int
)

class SedeSyncService(
    private val sedeRepository: SedeRepository,
    private val firestoreManager: FirestoreManager = FirestoreManager()
) {

    companion object {
        private const val COLECCION_SEDES = "sedes"
    }

    /**
     * Ejecuta la sincronización bidireccional:
     * 1. Envía altas y modificaciones locales.
     * 2. Envía eliminaciones pendientes.
     * 3. Descarga sedes desde Firestore.
     * 4. Importa los registros en Room.
     */
    suspend fun sincronizar(): ResultadoSincronizacionSedes {

        var sedesGuardadas = 0
        var sedesEliminadas = 0
        var sedesDescargadas = 0

        // -------------------------------------------------
        // 1. ROOM -> FIRESTORE: altas y modificaciones
        // -------------------------------------------------

        val sedesPendientes =
            sedeRepository.obtenerPendientesSincronizacion()

        for (sede in sedesPendientes) {

            val datos = mapOf(
                "id" to sede.id,
                "nombre" to sede.nombre,
                "direccion" to sede.direccion,
                "telefono" to sede.telefono,
                "correo" to sede.correo,
                "activa" to sede.activa,
                "fechaCreacion" to sede.fechaCreacion,
                "fechaActualizacion" to sede.fechaActualizacion
            )

            firestoreManager.guardarDocumento(
                coleccion = COLECCION_SEDES,
                documentoId = sede.id,
                datos = datos
            )

            sedeRepository.marcarComoSincronizada(sede.id)

            sedesGuardadas++
        }

        // -------------------------------------------------
        // 2. ROOM -> FIRESTORE: eliminaciones pendientes
        // -------------------------------------------------

        val eliminacionesPendientes =
            sedeRepository.obtenerEliminadasPendientes()

        for (sede in eliminacionesPendientes) {

            firestoreManager.eliminarDocumento(
                coleccion = COLECCION_SEDES,
                documentoId = sede.id
            )

            sedeRepository.eliminarLocalmente(sede.id)

            sedesEliminadas++
        }

        // -------------------------------------------------
        // 3. FIRESTORE -> ROOM: descargar sedes
        // -------------------------------------------------

        val documentosRemotos =
            firestoreManager.obtenerColeccion(COLECCION_SEDES)

        val sedesRemotas = documentosRemotos.mapNotNull { datos ->

            convertirASedeEntity(datos)
        }

        // -------------------------------------------------
        // 4. ROOM: importar sin generar nuevos pendientes
        // -------------------------------------------------

        sedeRepository.importarDesdeFirestore(sedesRemotas)

        sedesDescargadas = sedesRemotas.size

        return ResultadoSincronizacionSedes(
            sedesGuardadas = sedesGuardadas,
            sedesEliminadas = sedesEliminadas,
            sedesDescargadas = sedesDescargadas
        )
    }

    /**
     * Convierte un documento de Firestore
     * en una entidad SedeEntity.
     */
    private fun convertirASedeEntity(
        datos: Map<String, Any>
    ): SedeEntity? {

        val id = datos["id"] as? String ?: return null
        val nombre = datos["nombre"] as? String ?: return null
        val direccion = datos["direccion"] as? String ?: return null

        val telefono = datos["telefono"] as? String ?: ""
        val correo = datos["correo"] as? String ?: ""

        val activa = datos["activa"] as? Boolean ?: true

        val fechaActual = System.currentTimeMillis()

        val fechaCreacion =
            (datos["fechaCreacion"] as? Number)?.toLong()
                ?: fechaActual

        val fechaActualizacion =
            (datos["fechaActualizacion"] as? Number)?.toLong()
                ?: fechaCreacion

        return SedeEntity(
            id = id,
            nombre = nombre,
            direccion = direccion,
            telefono = telefono,
            correo = correo,
            activa = activa,
            fechaCreacion = fechaCreacion,
            fechaActualizacion = fechaActualizacion,
            pendienteSincronizacion = false,
            eliminada = false
        )
    }
}
