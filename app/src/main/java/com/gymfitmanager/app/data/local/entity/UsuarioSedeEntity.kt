package com.gymfitmanager.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

/**
 * Entidad intermedia que relaciona usuarios con sedes.
 *
 * Permite que un usuario pertenezca a varias sedes
 * y que una sede tenga varios usuarios.
 */
@Entity(
    tableName = "usuario_sedes",

    primaryKeys = [
        "usuario_id",
        "sede_id"
    ],

    foreignKeys = [
        ForeignKey(
            entity = UsuarioEntity::class,
            parentColumns = ["id"],
            childColumns = ["usuario_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = SedeEntity::class,
            parentColumns = ["id"],
            childColumns = ["sede_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],

    indices = [
        Index(value = ["sede_id"])
    ]
)
data class UsuarioSedeEntity(

    // Identificador del usuario.
    @ColumnInfo(name = "usuario_id")
    val usuarioId: String,

    // Identificador de la sede asignada.
    @ColumnInfo(name = "sede_id")
    val sedeId: String
)
