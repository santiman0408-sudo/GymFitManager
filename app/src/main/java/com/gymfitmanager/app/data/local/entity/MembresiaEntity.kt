package com.gymfitmanager.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "membresias",
    indices = [
        Index(value = ["sede_id"]),
        Index(value = ["socio_id"]),
        Index(value = ["sede_id", "socio_id"]),
        Index(value = ["estado"]),
        Index(value = ["fecha_fin"])
    ]
)
data class MembresiaEntity(

    // Identificador único de la membresía.
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    // Sede donde se contrató la membresía.
    @ColumnInfo(name = "sede_id")
    val sedeId: String,

    // Socio propietario de la membresía.
    @ColumnInfo(name = "socio_id")
    val socioId: String,

    // Nombre del plan contratado.
    @ColumnInfo(name = "nombre_plan")
    val nombrePlan: String,

    // Descripción del plan.
    val descripcion: String = "",

    // Precio de la membresía.
    // Se almacena en unidades monetarias.
    val precio: Double,

    // Duración del plan en días.
    @ColumnInfo(name = "duracion_dias")
    val duracionDias: Int,

    // Fecha de inicio de la membresía.
    @ColumnInfo(name = "fecha_inicio")
    val fechaInicio: Long,

    // Fecha de vencimiento.
    @ColumnInfo(name = "fecha_fin")
    val fechaFin: Long,

    // Estado de la membresía.
    // ACTIVA, VENCIDA, CANCELADA o PENDIENTE.
    val estado: String = "PENDIENTE",

    // Fecha de registro.
    @ColumnInfo(name = "fecha_registro")
    val fechaRegistro: Long = System.currentTimeMillis(),

    // Última actualización.
    @ColumnInfo(name = "fecha_actualizacion")
    val fechaActualizacion: Long = System.currentTimeMillis(),

    // Control de sincronización.
    @ColumnInfo(name = "pendiente_sincronizacion")
    val pendienteSincronizacion: Boolean = true
)
