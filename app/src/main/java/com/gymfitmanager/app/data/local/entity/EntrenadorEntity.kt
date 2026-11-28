package com.gymfitmanager.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "entrenadores",
    indices = [
        Index(
            value = ["sede_id", "documento"],
            unique = true
        ),
        Index(value = ["sede_id"]),
        Index(value = ["apellidos", "nombres"])
    ]
)
data class EntrenadorEntity(

    // Identificador único del entrenador.
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    // Sede a la que pertenece.
    @ColumnInfo(name = "sede_id")
    val sedeId: String,

    // Datos personales.
    val nombres: String,
    val apellidos: String,
    val documento: String,

    // Información de contacto.
    val telefono: String,
    val correo: String = "",
    val direccion: String = "",

    // Especialidad profesional.
    val especialidad: String = "",

    // Fecha de contratación.
    @ColumnInfo(name = "fecha_contratacion")
    val fechaContratacion: String? = null,

    // Ruta de la fotografía almacenada localmente.
    // No se enviará a Firestore.
    @ColumnInfo(name = "foto_local_path")
    val fotoLocalPath: String? = null,

    // Estado del entrenador.
    // ACTIVO, INACTIVO o SUSPENDIDO.
    val estado: String = "ACTIVO",

    // Fecha de registro.
    @ColumnInfo(name = "fecha_registro")
    val fechaRegistro: Long = System.currentTimeMillis(),

    // Última modificación.
    @ColumnInfo(name = "fecha_actualizacion")
    val fechaActualizacion: Long = System.currentTimeMillis(),

    // Control de sincronización.
    @ColumnInfo(name = "pendiente_sincronizacion")
    val pendienteSincronizacion: Boolean = true
)
