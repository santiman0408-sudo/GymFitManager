package com.gymfitmanager.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "asistencias",
    indices = [
        Index(value = ["sede_id"]),
        Index(value = ["socio_id"]),
        Index(value = ["fecha_hora_entrada"]),
        Index(value = ["estado"])
    ]
)
data class AsistenciaEntity(

    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    @ColumnInfo(name = "sede_id")
    val sedeId: String,

    @ColumnInfo(name = "socio_id")
    val socioId: String,

    @ColumnInfo(name = "fecha_hora_entrada")
    val fechaHoraEntrada: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "fecha_hora_salida")
    val fechaHoraSalida: Long? = null,

    @ColumnInfo(name = "metodo_registro")
    val metodoRegistro: String = "MANUAL",

    val estado: String = "REGISTRADA",

    val observaciones: String = "",

    @ColumnInfo(name = "fecha_registro")
    val fechaRegistro: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "fecha_actualizacion")
    val fechaActualizacion: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "pendiente_sincronizacion")
    val pendienteSincronizacion: Boolean = true
)
