package com.gymfitmanager.app.ui.socios

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.gymfitmanager.app.data.local.database.DatabaseProvider
import com.gymfitmanager.app.data.local.entity.SocioEntity
import com.gymfitmanager.app.data.repository.SocioRepository
import com.gymfitmanager.app.data.worker.SocioSyncScheduler
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SocioViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val socioDao = DatabaseProvider
        .getDatabase(application)
        .socioDao()

    private val repository = SocioRepository(socioDao)

    // =====================================================
    // SEDE SELECCIONADA
    // =====================================================

    private val _sedeSeleccionada = MutableStateFlow("")

    val sedeSeleccionada: StateFlow<String> =
        _sedeSeleccionada.asStateFlow()

    // =====================================================
    // BÚSQUEDA
    // =====================================================

    private val _busqueda = MutableStateFlow("")

    val busqueda: StateFlow<String> =
        _busqueda.asStateFlow()

    // =====================================================
    // MENSAJES DE ERROR
    // =====================================================

    private val _mensajeError = MutableStateFlow<String?>(null)

    val mensajeError: StateFlow<String?> =
        _mensajeError.asStateFlow()

    // =====================================================
    // MENSAJES DE OPERACIÓN
    // =====================================================

    private val _mensajeOperacion = MutableStateFlow<String?>(null)

    val mensajeOperacion: StateFlow<String?> =
        _mensajeOperacion.asStateFlow()

    // =====================================================
    // LISTA REACTIVA DE SOCIOS
    // =====================================================

    @OptIn(ExperimentalCoroutinesApi::class)
    val socios: StateFlow<List<SocioEntity>> =
        _sedeSeleccionada
            .flatMapLatest { sedeId ->

                if (sedeId.isBlank()) {
                    kotlinx.coroutines.flow.flowOf(emptyList())
                } else {
                    repository.obtenerPorSede(sedeId)
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    // =====================================================
    // SELECCIONAR SEDE
    // =====================================================

    fun seleccionarSede(sedeId: String) {
        _sedeSeleccionada.value = sedeId
        _mensajeError.value = null
        _mensajeOperacion.value = null
    }

    // =====================================================
    // BUSCAR SOCIOS
    // =====================================================

    fun buscarSocios(texto: String) {
        _busqueda.value = texto
    }

    // =====================================================
    // LISTA DE SOCIOS FILTRADOS
    // =====================================================

    @OptIn(ExperimentalCoroutinesApi::class)
    val sociosFiltrados: StateFlow<List<SocioEntity>> =
        kotlinx.coroutines.flow.combine(
            _sedeSeleccionada,
            _busqueda
        ) { sedeId, texto ->
            sedeId to texto
        }
            .flatMapLatest { (sedeId, texto) ->

                if (sedeId.isBlank()) {
                    kotlinx.coroutines.flow.flowOf(emptyList())
                } else if (texto.isBlank()) {
                    repository.obtenerPorSede(sedeId)
                } else {
                    repository.buscarPorSede(sedeId, texto)
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    // =====================================================
    // REGISTRAR SOCIO
    // =====================================================

    fun registrarSocio(socio: SocioEntity) {

        viewModelScope.launch {

            try {

                _mensajeError.value = null
                _mensajeOperacion.value = null

                // 1. Guardar el socio en Room.
                repository.insertar(socio)

                // 2. Programar sincronización con Firestore.
                SocioSyncScheduler.programarSincronizacion(
                    getApplication<Application>()
                )

                _mensajeOperacion.value =
                    "Socio registrado correctamente."

            } catch (exception: Exception) {

                _mensajeError.value =
                    exception.message
                        ?: "No se pudo registrar el socio."
            }
        }
    }

    // =====================================================
    // ACTUALIZAR SOCIO
    // =====================================================

    fun actualizarSocio(socio: SocioEntity) {

        viewModelScope.launch {

            try {

                _mensajeError.value = null
                _mensajeOperacion.value = null

                // 1. Actualizar el socio en Room.
                repository.actualizar(socio)

                // 2. Programar sincronización con Firestore.
                SocioSyncScheduler.programarSincronizacion(
                    getApplication<Application>()
                )

                _mensajeOperacion.value =
                    "Socio actualizado correctamente."

            } catch (exception: Exception) {

                _mensajeError.value =
                    exception.message
                        ?: "No se pudo actualizar el socio."
            }
        }
    }

    // =====================================================
    // ELIMINAR SOCIO
    // =====================================================

    fun eliminarSocio(socioId: String) {

        viewModelScope.launch {

            try {

                _mensajeError.value = null
                _mensajeOperacion.value = null

                // 1. Marcar el socio como eliminado en Room.
                val eliminado = repository.marcarComoEliminado(
                    socioId
                )

                if (!eliminado) {
                    _mensajeError.value =
                        "No se encontró el socio o ya está eliminado."
                    return@launch
                }

                // 2. Programar sincronización con Firestore.
                // El borrado remoto se realizará en segundo plano.
                SocioSyncScheduler.programarSincronizacion(
                    getApplication<Application>()
                )

                _mensajeOperacion.value =
                    "Solicitud de eliminación registrada. Se sincronizará con Firestore."

            } catch (exception: Exception) {

                _mensajeError.value =
                    exception.message
                        ?: "No se pudo eliminar el socio."
            }
        }
    }

    // =====================================================
    // CONSULTAR SOCIO POR ID
    // =====================================================

    suspend fun obtenerSocioPorId(
        socioId: String
    ): SocioEntity? {

        return repository.obtenerPorId(socioId)
    }

    // =====================================================
    // CONSULTAR SOCIO POR DOCUMENTO
    // =====================================================

    suspend fun obtenerSocioPorDocumento(
        sedeId: String,
        documento: String
    ): SocioEntity? {

        return repository.obtenerPorDocumento(
            sedeId,
            documento
        )
    }

    // =====================================================
    // CONSULTAR SOCIOS PENDIENTES
    // =====================================================

    suspend fun obtenerPendientesSincronizacion(): List<SocioEntity> {

        return repository.obtenerPendientesSincronizacion()
    }

    // =====================================================
    // LIMPIAR MENSAJE DE ERROR
    // =====================================================

    fun limpiarMensajeError() {
        _mensajeError.value = null
    }

    // =====================================================
    // LIMPIAR MENSAJE DE OPERACIÓN
    // =====================================================

    fun limpiarMensajeOperacion() {
        _mensajeOperacion.value = null
    }
}
