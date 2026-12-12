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
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.app_belmonte.viewmodel.ConductorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleViajeConductorScreen(
    navController: NavHostController,
    conductorId: Int,
    solicitudId: Int,
    conductorViewModel: ConductorViewModel = viewModel()
) {
    val context = LocalContext.current
    LaunchedEffect(conductorId) {
        conductorViewModel.validarConductor(conductorId)
    }
    val flujoDetalle = remember(solicitudId) {
        conductorViewModel.viajeDetalle(solicitudId)
    }
    val viaje by flujoDetalle.collectAsState(initial = null)
    var mostrarMapa by rememberSaveable(solicitudId) { mutableStateOf(false) }
    var codigoIngresado by rememberSaveable(solicitudId) { mutableStateOf("") }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { TopAppBar(title = { Text("Detalle de mi viaje") }) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TextButton(onClick = { navController.popBackStack() }) { Text("Volver a mis viajes") }

            when {
                !conductorViewModel.accesoValidado -> Text("Validando perfil...")
                !conductorViewModel.esConductor -> Text("Acceso denegado")
                viaje == null -> Text("No se encontró el traslado")
                viaje!!.conductorId != conductorId -> Text("Este viaje no está asignado a tu usuario")
                else -> {
                    val actual = viaje!!
                    Text("Viaje #${actual.id}", style = MaterialTheme.typography.headlineMedium)
                    Text("Estado: ${actual.estado}", color = MaterialTheme.colorScheme.primary)
                    Text("Pasajero: ${actual.pasajero}")
                    Text("Fecha: ${actual.fecha}")
                    Text("Hora: ${actual.hora}")
                    Text("Origen: ${actual.origen}")
                    Text("Destino: ${actual.destino}")
                    if (actual.numeroVuelo.isNotBlank()) {
                        Text("Vuelo: ${actual.numeroVuelo}")
                    }

                    Button(
                        onClick = { mostrarMapa = !mostrarMapa },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (mostrarMapa) "Ocultar mapa ilustrativo" else "Ver mapa ilustrativo")
                    }
                    if (mostrarMapa) {
                        MapaIlustrativo(origen = actual.origen, destino = actual.destino)
                    }

                    when (actual.estado) {
                        "ASIGNADO" -> {
                            Button(
                                onClick = {
                                    conductorViewModel.iniciarTraslado(
                                        conductorId = conductorId,
                                        solicitudId = actual.id,
                                        onSuccess = {
                                            Toast.makeText(context, "Traslado iniciado", Toast.LENGTH_SHORT).show()
                                        },
                                        onError = { mensaje ->
                                            Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                },
                                enabled = !conductorViewModel.guardando,
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Iniciar traslado") }
                        }
                        "EN_CURSO" -> {
                            Text("Validación del QR del pasajero")
                            BotonEscanearQr(
                                onCodigoLeido = { codigo ->
                                    val esperado = "BEL-${actual.id}-${actual.solicitanteId}"
                                    if (codigo == esperado) {
                                        codigoIngresado = codigo
                                        Toast.makeText(
                                            context,
                                            "QR leído correctamente. Presiona finalizar traslado.",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    } else {
                                        codigoIngresado = ""
                                        Toast.makeText(
                                            context,
                                            "El QR no corresponde a este viaje",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                },
                                habilitado = !conductorViewModel.guardando
                            )
                            Text("Si la cámara no está disponible, ingresa el código manualmente:")
                            OutlinedTextField(
                                value = codigoIngresado,
                                onValueChange = { codigoIngresado = it },
                                label = { Text("Código de validación") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    conductorViewModel.finalizarTraslado(
                                        conductorId = conductorId,
                                        solicitudId = actual.id,
                                        codigo = codigoIngresado,
                                        onSuccess = {
                                            Toast.makeText(context, "Traslado finalizado", Toast.LENGTH_SHORT).show()
                                        },
                                        onError = { mensaje ->
                                            Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                },
                                enabled = !conductorViewModel.guardando && codigoIngresado.isNotBlank(),
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Validar código y finalizar traslado") }
                        }
                        "FINALIZADO" -> Text("El servicio ya fue finalizado.")
                        else -> Text("Este traslado aún no está disponible para iniciar.")
                    }
                }
            }
        }
    }
}