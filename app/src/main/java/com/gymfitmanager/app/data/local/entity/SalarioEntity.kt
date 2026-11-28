package com.gymfitmanager.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "salarios",
    indices = [
        Index(value = ["sede_id"]),
        Index(value = ["usuario_id"]),
        Index(value = ["periodo"])
    ]
)
data class SalarioEntity(

    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    @ColumnInfo(name = "sede_id")
    val sedeId: String,

    @ColumnInfo(name = "usuario_id")
    val usuarioId: String,

    val periodo: String,

    @ColumnInfo(name = "sueldo_base")
    val sueldoBase: Double,

    val bonificaciones: Double = 0.0,

    val descuentos: Double = 0.0,

    @ColumnInfo(name = "sueldo_neto")
    val sueldoNeto: Double,

    @ColumnInfo(name = "fecha_pago")
    val fechaPago: Long? = null,

    val estado: String = "PENDIENTE",

    val observaciones: String = "",

    @ColumnInfo(name = "fecha_registro")
    val fechaRegistro: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "fecha_actualizacion")
    val fechaActualizacion: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "pendiente_sincronizacion")
    val pendienteSincronizacion: Boolean = true
)
