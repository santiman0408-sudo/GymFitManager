package com.gymfitmanager.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "rutinas",
    indices = [
        Index(value = ["sede_id"]),
        Index(value = ["socio_id"]),
        Index(value = ["entrenador_id"]),
        Index(value = ["estado"]),
        Index(value = ["fecha_inicio"])
    ]
)
data class RutinaEntity(

    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    @ColumnInfo(name = "sede_id")
    val sedeId: String,

    @ColumnInfo(name = "socio_id")
    val socioId: String,

    @ColumnInfo(name = "entrenador_id")
    val entrenadorId: String? = null,

    val nombre: String,

    val objetivo: String = "",

    val descripcion: String = "",

    @ColumnInfo(name = "nivel_dificultad")
    val nivelDificultad: String = "PRINCIPIANTE",

    @ColumnInfo(name = "fecha_inicio")
    val fechaInicio: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "fecha_fin")
    val fechaFin: Long? = null,

    val estado: String = "ACTIVA",

    val observaciones: String = "",

    @ColumnInfo(name = "fecha_registro")
    val fechaRegistro: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "fecha_actualizacion")
    val fechaActualizacion: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "pendiente_sincronizacion")
    val pendienteSincronizacion: Boolean = true
)
