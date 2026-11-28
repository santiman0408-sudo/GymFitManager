package com.gymfitmanager.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "progresos",
    indices = [
        Index(value = ["sede_id"]),
        Index(value = ["socio_id"]),
        Index(value = ["fecha_evaluacion"])
    ]
)
data class ProgresoEntity(

    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    @ColumnInfo(name = "sede_id")
    val sedeId: String,

    @ColumnInfo(name = "socio_id")
    val socioId: String,

    @ColumnInfo(name = "fecha_evaluacion")
    val fechaEvaluacion: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "peso_kg")
    val pesoKg: Double? = null,

    @ColumnInfo(name = "estatura_cm")
    val estaturaCm: Double? = null,

    @ColumnInfo(name = "imc")
    val imc: Double? = null,

    @ColumnInfo(name = "grasa_corporal")
    val grasaCorporal: Double? = null,

    @ColumnInfo(name = "medida_pecho_cm")
    val medidaPechoCm: Double? = null,

    @ColumnInfo(name = "medida_cintura_cm")
    val medidaCinturaCm: Double? = null,

    @ColumnInfo(name = "medida_cadera_cm")
    val medidaCaderaCm: Double? = null,

    val observaciones: String = "",

    @ColumnInfo(name = "foto_local_path")
    val fotoLocalPath: String? = null,

    @ColumnInfo(name = "fecha_registro")
    val fechaRegistro: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "fecha_actualizacion")
    val fechaActualizacion: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "pendiente_sincronizacion")
    val pendienteSincronizacion: Boolean = true
)
