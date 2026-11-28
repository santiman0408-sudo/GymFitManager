package com.gymfitmanager.app.data.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.gymfitmanager.app.data.local.database.DatabaseProvider
import com.gymfitmanager.app.data.remote.firebase.SocioSyncService
import kotlinx.coroutines.CancellationException

/**
 * Worker encargado de ejecutar la sincronización
 * de socios entre Room y Firebase Firestore.
 */
class SocioSyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    companion object {
        private const val TAG = "SocioSyncWorker"

        const val KEY_SOCIOS_GUARDADOS = "socios_guardados"
        const val KEY_SOCIOS_DESCARGADOS = "socios_descargados"
        const val KEY_SOCIOS_PENDIENTES = "socios_pendientes"
    }

    override suspend fun doWork(): Result {

        return try {

            Log.d(TAG, "Iniciando sincronización de socios")

            // Obtener la base de datos local.
            val database = DatabaseProvider.getDatabase(
                applicationContext
            )

            // Obtener el DAO de socios.
            val socioDao = database.socioDao()

            // Crear el servicio de sincronización.
            val socioSyncService = SocioSyncService(
                socioDao = socioDao
            )

            // Ejecutar sincronización.
            val resultado = socioSyncService.sincronizar()

            Log.d(
                TAG,
                """
                Sincronización de socios completada.
                Guardados: ${resultado.sociosGuardados}
                Descargados: ${resultado.sociosDescargados}
                Pendientes: ${resultado.sociosPendientes}
                """.trimIndent()
            )

            // Entregar resultados a WorkManager.
            val datosSalida = androidx.work.workDataOf(
                KEY_SOCIOS_GUARDADOS to resultado.sociosGuardados,
                KEY_SOCIOS_DESCARGADOS to resultado.sociosDescargados,
                KEY_SOCIOS_PENDIENTES to resultado.sociosPendientes
            )

            Result.success(datosSalida)

        } catch (e: CancellationException) {

            // No ocultar la cancelación del trabajo.
            throw e

        } catch (e: Exception) {

            Log.e(
                TAG,
                "Error durante la sincronización de socios",
                e
            )

            // Solicitar un nuevo intento.
            Result.retry()
        }
    }
}
