package com.gymfitmanager.app.data.repository

import com.gymfitmanager.app.data.local.dao.UsuarioDao
import com.gymfitmanager.app.data.local.dao.UsuarioSedeDao
import com.gymfitmanager.app.data.local.entity.UsuarioEntity
import com.gymfitmanager.app.data.local.entity.UsuarioSedeEntity
import kotlinx.coroutines.flow.Flow

/**
 * Repositorio encargado de gestionar los usuarios
 * y sus asignaciones a múltiples sedes.
 *
 * Trabaja con Room y prepara los datos para
 * su futura sincronización con Firebase.
 */
class UsuarioRepository(
    private val usuarioDao: UsuarioDao,
    private val usuarioSedeDao: UsuarioSedeDao
) {

    // =====================================================
    // CONSULTAS DE USUARIOS
    // =====================================================

    /**
     * Obtiene todos los usuarios no eliminados.
     */
    fun obtenerTodos(): Flow<List<UsuarioEntity>> {
        return usuarioDao.obtenerTodos()
    }

    /**
     * Busca un usuario por su identificador local.
     */
    suspend fun obtenerPorId(
        usuarioId: String
    ): UsuarioEntity? {
        return usuarioDao.obtenerPorId(usuarioId)
    }

    /**
     * Busca un usuario mediante su UID de Firebase.
     */
    suspend fun obtenerPorFirebaseUid(
        firebaseUid: String
    ): UsuarioEntity? {
        return usuarioDao.obtenerPorFirebaseUid(firebaseUid)
    }

    /**
     * Busca un usuario mediante su correo.
     */
    suspend fun obtenerPorCorreo(
        correo: String
    ): UsuarioEntity? {
        return usuarioDao.obtenerPorCorreo(correo.trim())
    }


    // =====================================================
    // REGISTRO Y ACTUALIZACIÓN
    // =====================================================

    /**
     * Registra un usuario localmente.
     */
    suspend fun insertarLocalmente(
        usuario: UsuarioEntity
    ) {
        val usuarioPendiente = usuario.copy(
            pendienteSincronizacion = true,
            fechaActualizacion = System.currentTimeMillis(),
            eliminado = false
        )

        usuarioDao.insertar(usuarioPendiente)
    }

    /**
     * Actualiza un usuario y lo marca como pendiente.
     *
     * Comprueba previamente que el usuario exista
     * y que no haya sido eliminado.
     */
    suspend fun actualizarLocalmente(
        usuario: UsuarioEntity
    ) {
        val usuarioExistente =
            usuarioDao.obtenerPorId(usuario.id)
                ?: throw IllegalStateException(
                    "No se encontró el usuario o ya fue eliminado."
                )

        val usuarioActualizado = usuario.copy(
            eliminado = false,
            pendienteSincronizacion = true,
            fechaActualizacion = System.currentTimeMillis()
        )

        val filasActualizadas =
            usuarioDao.actualizar(usuarioActualizado)

        if (filasActualizadas == 0) {
            throw IllegalStateException(
                "No se pudo actualizar el usuario."
            )
        }
    }


    // =====================================================
    // ELIMINACIÓN LÓGICA
    // =====================================================

    /**
     * Marca un usuario como eliminado.
     *
     * El registro permanece en Room hasta confirmar
     * su eliminación en Firestore.
     */
    suspend fun eliminarLocalmente(
        usuario: UsuarioEntity
    ) {
        eliminarLocalmente(usuario.id)
    }

    /**
     * Variante que recibe directamente el ID del usuario.
     */
    suspend fun eliminarLocalmente(
        usuarioId: String
    ) {
        val filasActualizadas =
            usuarioDao.marcarComoEliminado(
                usuarioId = usuarioId,
                fechaActualizacion = System.currentTimeMillis()
            )

        if (filasActualizadas == 0) {
            throw IllegalStateException(
                "No se encontró el usuario o ya estaba eliminado."
            )
        }
    }


    // =====================================================
    // ASIGNACIÓN DE USUARIOS A SEDES
    // =====================================================

    /**
     * Asigna un usuario a una sede.
     *
     * Después de modificar la relación, marca al usuario
     * como pendiente para actualizar sus sedeIds en Firebase.
     */
    suspend fun asignarSede(
        usuarioId: String,
        sedeId: String
    ) {
        verificarUsuarioActivo(usuarioId)

        usuarioSedeDao.asignarSede(
            UsuarioSedeEntity(
                usuarioId = usuarioId,
                sedeId = sedeId
            )
        )

        marcarUsuarioPendiente(usuarioId)
    }

    /**
     * Asigna un usuario a varias sedes.
     */
    suspend fun asignarVariasSedes(
        usuarioId: String,
        sedesIds: List<String>
    ) {
        verificarUsuarioActivo(usuarioId)

        val asignaciones = sedesIds
            .distinct()
            .filter { it.isNotBlank() }
            .map { sedeId ->
                UsuarioSedeEntity(
                    usuarioId = usuarioId,
                    sedeId = sedeId
                )
            }

        if (asignaciones.isNotEmpty()) {
            usuarioSedeDao.asignarVariasSedes(asignaciones)
            marcarUsuarioPendiente(usuarioId)
        }
    }

    /**
     * Obtiene las sedes asignadas a un usuario.
     */
    fun obtenerSedesDeUsuario(
        usuarioId: String
    ): Flow<List<UsuarioSedeEntity>> {
        return usuarioSedeDao.obtenerSedesDeUsuario(usuarioId)
    }

    /**
     * Obtiene los usuarios asignados a una sede.
     */
    fun obtenerUsuariosDeSede(
        sedeId: String
    ): Flow<List<UsuarioSedeEntity>> {
        return usuarioSedeDao.obtenerUsuariosDeSede(sedeId)
    }

    /**
     * Obtiene las asignaciones de un usuario.
     */
    suspend fun obtenerAsignacionesDeUsuario(
        usuarioId: String
    ): List<UsuarioSedeEntity> {
        return usuarioSedeDao.obtenerAsignacionesDeUsuario(
            usuarioId
        )
    }

    /**
     * Retira una sede específica de un usuario.
     */
    suspend fun retirarAsignacion(
        usuarioId: String,
        sedeId: String
    ) {
        verificarUsuarioActivo(usuarioId)

        usuarioSedeDao.retirarAsignacion(
            usuarioId,
            sedeId
        )

        marcarUsuarioPendiente(usuarioId)
    }

    /**
     * Retira todas las asignaciones de un usuario.
     */
    suspend fun retirarTodasLasAsignaciones(
        usuarioId: String
    ) {
        verificarUsuarioActivo(usuarioId)

        usuarioSedeDao.retirarTodasLasAsignaciones(
            usuarioId
        )

        marcarUsuarioPendiente(usuarioId)
    }

    /**
     * Comprueba si un usuario pertenece a una sede.
     */
    suspend fun existeAsignacion(
        usuarioId: String,
        sedeId: String
    ): Boolean {
        return usuarioSedeDao.existeAsignacion(
            usuarioId,
            sedeId
        )
    }


    // =====================================================
    // CONTROL INTERNO DE SINCRONIZACIÓN
    // =====================================================

    /**
     * Comprueba que el usuario exista y no esté eliminado.
     */
    private suspend fun verificarUsuarioActivo(
        usuarioId: String
    ) {
        val usuario = usuarioDao.obtenerPorId(usuarioId)

        if (usuario == null) {
            throw IllegalStateException(
                "No se encontró el usuario o está eliminado."
            )
        }
    }

    /**
     * Marca al usuario como pendiente de sincronización
     * cuando se modifican sus asignaciones a sedes.
     */
    private suspend fun marcarUsuarioPendiente(
        usuarioId: String
    ) {
        val usuario = usuarioDao.obtenerPorId(usuarioId)
            ?: throw IllegalStateException(
                "No se encontró el usuario para actualizar su sincronización."
            )

        val usuarioActualizado = usuario.copy(
            pendienteSincronizacion = true,
            fechaActualizacion = System.currentTimeMillis()
        )

        val filasActualizadas =
            usuarioDao.actualizar(usuarioActualizado)

        if (filasActualizadas == 0) {
            throw IllegalStateException(
                "No se pudo marcar el usuario como pendiente de sincronización."
            )
        }
    }


    // =====================================================
    // SINCRONIZACIÓN
    // =====================================================

    /**
     * Recupera usuarios pendientes de sincronización.
     */
    suspend fun obtenerPendientesSincronizacion():
            List<UsuarioEntity> {
        return usuarioDao.obtenerPendientesSincronizacion()
    }

    /**
     * Recupera usuarios pendientes de eliminación.
     */
    suspend fun obtenerPendientesEliminacion():
            List<UsuarioEntity> {
        return usuarioDao.obtenerPendientesEliminacion()
    }

    /**
     * Marca un usuario como sincronizado únicamente
     * si no cambió durante el envío a Firestore.
     */
    suspend fun marcarComoSincronizadoSiNoCambio(
        usuarioId: String,
        fechaActualizacion: Long
    ): Boolean {
        return usuarioDao.marcarComoSincronizadoSiNoCambio(
            usuarioId,
            fechaActualizacion
        ) > 0
    }

    /**
     * Elimina físicamente un usuario después de confirmar
     * su eliminación remota y comprobar que no cambió.
     */
    suspend fun confirmarEliminacionSincronizada(
        usuarioId: String,
        fechaActualizacion: Long
    ): Boolean {
        return usuarioDao.eliminarFisicamenteSiNoCambio(
            usuarioId,
            fechaActualizacion
        ) > 0
    }
}
