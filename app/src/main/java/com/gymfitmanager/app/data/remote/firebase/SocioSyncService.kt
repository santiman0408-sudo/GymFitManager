package com.gymfitmanager.app.data.remote.firebase

import android.util.Log
import com.gymfitmanager.app.data.local.dao.SocioDao
import com.gymfitmanager.app.data.local.entity.SocioEntity
import kotlinx.coroutines.CancellationException

/**
 * Resultado de la sincronización de socios.
 */
data class SocioSyncResult(
    val sociosGuardados: Int,
    val sociosDescargados: Int,
    val sociosPendientes: Int
)

/**
 * Servicio encargado de sincronizar los socios
 * entre Room y Firebase Firestore.
 *
 * En esta etapa permite la sincronización de
 * usuarios con rol ADMIN_GENERAL.
 *
 * Las fotografías y los indicadores locales
 * de sincronización nunca se envían a Firestore.
 */
class SocioSyncService(
    private val socioDao: SocioDao,
    private val firestoreManager: FirestoreManager = FirestoreManager(),
    private val firebaseAuthManager: FirebaseAuthManager = FirebaseAuthManager()
) {

    companion object {
        private const val TAG = "SocioSyncService"
        private const val COLECCION_SOCIOS = "socios"
        private const val COLECCION_USUARIOS = "usuarios"
        private const val ROL_ADMIN_GENERAL = "ADMIN_GENERAL"
    }

    /**
     * Comprueba que exista una sesión autenticada
     * y que el documento de Firestore corresponda
     * a un usuario activo con rol ADMIN_GENERAL.
     */
    private suspend fun validarAdministradorGeneral() {

        val usuarioAutenticado =
            firebaseAuthManager.obtenerUsuarioActual()
                ?: throw SecurityException(
                    "No existe una sesión autenticada en Firebase."
                )

        val uid = usuarioAutenticado.uid

        val datosUsuario = firestoreManager.obtenerDocumento(
            coleccion = COLECCION_USUARIOS,
            documentoId = uid
        ) ?: throw SecurityException(
            "No existe el documento del usuario autenticado en Firestore."
        )

        val uidDocumento = datosUsuario["uid"] as? String

        if (uidDocumento != uid) {
            throw SecurityException(
                "El UID del documento no coincide con el usuario autenticado."
            )
        }

        val activo = datosUsuario["activo"] as? Boolean ?: false

        if (!activo) {
            throw SecurityException(
                "El usuario no está activo. No puede sincronizar socios."
            )
        }

        val rol = datosUsuario["rol"] as? String

        if (rol != ROL_ADMIN_GENERAL) {
            throw SecurityException(
                "Esta versión de sincronización requiere el rol ADMIN_GENERAL. Rol encontrado: $rol"
            )
        }

        Log.d(
            TAG,
            "Usuario autorizado: $uid - $rol"
        )
    }

    /**
     * Ejecuta la sincronización completa.
     */
    suspend fun sincronizar(): SocioSyncResult {

        var sociosGuardados = 0
        var sociosDescargados = 0

        try {

            Log.d(TAG, "Iniciando sincronización de socios")

            // =================================================
            // 1. VALIDAR USUARIO AUTENTICADO
            // =================================================

            validarAdministradorGeneral()

            // =================================================
            // 2. PROCESAR ELIMINACIONES PENDIENTES
            // =================================================

            val pendientesEliminacion =
                socioDao.obtenerPendientesEliminacion()

            for (socio in pendientesEliminacion) {

                Log.d(
                    TAG,
                    "Eliminando socio de Firestore: ${socio.id}"
                )

                // Espera la confirmación de Firestore.
                firestoreManager.eliminarDocumento(
                    coleccion = COLECCION_SOCIOS,
                    documentoId = socio.id
                )

                // Solo después de confirmar el borrado remoto
                // se elimina físicamente el registro local.
                socioDao.eliminarFisicamente(socio.id)

                Log.d(
                    TAG,
                    "Socio eliminado correctamente: ${socio.id}"
                )
            }

            // =================================================
            // 3. ENVIAR ALTAS Y MODIFICACIONES
            // =================================================

            val pendientes =
                socioDao.obtenerPendientesSincronizacion()

            val sociosParaGuardar = pendientes.filter {
                !it.eliminada
            }

            for (socio in sociosParaGuardar) {

                Log.d(
                    TAG,
                    "Enviando socio a Firestore: ${socio.id}"
                )

                val datos = mapOf(
                    "id" to socio.id,
                    "sedeId" to socio.sedeId,
                    "nombres" to socio.nombres,
                    "apellidos" to socio.apellidos,
                    "documento" to socio.documento,
                    "telefono" to socio.telefono,
                    "correo" to socio.correo,
                    "fechaNacimiento" to (socio.fechaNacimiento ?: ""),
                    "direccion" to socio.direccion,
                    "estado" to socio.estado,
                    "fechaRegistro" to socio.fechaRegistro,
                    "fechaActualizacion" to socio.fechaActualizacion
                )

                firestoreManager.guardarDocumento(
                    coleccion = COLECCION_SOCIOS,
                    documentoId = socio.id,
                    datos = datos
                )

                // Evita limpiar la marca de sincronización
                // si el socio cambió durante el envío.
                socioDao.marcarComoSincronizadoSiNoCambio(
                    socioId = socio.id,
                    fechaActualizacion = socio.fechaActualizacion
                )

                sociosGuardados++

                Log.d(
                    TAG,
                    "Socio enviado correctamente: ${socio.id}"
                )
            }

            // =================================================
            // 4. DESCARGAR SOCIOS DESDE FIRESTORE
            // =================================================

            Log.d(
                TAG,
                "Descargando socios desde Firestore"
            )

            val documentosRemotos =
                firestoreManager.obtenerColeccion(COLECCION_SOCIOS)

            val sociosRemotos = documentosRemotos.mapNotNull {
                convertirDocumentoASocio(it)
            }

            // Importación transaccional en Room.
            // Conserva las modificaciones locales pendientes
            // y las fotografías guardadas en cada dispositivo.
            socioDao.importarDesdeFirestore(sociosRemotos)

            sociosDescargados = sociosRemotos.size

            // =================================================
            // 5. CONTABILIZAR OPERACIONES PENDIENTES
            // =================================================

            val pendientesRestantes =
                socioDao.obtenerPendientesSincronizacion()

            val resultado = SocioSyncResult(
                sociosGuardados = sociosGuardados,
                sociosDescargados = sociosDescargados,
                sociosPendientes = pendientesRestantes.size
            )

            Log.d(
                TAG,
                """
                Sincronización finalizada.
                Guardados: ${resultado.sociosGuardados}
                Descargados: ${resultado.sociosDescargados}
                Pendientes: ${resultado.sociosPendientes}
                """.trimIndent()
            )

            return resultado

        } catch (e: CancellationException) {

            // No ocultar la cancelación de WorkManager.
            throw e

        } catch (e: Exception) {

            Log.e(
                TAG,
                "Error durante la sincronización de socios",
                e
            )

            // El Worker recibirá la excepción y ejecutará
            // Result.retry() para solicitar otro intento.
            throw e
        }
    }

    /**
     * Convierte un documento de Firestore en SocioEntity.
     */
    private fun convertirDocumentoASocio(
        datos: Map<String, Any>
    ): SocioEntity? {

        val id = datos["id"] as? String ?: return null
        val sedeId = datos["sedeId"] as? String ?: return null
        val nombres = datos["nombres"] as? String ?: return null
        val apellidos = datos["apellidos"] as? String ?: return null
        val documento = datos["documento"] as? String ?: return null

        val fechaRegistro =
            (datos["fechaRegistro"] as? Number)?.toLong() ?: 0L

        val fechaActualizacion =
            (datos["fechaActualizacion"] as? Number)?.toLong()
                ?: fechaRegistro

        return SocioEntity(
            id = id,
            sedeId = sedeId,
            nombres = nombres,
            apellidos = apellidos,
            documento = documento,
            telefono = datos["telefono"] as? String ?: "",
            correo = datos["correo"] as? String ?: "",
            fechaNacimiento = datos["fechaNacimiento"] as? String,
            direccion = datos["direccion"] as? String ?: "",
            fotoLocalPath = null,
            estado = datos["estado"] as? String ?: "ACTIVO",
            fechaRegistro = fechaRegistro,
            fechaActualizacion = fechaActualizacion,
            eliminada = false,
            pendienteSincronizacion = false
        )
    }
}
