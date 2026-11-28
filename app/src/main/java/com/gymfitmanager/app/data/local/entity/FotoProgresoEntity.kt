package com.gymfitmanager.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "fotos_progreso",
    indices = [
        Index(value = ["sede_id"]),
        Index(value = ["socio_id"]),
        Index(value = ["progreso_id"])
    ]
)
data class FotoProgresoEntity(

    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    @ColumnInfo(name = "sede_id")
    val sedeId: String,

    @ColumnInfo(name = "socio_id")
    val socioId: String,

    @ColumnInfo(name = "progreso_id")
    val progresoId: String? = null,

    @ColumnInfo(name = "ruta_local")
    val rutaLocal: String,

    @ColumnInfo(name = "nombre_archivo")
    val nombreArchivo: String,

    @ColumnInfo(name = "tipo_foto")
    val tipoFoto: String = "PROGRESO",

    val descripcion: String = "",

    @ColumnInfo(name = "fecha_captura")
    val fechaCaptura: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "fecha_registro")
    val fechaRegistro: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "fecha_actualizacion")
    val fechaActualizacion: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "pendiente_sincronizacion")
    val pendienteSincronizacion: Boolean = true
)
