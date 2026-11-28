package com.gymfitmanager.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "socios",
    indices = [
        Index(
            value = ["sede_id", "documento"],
            unique = true
        ),
        Index(value = ["sede_id"]),
        Index(value = ["apellidos", "nombres"])
    ]
)
data class SocioEntity(

    // Identificador único del socio.
    // También se utilizará como ID del documento en Firestore.
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    // Sede a la que pertenece el socio.
    @ColumnInfo(name = "sede_id")
    val sedeId: String,

    // Nombres y apellidos.
    val nombres: String,
    val apellidos: String,

    // Documento de identidad.
    val documento: String,

    // Datos de contacto.
    val telefono: String,
    val correo: String = "",

    // Información personal.
    val fechaNacimiento: String? = null,
    val direccion: String = "",

    // Ruta de la fotografía almacenada localmente.
    // Este campo NO se sincronizará con Firestore.
    val fotoLocalPath: String? = null,

    // Estado del socio: ACTIVO, INACTIVO o SUSPENDIDO.
    val estado: String = "ACTIVO",

    // Fecha de registro.
    @ColumnInfo(name = "fecha_registro")
    val fechaRegistro: Long = System.currentTimeMillis(),

    // Fecha de última actualización.
    @ColumnInfo(name = "fecha_actualizacion")
    val fechaActualizacion: Long = System.currentTimeMillis(),

    // Indica si el socio fue eliminado lógicamente.
    // 0 = No eliminado.
    // 1 = Eliminado.
    @ColumnInfo(
        name = "eliminada",
        defaultValue = "0"
    )
    val eliminada: Boolean = false,

    // Indica si existen cambios pendientes de sincronización.
    @ColumnInfo(name = "pendiente_sincronizacion")
    val pendienteSincronizacion: Boolean = true
)
