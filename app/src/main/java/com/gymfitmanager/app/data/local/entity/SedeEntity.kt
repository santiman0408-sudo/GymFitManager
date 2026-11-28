package com.gymfitmanager.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "sedes",
    indices = [
        Index(value = ["nombre"])
    ]
)
data class SedeEntity(

    // Identificador único de la sede.
    // También se utilizará como ID del documento en Firestore.
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    // Nombre comercial de la sede.
    @ColumnInfo(name = "nombre")
    val nombre: String,

    // Dirección física.
    @ColumnInfo(name = "direccion")
    val direccion: String,

    // Teléfono de contacto.
    @ColumnInfo(name = "telefono")
    val telefono: String = "",

    // Correo electrónico de contacto.
    @ColumnInfo(name = "correo")
    val correo: String = "",

    // Indica si la sede está activa.
    @ColumnInfo(name = "activa")
    val activa: Boolean = true,

    // Fecha de creación en milisegundos.
    @ColumnInfo(name = "fecha_creacion")
    val fechaCreacion: Long = System.currentTimeMillis(),

    // Última modificación.
    @ColumnInfo(name = "fecha_actualizacion")
    val fechaActualizacion: Long = System.currentTimeMillis(),

    // Indica si tiene cambios pendientes de sincronización.
    @ColumnInfo(name = "pendiente_sincronizacion")
    val pendienteSincronizacion: Boolean = true,

    // Eliminación lógica.
    // false: la sede existe.
    // true: la sede está pendiente de eliminación definitiva.
    @ColumnInfo(name = "eliminada")
    val eliminada: Boolean = false
)
