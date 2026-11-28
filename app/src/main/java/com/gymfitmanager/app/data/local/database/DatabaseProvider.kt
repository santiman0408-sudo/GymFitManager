package com.gymfitmanager.app.data.local.database

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object DatabaseProvider {

    @Volatile
    private var INSTANCE: GymFitDatabase? = null

    /**
     * Migración de la versión 1 a la versión 2.
     * Agrega el campo eliminada a la tabla sedes.
     */
    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                ALTER TABLE sedes
                ADD COLUMN eliminada INTEGER NOT NULL DEFAULT 0
                """.trimIndent()
            )
        }
    }

    /**
     * Migración de la versión 2 a la versión 3.
     * Agrega el campo eliminada a la tabla socios.
     */
    private val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                ALTER TABLE socios
                ADD COLUMN eliminada INTEGER NOT NULL DEFAULT 0
                """.trimIndent()
            )
        }
    }

    /**
     * Migración de la versión 3 a la versión 4.
     *
     * 1. Agrega el campo eliminado a usuarios.
     * 2. Crea la tabla intermedia usuario_sedes.
     * 3. Crea los índices necesarios.
     * 4. Migra las relaciones existentes desde usuarios.sede_id.
     */
    private val MIGRATION_3_4 = object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {

            // 1. Agregar el campo de eliminación lógica a usuarios.
            db.execSQL(
                """
                ALTER TABLE usuarios
                ADD COLUMN eliminado INTEGER NOT NULL DEFAULT 0
                """.trimIndent()
            )

            // 2. Crear la tabla intermedia para permitir
            // que un usuario pertenezca a varias sedes.
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS usuario_sedes (
                    usuario_id TEXT NOT NULL,
                    sede_id TEXT NOT NULL,
                    PRIMARY KEY(usuario_id, sede_id),
                    FOREIGN KEY(usuario_id)
                        REFERENCES usuarios(id)
                        ON UPDATE NO ACTION
                        ON DELETE CASCADE,
                    FOREIGN KEY(sede_id)
                        REFERENCES sedes(id)
                        ON UPDATE NO ACTION
                        ON DELETE CASCADE
                )
                """.trimIndent()
            )

            // 3. Crear índice para consultar usuarios por sede.
            db.execSQL(
                """
                CREATE INDEX IF NOT EXISTS index_usuario_sedes_sede_id
                ON usuario_sedes(sede_id)
                """.trimIndent()
            )

            // 4. Crear índice correspondiente a UsuarioEntity.
            db.execSQL(
                """
                CREATE INDEX IF NOT EXISTS index_usuarios_sede_id
                ON usuarios(sede_id)
                """.trimIndent()
            )

            // 5. Transferir las relaciones existentes desde
            // el campo antiguo usuarios.sede_id.
            //
            // INSERT OR IGNORE evita duplicar asignaciones.
            // Los usuarios sin sede asignada no se transfieren.
            db.execSQL(
                """
                INSERT OR IGNORE INTO usuario_sedes (
                    usuario_id,
                    sede_id
                )
                SELECT
                    usuarios.id,
                    usuarios.sede_id
                FROM usuarios
                INNER JOIN sedes
                    ON usuarios.sede_id = sedes.id
                WHERE usuarios.sede_id IS NOT NULL
                  AND TRIM(usuarios.sede_id) <> ''
                """.trimIndent()
            )
        }
    }

    /**
     * Obtiene la instancia única de la base de datos.
     */
    fun getDatabase(context: Context): GymFitDatabase {

        return INSTANCE ?: synchronized(this) {

            val instance = Room.databaseBuilder(
                context.applicationContext,
                GymFitDatabase::class.java,
                "gymfitmanager_database"
            )
                .addMigrations(
                    MIGRATION_1_2,
                    MIGRATION_2_3,
                    MIGRATION_3_4
                )
                .build()

            INSTANCE = instance

            instance
        }
    }
}
