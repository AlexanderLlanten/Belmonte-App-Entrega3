package com.example.app_belmonte.view

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.app_belmonte.navigation.Routes
import com.example.app_belmonte.viewmodel.SolicitudViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SolicitanteScreen(
    navController: NavHostController,
    usuarioId: Int,
    solicitudViewModel: SolicitudViewModel = viewModel()
) {
    LaunchedEffect(usuarioId) { solicitudViewModel.validarSolicitante(usuarioId) }
    val flujoSolicitudes = remember(usuarioId) {
        solicitudViewModel.solicitudesPorSolicitante(usuarioId)
    }
    val solicitudes by flujoSolicitudes.collectAsState(initial = emptyList())

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Belmonte · Solicitante") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when {
                !solicitudViewModel.accesoValidado -> Text("Validando perfil...")
                !solicitudViewModel.esSolicitante -> Text("Acceso denegado: se requiere rol SOLICITANTE")
                else -> {
                    Text("Mis solicitudes", style = MaterialTheme.typography.headlineMedium)
                    Button(
                        onClick = { navController.navigate(Routes.nuevaSolicitud(usuarioId)) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Nueva solicitud de traslado →")
                    }
                    TextButton(onClick = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.SOLICITANTE) { inclusive = true }
                            launchSingleTop = true
                        }
                    }) {
                        Text("Cerrar sesión")
                    }

                    if (solicitudes.isEmpty()) {
                        Text("Todavía no tienes solicitudes registradas.")
                    }

                    solicitudes.forEach { solicitud ->
                        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Solicitud #${solicitud.id}")
                                    EtiquetaEstado(solicitud.estado)
                                }
                                Text("Pasajero: ${solicitud.pasajero}")
                                Text("Fecha: ${solicitud.fecha} · ${solicitud.hora}")
                                Text("Origen: ${solicitud.origen}")
                                Text("Destino: ${solicitud.destino}")
                                if (solicitud.numeroVuelo.isNotBlank()) {
                                    Text("Vuelo: ${solicitud.numeroVuelo}")
                                }
                                if (solicitud.estado == "ASIGNADO" || solicitud.estado == "EN_CURSO") {
                                    val codigoQr = "BEL-${solicitud.id}-${solicitud.solicitanteId}"
                                    Text("Código del traslado: $codigoQr")
                                    QrTraslado(codigo = codigoQr)
                                    Text("Muestra este QR al conductor al finalizar el servicio.")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}