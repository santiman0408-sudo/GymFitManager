package com.gymfitmanager.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "pagos",
    indices = [
        Index(value = ["sede_id"]),
        Index(value = ["socio_id"]),
        Index(value = ["membresia_id"]),
        Index(value = ["fecha_pago"]),
        Index(value = ["estado"])
    ]
)
data class PagoEntity(

    // Identificador único del pago.
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),

    // Sede donde se realizó el pago.
    @ColumnInfo(name = "sede_id")
    val sedeId: String,

    // Socio que realizó el pago.
    @ColumnInfo(name = "socio_id")
    val socioId: String,

    // Membresía relacionada con el pago.
    @ColumnInfo(name = "membresia_id")
    val membresiaId: String? = null,

    // Importe pagado.
    val importe: Double,

    // Moneda utilizada.
    val moneda: String = "PEN",

    // Método de pago.
    // EFECTIVO, TARJETA, TRANSFERENCIA, YAPE o PLIN.
    @ColumnInfo(name = "metodo_pago")
    val metodoPago: String,

    // Fecha y hora de la operación.
    @ColumnInfo(name = "fecha_pago")
    val fechaPago: Long = System.currentTimeMillis(),

    // Código o número de comprobante.
    @ColumnInfo(name = "numero_comprobante")
    val numeroComprobante: String? = null,

    // Tipo de comprobante.
    // BOLETA, FACTURA, RECIBO o NINGUNO.
    @ColumnInfo(name = "tipo_comprobante")
    val tipoComprobante: String = "NINGUNO",

    // Estado del pago.
    // PAGADO, PENDIENTE, ANULADO o REEMBOLSADO.
    val estado: String = "PAGADO",

    // Observaciones adicionales.
    val observaciones: String = "",

    // Fecha de registro.
    @ColumnInfo(name = "fecha_registro")
    val fechaRegistro: Long = System.currentTimeMillis(),

    // Fecha de actualización.
    @ColumnInfo(name = "fecha_actualizacion")
    val fechaActualizacion: Long = System.currentTimeMillis(),

    // Control de sincronización.
    @ColumnInfo(name = "pendiente_sincronizacion")
    val pendienteSincronizacion: Boolean = true
)
