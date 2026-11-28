package com.gymfitmanager.app.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase

import com.gymfitmanager.app.data.local.dao.AsistenciaDao
import com.gymfitmanager.app.data.local.dao.EjercicioRutinaDao
import com.gymfitmanager.app.data.local.dao.EntrenadorDao
import com.gymfitmanager.app.data.local.dao.FotoProgresoDao
import com.gymfitmanager.app.data.local.dao.HistorialEntrenamientoDao
import com.gymfitmanager.app.data.local.dao.MembresiaDao
import com.gymfitmanager.app.data.local.dao.ObservacionEntrenadorDao
import com.gymfitmanager.app.data.local.dao.PagoDao
import com.gymfitmanager.app.data.local.dao.ProgresoDao
import com.gymfitmanager.app.data.local.dao.RutinaDao
import com.gymfitmanager.app.data.local.dao.SalarioDao
import com.gymfitmanager.app.data.local.dao.SedeDao
import com.gymfitmanager.app.data.local.dao.SocioDao
import com.gymfitmanager.app.data.local.dao.UsuarioDao
import com.gymfitmanager.app.data.local.dao.UsuarioSedeDao

import com.gymfitmanager.app.data.local.entity.AsistenciaEntity
import com.gymfitmanager.app.data.local.entity.EjercicioRutinaEntity
import com.gymfitmanager.app.data.local.entity.EntrenadorEntity
import com.gymfitmanager.app.data.local.entity.FotoProgresoEntity
import com.gymfitmanager.app.data.local.entity.HistorialEntrenamientoEntity
import com.gymfitmanager.app.data.local.entity.MembresiaEntity
import com.gymfitmanager.app.data.local.entity.ObservacionEntrenadorEntity
import com.gymfitmanager.app.data.local.entity.PagoEntity
import com.gymfitmanager.app.data.local.entity.ProgresoEntity
import com.gymfitmanager.app.data.local.entity.RutinaEntity
import com.gymfitmanager.app.data.local.entity.SalarioEntity
import com.gymfitmanager.app.data.local.entity.SedeEntity
import com.gymfitmanager.app.data.local.entity.SocioEntity
import com.gymfitmanager.app.data.local.entity.UsuarioEntity
import com.gymfitmanager.app.data.local.entity.UsuarioSedeEntity

@Database(
    entities = [
        SedeEntity::class,
        SocioEntity::class,
        EntrenadorEntity::class,
        UsuarioEntity::class,
        UsuarioSedeEntity::class,
        MembresiaEntity::class,
        PagoEntity::class,
        SalarioEntity::class,
        AsistenciaEntity::class,
        RutinaEntity::class,
        EjercicioRutinaEntity::class,
        ProgresoEntity::class,
        HistorialEntrenamientoEntity::class,
        ObservacionEntrenadorEntity::class,
        FotoProgresoEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class GymFitDatabase : RoomDatabase() {

    abstract fun sedeDao(): SedeDao

    abstract fun socioDao(): SocioDao

    abstract fun entrenadorDao(): EntrenadorDao

    abstract fun usuarioDao(): UsuarioDao

    abstract fun usuarioSedeDao(): UsuarioSedeDao

    abstract fun membresiaDao(): MembresiaDao

    abstract fun pagoDao(): PagoDao

    abstract fun salarioDao(): SalarioDao

    abstract fun asistenciaDao(): AsistenciaDao

    abstract fun rutinaDao(): RutinaDao

    abstract fun ejercicioRutinaDao(): EjercicioRutinaDao

    abstract fun progresoDao(): ProgresoDao

    abstract fun historialEntrenamientoDao(): HistorialEntrenamientoDao

    abstract fun observacionEntrenadorDao(): ObservacionEntrenadorDao

    abstract fun fotoProgresoDao(): FotoProgresoDao
}
