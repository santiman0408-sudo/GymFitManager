package com.gymfitmanager.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "observaciones_entrenador",
    indices = [
        Index(value = ["sede_id"]),
        Index(value = ["socio_id"]),
        Index(value = ["entrenador_id"]),
        Index(value = ["fecha_observacion"])
    ]
)
data class ObservacionEntrenadorEntity(

    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    @ColumnInfo(name = "sede_id")
    val sedeId: String,

    @ColumnInfo(name = "socio_id")
    val socioId: String,

    @ColumnInfo(name = "entrenador_id")
    val entrenadorId: String,

    @ColumnInfo(name = "rutina_id")
    val rutinaId: String? = null,

    val titulo: String,

    val descripcion: String,

    @ColumnInfo(name = "tipo_observacion")
    val tipoObservacion: String = "GENERAL",

    @ColumnInfo(name = "fecha_observacion")
    val fechaObservacion: Long = System.currentTimeMillis(),

    val estado: String = "ACTIVA",

    @ColumnInfo(name = "fecha_registro")
    val fechaRegistro: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "fecha_actualizacion")
    val fechaActualizacion: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "pendiente_sincronizacion")
    val pendienteSincronizacion: Boolean = true
)
