package com.gymfitmanager.app.data.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.gymfitmanager.app.data.local.database.DatabaseProvider
import com.gymfitmanager.app.data.remote.firebase.SedeSyncService
import com.gymfitmanager.app.data.repository.SedeRepository
import kotlinx.coroutines.CancellationException

class SedeSyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    companion object {
        private const val TAG = "SedeSyncWorker"

        const val KEY_SEDES_GUARDADAS = "sedes_guardadas"
        const val KEY_SEDES_ELIMINADAS = "sedes_eliminadas"
        const val KEY_SEDES_DESCARGADAS = "sedes_descargadas"
    }

    override suspend fun doWork(): Result {

        return try {

            Log.d(TAG, "Iniciando sincronización bidireccional de sedes")

            val database = DatabaseProvider.getDatabase(
                applicationContext
            )

            val sedeRepository = SedeRepository(
                database.sedeDao()
            )

            val syncService = SedeSyncService(
                sedeRepository = sedeRepository
            )

            val resultado = syncService.sincronizar()

            Log.d(
                TAG,
                "Sincronización completada. " +
                        "Guardadas: ${resultado.sedesGuardadas}, " +
                        "Eliminadas: ${resultado.sedesEliminadas}, " +
                        "Descargadas: ${resultado.sedesDescargadas}"
            )

            Result.success(
                workDataOf(
                    KEY_SEDES_GUARDADAS to resultado.sedesGuardadas,
                    KEY_SEDES_ELIMINADAS to resultado.sedesEliminadas,
                    KEY_SEDES_DESCARGADAS to resultado.sedesDescargadas
                )
            )

        } catch (exception: CancellationException) {

            throw exception

        } catch (exception: Exception) {

            Log.e(
                TAG,
                "Error durante la sincronización de sedes",
                exception
            )

            Result.retry()
        }
    }
}
