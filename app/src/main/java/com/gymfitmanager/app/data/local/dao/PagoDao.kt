package com.gymfitmanager.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.gymfitmanager.app.data.local.entity.PagoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PagoDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(pago: PagoEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(pagos: List<PagoEntity>)

    @Update
    suspend fun actualizar(pago: PagoEntity)

    @Delete
    suspend fun eliminar(pago: PagoEntity)

    @Query("""
        SELECT * FROM pagos
        ORDER BY fecha_pago DESC
    """)
    fun obtenerTodos(): Flow<List<PagoEntity>>

    @Query("""
        SELECT * FROM pagos
        WHERE id = :pagoId
        LIMIT 1
    """)
    suspend fun obtenerPorId(pagoId: String): PagoEntity?

    @Query("""
        SELECT * FROM pagos
        WHERE sede_id = :sedeId
        ORDER BY fecha_pago DESC
    """)
    fun obtenerPorSede(sedeId: String): Flow<List<PagoEntity>>

    @Query("""
        SELECT * FROM pagos
        WHERE socio_id = :socioId
        ORDER BY fecha_pago DESC
    """)
    fun obtenerPorSocio(socioId: String): Flow<List<PagoEntity>>

    @Query("""
        SELECT * FROM pagos
        WHERE sede_id = :sedeId
        AND socio_id = :socioId
        ORDER BY fecha_pago DESC
    """)
    fun obtenerPorSedeYSocio(
        sedeId: String,
        socioId: String
    ): Flow<List<PagoEntity>>

    @Query("""
        SELECT * FROM pagos
        WHERE sede_id = :sedeId
        AND estado = 'PAGADO'
        ORDER BY fecha_pago DESC
    """)
    fun obtenerPagadosPorSede(
        sedeId: String
    ): Flow<List<PagoEntity>>

    @Query("""
        SELECT * FROM pagos
        WHERE sede_id = :sedeId
        AND estado = 'PENDIENTE'
        ORDER BY fecha_pago DESC
    """)
    fun obtenerPendientesPorSede(
        sedeId: String
    ): Flow<List<PagoEntity>>

    @Query("""
        SELECT * FROM pagos
        WHERE numero_comprobante = :numeroComprobante
        LIMIT 1
    """)
    suspend fun obtenerPorComprobante(
        numeroComprobante: String
    ): PagoEntity?

    @Query("""
        SELECT * FROM pagos
        WHERE pendiente_sincronizacion = 1
    """)
    suspend fun obtenerPendientesSincronizacion(): List<PagoEntity>

    @Query("""
        UPDATE pagos
        SET pendiente_sincronizacion = 0
        WHERE id = :pagoId
    """)
    suspend fun marcarComoSincronizado(pagoId: String)
}
