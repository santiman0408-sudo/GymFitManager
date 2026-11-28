package com.gymfitmanager.app.ui.sedes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.gymfitmanager.app.data.local.database.DatabaseProvider
import com.gymfitmanager.app.data.local.entity.SedeEntity
import com.gymfitmanager.app.data.repository.SedeRepository
import com.gymfitmanager.app.data.worker.SedeSyncScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SedeViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val sedeDao = DatabaseProvider
        .getDatabase(application)
        .sedeDao()

    private val repository = SedeRepository(sedeDao)

    /**
     * Lista de sedes que no han sido eliminadas.
     */
    val sedes: StateFlow<List<SedeEntity>> =
        repository.obtenerTodas().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    /**
     * Lista de sedes activas.
     */
    val sedesActivas: StateFlow<List<SedeEntity>> =
        repository.obtenerActivas().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    /**
     * Registra una sede localmente y programa su sincronización.
     */
    fun registrarSede(sede: SedeEntity) {
        viewModelScope.launch {
            repository.insertar(sede)
            programarSincronizacion()
        }
    }

    /**
     * Actualiza una sede localmente y programa su sincronización.
     */
    fun actualizarSede(sede: SedeEntity) {
        viewModelScope.launch {
            repository.actualizar(sede)
            programarSincronizacion()
        }
    }

    /**
     * Marca una sede para eliminación y programa
     * la sincronización con Firestore.
     */
    fun eliminarSede(sede: SedeEntity) {
        viewModelScope.launch {
            repository.eliminar(sede)
            programarSincronizacion()
        }
    }

    /**
     * Obtiene una sede por su identificador.
     */
    suspend fun obtenerSedePorId(id: String): SedeEntity? {
        return repository.obtenerPorId(id)
    }

    /**
     * Programa el trabajo de sincronización.
     *
     * WorkManager esperará a que exista conexión de red.
     */
    private fun programarSincronizacion() {
        SedeSyncScheduler.programarSincronizacion(
            getApplication<Application>()
        )
    }
}
