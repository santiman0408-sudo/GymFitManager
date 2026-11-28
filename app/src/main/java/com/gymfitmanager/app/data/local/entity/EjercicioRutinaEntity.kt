package com.gymfitmanager.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "ejercicios_rutina",
    indices = [
        Index(value = ["rutina_id"]),
        Index(value = ["orden"]),
        Index(value = ["grupo_muscular"])
    ]
)
data class EjercicioRutinaEntity(

    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    @ColumnInfo(name = "rutina_id")
    val rutinaId: String,

    val nombre: String,

    @ColumnInfo(name = "grupo_muscular")
    val grupoMuscular: String,

    val descripcion: String = "",

    val series: Int = 3,

    val repeticiones: Int = 12,

    @ColumnInfo(name = "peso_kg")
    val pesoKg: Double = 0.0,

    @ColumnInfo(name = "duracion_segundos")
    val duracionSegundos: Int? = null,

    val descanso: Int = 60,

    val orden: Int = 1,

    val observaciones: String = "",

    @ColumnInfo(name = "fecha_registro")
    val fechaRegistro: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "fecha_actualizacion")
    val fechaActualizacion: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "pendiente_sincronizacion")
    val pendienteSincronizacion: Boolean = true
)


