package com.gymfitmanager.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

/**
 * Entidad que representa a los usuarios del sistema GymFitManager.
 *
 * Las asignaciones actuales de sedes se administran mediante
 * la tabla intermedia UsuarioSedeEntity.
 *
 * sedeIdLegacy se conserva temporalmente para mantener
 * la compatibilidad con la estructura anterior de Room.
 */
@Entity(
    tableName = "usuarios",
    indices = [
        Index(value = ["firebase_uid"], unique = true),
        Index(value = ["sede_id"]),
        Index(value = ["correo"])
    ]
)
data class UsuarioEntity(

    // Identificador único local del usuario.
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    // UID correspondiente a Firebase Authentication.
    @ColumnInfo(name = "firebase_uid")
    val firebaseUid: String,

    // Campo heredado de la estructura anterior.
    // Se conserva para compatibilidad con la migración 3 -> 4.
    // Las nuevas asignaciones se gestionan mediante usuario_sedes.
    @ColumnInfo(name = "sede_id")
    val sedeIdLegacy: String? = null,

    // Nombres del usuario.
    val nombres: String,

    // Apellidos del usuario.
    val apellidos: String,

    // Correo electrónico del usuario.
    val correo: String,

    // Teléfono de contacto.
    val telefono: String = "",

    // Rol dentro del sistema.
    // Roles:
    // ADMIN_GENERAL
    // ADMIN_SEDE
    // ENTRENADOR
    // RECEPCIONISTA
    val rol: String = "RECEPCIONISTA",

    // Estado de la cuenta.
    val estado: String = "ACTIVO",

    // Ruta local de la fotografía.
    // No representa una URL de Firebase Storage.
    @ColumnInfo(name = "foto_local_path")
    val fotoLocalPath: String? = null,

    // Fecha de registro en milisegundos.
    @ColumnInfo(name = "fecha_registro")
    val fechaRegistro: Long = System.currentTimeMillis(),

    // Fecha de última actualización en milisegundos.
    @ColumnInfo(name = "fecha_actualizacion")
    val fechaActualizacion: Long = System.currentTimeMillis(),

    // Indica si existen cambios pendientes de sincronización.
    @ColumnInfo(name = "pendiente_sincronizacion")
    val pendienteSincronizacion: Boolean = true,

    // Eliminación lógica.
    // false: usuario no eliminado.
    // true: usuario marcado para eliminación.
    @ColumnInfo(name = "eliminado")
    val eliminado: Boolean = false
)
