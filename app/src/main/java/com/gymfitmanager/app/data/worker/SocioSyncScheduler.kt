package com.gymfitmanager.app.data.worker

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

/**
 * Programa las tareas de sincronización de socios
 * entre Room y Firebase Firestore.
 */
object SocioSyncScheduler {

    private const val TRABAJO_INMEDIATO =
        "gymfitmanager_sincronizacion_socios"

    private const val TRABAJO_PERIODICO =
        "gymfitmanager_sincronizacion_periodica_socios"

    /**
     * El dispositivo debe tener conexión a Internet.
     */
    private val restriccionesRed = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()

    /**
     * Programa una sincronización inmediata.
     *
     * Se ejecutará cuando se cumplan las restricciones
     * de conexión a Internet.
     */
    fun programarSincronizacion(context: Context) {

        val solicitud = OneTimeWorkRequestBuilder<SocioSyncWorker>()
            .setConstraints(restriccionesRed)
            .setBackoffCriteria(
                BackoffPolicy.EXPONENTIAL,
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

        val solicitud = PeriodicWorkRequestBuilder<SocioSyncWorker>(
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
