package com.example.app_belmonte.view

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.app_belmonte.viewmodel.AdministradorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleSolicitudAdminScreen(
    navController: NavHostController,
    administradorId: Int,
    solicitudId: Int,
    administradorViewModel: AdministradorViewModel = viewModel()
) {
    val context = LocalContext.current
    LaunchedEffect(administradorId) {
        administradorViewModel.validarAdministrador(administradorId)
    }
    val flujoDetalle = remember(solicitudId) {
        administradorViewModel.solicitudDetalle(solicitudId)
    }
    val solicitud by flujoDetalle.collectAsState(initial = null)
    val conductores by administradorViewModel.conductores.collectAsState(initial = emptyList())
    val flujoHistorial = remember(solicitudId) { administradorViewModel.historialPorSolicitud(solicitudId) }
    val historial by flujoHistorial.collectAsState(initial = emptyList())
    val flujoAsignaciones = remember(solicitudId) { administradorViewModel.asignacionesPorSolicitud(solicitudId) }
    val asignaciones by flujoAsignaciones.collectAsState(initial = emptyList())
    val flujoValidaciones = remember(solicitudId) { administradorViewModel.validacionesPorSolicitud(solicitudId) }
    val validaciones by flujoValidaciones.collectAsState(initial = emptyList())
    var conductorElegido by remember(solicitudId) { mutableStateOf(0) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Detalle del traslado") },
                navigationIcon = { BotonVolver(onClick = { navController.popBackStack() }) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when {
                !administradorViewModel.accesoValidado -> Text("Validando perfil...")
                !administradorViewModel.esAdministrador -> Text("Acceso denegado")
                solicitud == null -> Text("No se encontró el traslado")
                else -> {
                    val actual = solicitud!!
                    Text("Solicitud #${actual.id}", style = MaterialTheme.typography.headlineMedium)
                    EtiquetaEstado(actual.estado)
                    Text("Pasajero: ${actual.pasajero}")
                    Text("Fecha: ${actual.fecha}")
                    Text("Hora: ${actual.hora}")
                    Text("Origen: ${actual.origen}")
                    Text("Destino: ${actual.destino}")
                    if (actual.numeroVuelo.isNotBlank()) {
                        Text("Vuelo: ${actual.numeroVuelo}")
                    }
                    val conductorActual = conductores.firstOrNull { it.id == actual.conductorId }
                    Text("Conductor actual: ${conductorActual?.nombre ?: "Sin asignar"}")

                    // Auditoría de las nuevas tablas: solo lectura, sin cambiar el formulario.
                    Text("Historial de estados", style = MaterialTheme.typography.titleMedium)
                    if (historial.isEmpty()) Text("Sin cambios registrados")
                    historial.take(8).forEach { cambio ->
                        Text("${cambio.estadoAnterior ?: "INICIO"} → ${cambio.estadoNuevo} · ${formatearFechaAuditoria(cambio.fechaCambio)}")
                    }
                    Text("Asignaciones", style = MaterialTheme.typography.titleMedium)
                    if (asignaciones.isEmpty()) Text("Sin asignaciones anteriores")
                    asignaciones.take(8).forEach { asignacion ->
                        Text("Conductor #${asignacion.conductorId} · ${formatearFechaAuditoria(asignacion.fechaAsignacion)}${if (asignacion.fechaFin == null) " · Actual" else " · Reasignada"}")
                    }
                    Text("Validación QR", style = MaterialTheme.typography.titleMedium)
                    if (validaciones.isEmpty()) Text("Aún no validado")
                    validaciones.forEach { validacion ->
                        Text("Validado por conductor #${validacion.conductorId} · ${formatearFechaAuditoria(validacion.fechaValidacion)}")
                    }

                    if (actual.estado == "PENDIENTE" || actual.estado == "ASIGNADO") {
                        Text("Seleccionar conductor", style = MaterialTheme.typography.titleMedium)
                        if (conductores.isEmpty()) {
                            Text("No hay usuarios con rol CONDUCTOR. Revisa la preparación de cuentas de prueba.")
                        }
                        conductores.forEach { conductor ->
                            OutlinedButton(
                                onClick = { conductorElegido = conductor.id },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    if (conductorElegido == conductor.id) {
                                        "✓ ${conductor.nombre} (${conductor.mail})"
                                    } else {
                                        "${conductor.nombre} (${conductor.mail})"
                                    }
                                )
                            }
                        }
                        Button(
                            onClick = {
                                administradorViewModel.asignarConductor(
                                    administradorId = administradorId,
                                    solicitudId = actual.id,
                                    conductorId = conductorElegido,
                                    onSuccess = {
                                        Toast.makeText(context, "Viaje asignado correctamente", Toast.LENGTH_SHORT).show()
                                        navController.popBackStack()
                                    },
                                    onError = { mensaje ->
                                        Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show()
                                    }
                                )
                            },
                            enabled = conductorElegido > 0 && !administradorViewModel.guardando,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (actual.estado == "ASIGNADO") "Cambiar conductor" else "Asignar conductor")
                        }
                    } else {
                        Text("No se puede reasignar un traslado EN_CURSO o FINALIZADO")
                    }
                }
            }
        }
    }
}

private fun formatearFechaAuditoria(fecha: Long): String {
    if (fecha == 0L) return "Anterior a la actualización"
    return java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault())
        .format(java.util.Date(fecha))
}