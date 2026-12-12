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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.app_belmonte.navigation.Routes
import com.example.app_belmonte.viewmodel.AdministradorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdministradorScreen(
    navController: NavHostController,
    administradorId: Int,
    administradorViewModel: AdministradorViewModel = viewModel()
) {
    LaunchedEffect(administradorId) {
        administradorViewModel.validarAdministrador(administradorId)
    }
    val solicitudes by administradorViewModel.solicitudes.collectAsState(initial = emptyList())
    var filtroFecha by rememberSaveable { mutableStateOf("") }
    var soloPendientes by rememberSaveable { mutableStateOf(false) }

    val visibles = solicitudes.filter { solicitud ->
        (filtroFecha.isBlank() || solicitud.fecha == filtroFecha.trim()) &&
                (!soloPendientes || solicitud.estado == "PENDIENTE")
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { TopAppBar(
            title = { Text("Belmonte · Administración") },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primary,
                titleContentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) }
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
                !administradorViewModel.accesoValidado -> {
                    Text("Validando perfil...")
                }
                !administradorViewModel.esAdministrador -> {
                    Text("Acceso denegado: se requiere rol ADMINISTRADOR")
                }
                else -> {
                    Text("Solicitudes de traslado", style = MaterialTheme.typography.headlineMedium)
                    TextButton(onClick = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.ADMINISTRADOR) { inclusive = true }
                            launchSingleTop = true
                        }
                    }) {
                        Text("Cerrar sesión")
                    }
                    Button(
                        onClick = { navController.navigate(Routes.gestionUsuarios(administradorId)) },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Gestionar usuarios y conductores") }
                    OutlinedTextField(
                        value = filtroFecha,
                        onValueChange = { filtroFecha = it },
                        label = { Text("Filtrar por fecha (AAAA-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Vista: ${if (soloPendientes) "Solo pendientes" else "Todas"}")
                    Button(onClick = { soloPendientes = !soloPendientes }) {
                        Text(if (soloPendientes) "Mostrar todas" else "Ver solo pendientes")
                    }
                    Text("Solicitudes encontradas: ${visibles.size}")
                    if (visibles.isEmpty()) {
                        Text("No hay solicitudes para los filtros seleccionados")
                    }
                    visibles.forEach { solicitud ->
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
                                Text("${solicitud.origen} → ${solicitud.destino}")
                                Text("Conductor asignado: ${if (solicitud.conductorId == null) "No" else "Sí"}")
                                Button(onClick = {
                                    navController.navigate(
                                        Routes.detalleAdmin(administradorId, solicitud.id)
                                    )
                                }) {
                                    Text("Ver detalle / Asignar →")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}