package com.example.app_belmonte.navigation

object Routes {
    const val BIENVENIDA = "bienvenida"
    const val LOGIN = "login"
    const val HOME = "home"
    const val REGISTRO = "registro"
    const val SOLICITANTE = "solicitante/{usuarioId}"
    const val NUEVA_SOLICITUD = "nueva_solicitud/{usuarioId}"

    fun solicitante(usuarioId: Long) = "solicitante/$usuarioId"
    fun solicitante(usuarioId: Int) = "solicitante/$usuarioId"
    fun nuevaSolicitud(usuarioId: Long) = "nueva_solicitud/$usuarioId"
    fun nuevaSolicitud(usuarioId: Int) = "nueva_solicitud/$usuarioId"

    const val ADMINISTRADOR = "administrador/{usuarioId}"
    const val DETALLE_ADMIN = "detalle_admin/{administradorId}/{solicitudId}"

    fun administrador(usuarioId: Int) = "administrador/$usuarioId"
    fun administrador(usuarioId: Long) = "administrador/$usuarioId"
    fun detalleAdmin(administradorId: Int, solicitudId: Int) =
        "detalle_admin/$administradorId/$solicitudId"
    fun detalleAdmin(administradorId: Long, solicitudId: Long) =
        "detalle_admin/$administradorId/$solicitudId"
    const val GESTION_USUARIOS = "gestion_usuarios/{administradorId}"
    fun gestionUsuarios(administradorId: Int) = "gestion_usuarios/$administradorId"
    fun gestionUsuarios(administradorId: Long) = "gestion_usuarios/$administradorId"

    const val CONDUCTOR = "conductor/{conductorId}"
    const val DETALLE_CONDUCTOR = "detalle_conductor/{conductorId}/{solicitudId}"

    fun conductor(conductorId: Int) = "conductor/$conductorId"
    fun conductor(conductorId: Long) = "conductor/$conductorId"
    fun detalleConductor(conductorId: Int, solicitudId: Int) =
        "detalle_conductor/$conductorId/$solicitudId"
    fun detalleConductor(conductorId: Long, solicitudId: Long) =
        "detalle_conductor/$conductorId/$solicitudId"
}