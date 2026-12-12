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
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.app_belmonte.navigation.Routes
import com.example.app_belmonte.viewmodel.ConductorViewModel
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConductorScreen(
    navController: NavHostController,
    conductorId: Int,
    conductorViewModel: ConductorViewModel = viewModel()
) {
    LaunchedEffect(conductorId) {
        conductorViewModel.validarConductor(conductorId)
    }

    val flujoViajes = remember(conductorId) {
        conductorViewModel.viajesPorConductor(conductorId)
    }
    val viajes by flujoViajes.collectAsState(initial = emptyList())
    var soloHoy by rememberSaveable { mutableStateOf(false) }
    val hoy = remember { LocalDate.now().toString() }  // AAAA-MM-DD
    val visibles = if (soloHoy) viajes.filter { it.fecha == hoy } else viajes

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { TopAppBar(
            title = { Text("Belmonte · Conductor") },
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
                !conductorViewModel.accesoValidado -> Text("Validando perfil...")
                !conductorViewModel.esConductor -> Text("Acceso denegado: se requiere rol CONDUCTOR")
                else -> {
                    Text("Mis viajes asignados", style = MaterialTheme.typography.headlineMedium)
                    TextButton(onClick = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.CONDUCTOR) { inclusive = true }
                            launchSingleTop = true
                        }
                    }) { Text("Cerrar sesión") }

                    Text("Fecha de hoy: $hoy")
                    Button(onClick = { soloHoy = !soloHoy }) {
                        Text(if (soloHoy) "Ver todos mis viajes" else "Ver viajes de hoy")
                    }
                    Text("Viajes encontrados: ${visibles.size}")
                    if (visibles.isEmpty()) {
                        Text("No tienes viajes ${if (soloHoy) "para hoy" else "asignados"}")
                    }
                    visibles.forEach { viaje ->
                        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Viaje #${viaje.id}")
                                    EtiquetaEstado(viaje.estado)
                                }
                                Text("Pasajero: ${viaje.pasajero}")
                                Text("Fecha: ${viaje.fecha} · ${viaje.hora}")
                                Text("${viaje.origen} → ${viaje.destino}")
                                Button(
                                    onClick = {
                                        navController.navigate(
                                            Routes.detalleConductor(conductorId, viaje.id)
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("Ver detalle →") }
                            }
                        }
                    }
                }
            }
        }
    }
}