package com.example.app_belmonte.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.app_belmonte.view.*
import com.example.app_belmonte.viewmodel.BelmonteViewModel

/** Organiza los destinos por perfil de usuario y mantiene una sesión compartida durante la navegación. */
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val vm: BelmonteViewModel = viewModel()

    fun entrar() {
        val usuario = vm.sesion ?: return
        val id = usuario.usuarioId
        val destino = when (usuario.rol) {
            "SOLICITANTE" -> Routes.solicitante(id)
            "ADMINISTRADOR" -> Routes.administrador(id)
            "CONDUCTOR" -> Routes.conductor(id)
            else -> return
        }
        navController.navigate(destino) {
            popUpTo(Routes.LOGIN) { inclusive = true }
            launchSingleTop = true
        }
    }

    fun salir() {
        vm.cerrarSesion {
            navController.navigate(Routes.LOGIN) {
                popUpTo(navController.graph.id) { inclusive = false }
                launchSingleTop = true
            }
        }
    }

    NavHost(navController = navController, startDestination = Routes.BIENVENIDA) {
        composable(Routes.BIENVENIDA) {
            BienvenidaScreen(onFinalizar = {
                navController.navigate(Routes.LOGIN) {
                    popUpTo(Routes.BIENVENIDA) { inclusive = true }
                    launchSingleTop = true
                }
            })
        }
        composable(Routes.LOGIN) {
            LoginBelmonteScreen(vm, ingresar = ::entrar,
                registro = { navController.navigate(Routes.REGISTRO) })
        }
        composable(Routes.REGISTRO) {
            RegistroBelmonteScreen(vm) { navController.popBackStack() }
        }
        composable(Routes.SOLICITANTE) {
            if (vm.sesion?.rol == "SOLICITANTE") {
                PanelSolicitanteScreen(vm,
                    nueva = { navController.navigate(Routes.nuevaSolicitud(vm.sesion!!.usuarioId)) },
                    salir = ::salir)
            }
        }
        composable(Routes.NUEVA_SOLICITUD) {
            if (vm.sesion?.rol == "SOLICITANTE") NuevaSolicitudBelmonteScreen(vm) { navController.popBackStack() }
        }
        composable(Routes.ADMINISTRADOR) {
            if (vm.sesion?.rol == "ADMINISTRADOR") PanelAdministradorScreen(vm,
                detalle = { id -> navController.navigate(Routes.detalleAdmin(vm.sesion!!.usuarioId, id)) },
                gestionar = { navController.navigate(Routes.gestionUsuarios(vm.sesion!!.usuarioId)) },
                salir = ::salir)
        }
        composable(Routes.DETALLE_ADMIN) { entry ->
            val id = entry.arguments?.getString("solicitudId")?.toLongOrNull()
            if (vm.sesion?.rol == "ADMINISTRADOR" && id != null)
                DetalleAdministradorScreen(vm, id) { navController.popBackStack() }
        }
        composable(Routes.GESTION_USUARIOS) {
            if (vm.sesion?.rol == "ADMINISTRADOR") GestionEquipoScreen(vm) { navController.popBackStack() }
        }
        composable(Routes.CONDUCTOR) {
            if (vm.sesion?.rol == "CONDUCTOR") PanelConductorScreen(vm,
                detalle = { id -> navController.navigate(Routes.detalleConductor(vm.sesion!!.usuarioId, id)) },
                salir = ::salir)
        }
        composable(Routes.DETALLE_CONDUCTOR) { entry ->
            val id = entry.arguments?.getString("solicitudId")?.toLongOrNull()
            if (vm.sesion?.rol == "CONDUCTOR" && id != null)
                DetalleConductorBelmonteScreen(vm, id) { navController.popBackStack() }
        }
    }
}
