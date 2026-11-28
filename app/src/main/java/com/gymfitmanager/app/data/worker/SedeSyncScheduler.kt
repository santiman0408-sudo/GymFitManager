package com.gymfitmanager.app.data.worker

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

/**
 * Programa las tareas de sincronización de sedes.
 */
object SedeSyncScheduler {

    private const val TRABAJO_INMEDIATO =
        "gymfitmanager_sincronizacion_sedes"

    private const val TRABAJO_PERIODICO =
        "gymfitmanager_sincronizacion_periodica_sedes"

    /**
     * Restricción: el dispositivo debe tener conexión a Internet.
     */
    private val restriccionesRed = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()

    /**
     * Programa una sincronización para ejecutarse
     * tan pronto como se cumplan las restricciones.
     *
     * APPEND_OR_REPLACE permite agregar una ejecución
     * después de un trabajo pendiente o en ejecución.
     */
    fun programarSincronizacion(context: Context) {

        val solicitud = OneTimeWorkRequestBuilder<SedeSyncWorker>()
            .setConstraints(restriccionesRed)
            .setBackoffCriteria(
                androidx.work.BackoffPolicy.EXPONENTIAL,
                30,
                TimeUnit.SECONDS
            )
            .build()

        WorkManager.getInstance(context.applicationContext)
            .enqueueUniqueWork(
                TRABAJO_INMEDIATO,
                ExistingWorkPolicy.APPEND_OR_REPLACE,
                solicitud
            )
    }

    /**
     * Programa una sincronización periódica.
     *
     * WorkManager establece un intervalo mínimo
     * de 15 minutos para trabajos periódicos.
     */
    fun programarSincronizacionPeriodica(context: Context) {

        val solicitud = PeriodicWorkRequestBuilder<SedeSyncWorker>(
            15,
            TimeUnit.MINUTES
        )
            .setConstraints(restriccionesRed)
            .build()

        WorkManager.getInstance(context.applicationContext)
            .enqueueUniquePeriodicWork(
                TRABAJO_PERIODICO,
                ExistingPeriodicWorkPolicy.KEEP,
                solicitud
            )
    }
}
