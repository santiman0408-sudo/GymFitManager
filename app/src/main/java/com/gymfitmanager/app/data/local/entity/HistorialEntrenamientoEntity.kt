package com.gymfitmanager.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "historial_entrenamientos",
    indices = [
        Index(value = ["sede_id"]),
        Index(value = ["socio_id"]),
        Index(value = ["rutina_id"]),
        Index(value = ["fecha_entrenamiento"])
    ]
)
data class HistorialEntrenamientoEntity(

    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    @ColumnInfo(name = "sede_id")
    val sedeId: String,

    @ColumnInfo(name = "socio_id")
    val socioId: String,

    @ColumnInfo(name = "rutina_id")
    val rutinaId: String? = null,

    @ColumnInfo(name = "fecha_entrenamiento")
    val fechaEntrenamiento: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "duracion_minutos")
    val duracionMinutos: Int = 0,

    @ColumnInfo(name = "calorias_estimadas")
    val caloriasEstimadas: Int? = null,

    val estado: String = "COMPLETADO",

    val observaciones: String = "",

    @ColumnInfo(name = "fecha_registro")
    val fechaRegistro: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "fecha_actualizacion")
    val fechaActualizacion: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "pendiente_sincronizacion")
    val pendienteSincronizacion: Boolean = true
)
