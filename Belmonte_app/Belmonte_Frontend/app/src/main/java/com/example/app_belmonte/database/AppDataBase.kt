package com.example.app_belmonte.database

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.room3.migration.Migration
import androidx.sqlite.execSQL
import com.example.app_belmonte.dao.SesionRemotaDao
import com.example.app_belmonte.model.SesionRemota
import com.example.app_belmonte.dao.SolicitudDao
import com.example.app_belmonte.dao.UsuarioDao
import com.example.app_belmonte.model.AsignacionViaje
import com.example.app_belmonte.model.HistorialEstado
import com.example.app_belmonte.model.SolicitudTraslado
import com.example.app_belmonte.model.Usuario
import com.example.app_belmonte.model.ValidacionQr

// Migración anterior, necesaria para usuarios que aún tienen la base v1.
private val MIGRATION_1_2 = Migration(1, 2) { connection ->
    connection.execSQL("ALTER TABLE `usuario` ADD COLUMN `rol` TEXT NOT NULL DEFAULT 'SOLICITANTE'")
    connection.execSQL("""CREATE TABLE IF NOT EXISTS `solicitud_traslado` (
        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        `solicitanteId` INTEGER NOT NULL,
        `pasajero` TEXT NOT NULL,
        `fecha` TEXT NOT NULL,
        `hora` TEXT NOT NULL,
        `origen` TEXT NOT NULL,
        `destino` TEXT NOT NULL,
        `numeroVuelo` TEXT NOT NULL,
        `estado` TEXT NOT NULL,
        `conductorId` INTEGER
    )""")
}

// Se mantienen los datos antiguos; no se utiliza fallbackToDestructiveMigration().
private val MIGRATION_2_3 = Migration(2, 3) { connection ->
    // Reconstruir solicitud con claves foráneas y sus índices.
    connection.execSQL("""CREATE TABLE IF NOT EXISTS `solicitud_traslado_nueva` (
        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        `solicitanteId` INTEGER NOT NULL,
        `pasajero` TEXT NOT NULL,
        `fecha` TEXT NOT NULL,
        `hora` TEXT NOT NULL,
        `origen` TEXT NOT NULL,
        `destino` TEXT NOT NULL,
        `numeroVuelo` TEXT NOT NULL,
        `estado` TEXT NOT NULL,
        `conductorId` INTEGER,
        FOREIGN KEY(`solicitanteId`) REFERENCES `usuario`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT,
        FOREIGN KEY(`conductorId`) REFERENCES `usuario`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT
    )""")
    connection.execSQL("""INSERT INTO `solicitud_traslado_nueva`
        (`id`,`solicitanteId`,`pasajero`,`fecha`,`hora`,`origen`,`destino`,`numeroVuelo`,`estado`,`conductorId`)
        SELECT `id`,`solicitanteId`,`pasajero`,`fecha`,`hora`,`origen`,`destino`,`numeroVuelo`,`estado`,`conductorId`
        FROM `solicitud_traslado`""")
    connection.execSQL("DROP TABLE `solicitud_traslado`")
    connection.execSQL("ALTER TABLE `solicitud_traslado_nueva` RENAME TO `solicitud_traslado`")
    connection.execSQL("CREATE INDEX IF NOT EXISTS `index_solicitud_traslado_solicitanteId` ON `solicitud_traslado` (`solicitanteId`)")
    connection.execSQL("CREATE INDEX IF NOT EXISTS `index_solicitud_traslado_conductorId` ON `solicitud_traslado` (`conductorId`)")

    connection.execSQL("""CREATE TABLE IF NOT EXISTS `asignacion_viaje` (
        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        `solicitudId` INTEGER NOT NULL,
        `conductorId` INTEGER NOT NULL,
        `administradorId` INTEGER,
        `fechaAsignacion` INTEGER NOT NULL,
        `fechaFin` INTEGER,
        FOREIGN KEY(`solicitudId`) REFERENCES `solicitud_traslado`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
        FOREIGN KEY(`conductorId`) REFERENCES `usuario`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT,
        FOREIGN KEY(`administradorId`) REFERENCES `usuario`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT
    )""")
    connection.execSQL("CREATE INDEX IF NOT EXISTS `index_asignacion_viaje_solicitudId` ON `asignacion_viaje` (`solicitudId`)")
    connection.execSQL("CREATE INDEX IF NOT EXISTS `index_asignacion_viaje_conductorId` ON `asignacion_viaje` (`conductorId`)")
    connection.execSQL("CREATE INDEX IF NOT EXISTS `index_asignacion_viaje_administradorId` ON `asignacion_viaje` (`administradorId`)")

    connection.execSQL("""CREATE TABLE IF NOT EXISTS `historial_estado` (
        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        `solicitudId` INTEGER NOT NULL,
        `estadoAnterior` TEXT,
        `estadoNuevo` TEXT NOT NULL,
        `usuarioId` INTEGER,
        `fechaCambio` INTEGER NOT NULL,
        FOREIGN KEY(`solicitudId`) REFERENCES `solicitud_traslado`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
        FOREIGN KEY(`usuarioId`) REFERENCES `usuario`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT
    )""")
    connection.execSQL("CREATE INDEX IF NOT EXISTS `index_historial_estado_solicitudId` ON `historial_estado` (`solicitudId`)")
    connection.execSQL("CREATE INDEX IF NOT EXISTS `index_historial_estado_usuarioId` ON `historial_estado` (`usuarioId`)")

    connection.execSQL("""CREATE TABLE IF NOT EXISTS `validacion_qr` (
        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        `solicitudId` INTEGER NOT NULL,
        `conductorId` INTEGER NOT NULL,
        `codigo` TEXT NOT NULL,
        `fechaValidacion` INTEGER NOT NULL,
        FOREIGN KEY(`solicitudId`) REFERENCES `solicitud_traslado`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
        FOREIGN KEY(`conductorId`) REFERENCES `usuario`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT
    )""")
    connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_validacion_qr_solicitudId` ON `validacion_qr` (`solicitudId`)")
    connection.execSQL("CREATE INDEX IF NOT EXISTS `index_validacion_qr_conductorId` ON `validacion_qr` (`conductorId`)")

    // Los datos previos no poseen información de cuándo o quién asignó/cambió estado.
    // Registrar sólo la última situación conocida, marcada con fecha 0 (histórico recuperado).
    connection.execSQL("""INSERT INTO `asignacion_viaje`
        (`solicitudId`, `conductorId`, `administradorId`, `fechaAsignacion`, `fechaFin`)
        SELECT `id`, `conductorId`, NULL, 0, NULL FROM `solicitud_traslado`
        WHERE `conductorId` IS NOT NULL""")
    connection.execSQL("""INSERT INTO `historial_estado`
        (`solicitudId`, `estadoAnterior`, `estadoNuevo`, `usuarioId`, `fechaCambio`)
        SELECT `id`, NULL, `estado`, NULL, 0 FROM `solicitud_traslado`""")
}

// Nueva tabla sin eliminar datos Room de las versiones previas.
private val MIGRATION_3_4 = Migration(3, 4) { connection ->
    connection.execSQL("""CREATE TABLE IF NOT EXISTS `sesion_remota` (
        `id` INTEGER NOT NULL PRIMARY KEY,
        `token` TEXT NOT NULL,
        `usuarioId` INTEGER NOT NULL,
        `nombre` TEXT NOT NULL,
        `correo` TEXT NOT NULL,
        `rol` TEXT NOT NULL
    )""")
}


// Versiones anteriores: conservar las tablas existentes durante la actualización.
private val MIGRATION_4_5 = Migration(4, 5) { _ -> }

// Compatibilidad con instalaciones de la versión que solo registraba sesión en Room.
// No se eliminan filas existentes; se recupera el esquema local completo cuando falta.
private val MIGRATION_5_6 = Migration(5, 6) { connection ->
    connection.execSQL("""CREATE TABLE IF NOT EXISTS `usuario` (
        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        `nombre` TEXT NOT NULL,
        `mail` TEXT NOT NULL,
        `pass` TEXT NOT NULL,
        `rol` TEXT NOT NULL DEFAULT 'SOLICITANTE'
    )""")
    connection.execSQL("""CREATE TABLE IF NOT EXISTS `solicitud_traslado` (
        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        `solicitanteId` INTEGER NOT NULL,
        `pasajero` TEXT NOT NULL,
        `fecha` TEXT NOT NULL,
        `hora` TEXT NOT NULL,
        `origen` TEXT NOT NULL,
        `destino` TEXT NOT NULL,
        `numeroVuelo` TEXT NOT NULL,
        `estado` TEXT NOT NULL,
        `conductorId` INTEGER,
        FOREIGN KEY(`solicitanteId`) REFERENCES `usuario`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT,
        FOREIGN KEY(`conductorId`) REFERENCES `usuario`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT
    )""")
    connection.execSQL("""CREATE TABLE IF NOT EXISTS `asignacion_viaje` (
        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        `solicitudId` INTEGER NOT NULL,
        `conductorId` INTEGER NOT NULL,
        `administradorId` INTEGER,
        `fechaAsignacion` INTEGER NOT NULL,
        `fechaFin` INTEGER,
        FOREIGN KEY(`solicitudId`) REFERENCES `solicitud_traslado`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
        FOREIGN KEY(`conductorId`) REFERENCES `usuario`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT,
        FOREIGN KEY(`administradorId`) REFERENCES `usuario`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT
    )""")
    connection.execSQL("""CREATE TABLE IF NOT EXISTS `historial_estado` (
        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        `solicitudId` INTEGER NOT NULL,
        `estadoAnterior` TEXT,
        `estadoNuevo` TEXT NOT NULL,
        `usuarioId` INTEGER,
        `fechaCambio` INTEGER NOT NULL,
        FOREIGN KEY(`solicitudId`) REFERENCES `solicitud_traslado`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
        FOREIGN KEY(`usuarioId`) REFERENCES `usuario`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT
    )""")
    connection.execSQL("""CREATE TABLE IF NOT EXISTS `validacion_qr` (
        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
        `solicitudId` INTEGER NOT NULL,
        `conductorId` INTEGER NOT NULL,
        `codigo` TEXT NOT NULL,
        `fechaValidacion` INTEGER NOT NULL,
        FOREIGN KEY(`solicitudId`) REFERENCES `solicitud_traslado`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
        FOREIGN KEY(`conductorId`) REFERENCES `usuario`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT
    )""")
    connection.execSQL("""CREATE INDEX IF NOT EXISTS `index_solicitud_traslado_solicitanteId` ON `solicitud_traslado` (`solicitanteId`)""")
    connection.execSQL("""CREATE INDEX IF NOT EXISTS `index_solicitud_traslado_conductorId` ON `solicitud_traslado` (`conductorId`)""")
    connection.execSQL("""CREATE INDEX IF NOT EXISTS `index_asignacion_viaje_solicitudId` ON `asignacion_viaje` (`solicitudId`)""")
    connection.execSQL("""CREATE INDEX IF NOT EXISTS `index_asignacion_viaje_conductorId` ON `asignacion_viaje` (`conductorId`)""")
    connection.execSQL("""CREATE INDEX IF NOT EXISTS `index_asignacion_viaje_administradorId` ON `asignacion_viaje` (`administradorId`)""")
    connection.execSQL("""CREATE INDEX IF NOT EXISTS `index_historial_estado_solicitudId` ON `historial_estado` (`solicitudId`)""")
    connection.execSQL("""CREATE INDEX IF NOT EXISTS `index_historial_estado_usuarioId` ON `historial_estado` (`usuarioId`)""")
    connection.execSQL("""CREATE UNIQUE INDEX IF NOT EXISTS `index_validacion_qr_solicitudId` ON `validacion_qr` (`solicitudId`)""")
    connection.execSQL("""CREATE INDEX IF NOT EXISTS `index_validacion_qr_conductorId` ON `validacion_qr` (`conductorId`)""")
}

@Database(
    entities = [
        Usuario::class,
        SolicitudTraslado::class,
        AsignacionViaje::class,
        HistorialEstado::class,
        ValidacionQr::class,
        SesionRemota::class
    ],
    version = 6,
    exportSchema = false
)
abstract class AppDataBase : RoomDatabase() {
    abstract fun usuarioDao(): UsuarioDao
    abstract fun solicitudDao(): SolicitudDao
    abstract fun sesionRemotaDao(): SesionRemotaDao

    companion object {
        @Volatile
        private var INSTANCE: AppDataBase? = null

        fun getDatabase(context: Context): AppDataBase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDataBase::class.java,
                    "db_belmonte"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6).build()
                INSTANCE = instance
                instance
            }
        }
    }
}