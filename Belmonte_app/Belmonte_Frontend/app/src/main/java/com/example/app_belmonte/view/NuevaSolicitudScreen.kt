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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.app_belmonte.viewmodel.SolicitudViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NuevaSolicitudScreen(
    navController: NavHostController,
    usuarioId: Int,
    solicitudViewModel: SolicitudViewModel = viewModel()
) {
    val context = LocalContext.current

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Solicitar traslado") },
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
            Text("Los campos marcados con * son obligatorios")

            OutlinedTextField(
                value = solicitudViewModel.pasajero,
                onValueChange = { solicitudViewModel.pasajero = it },
                label = { Text("Pasajero *") },
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )
            OutlinedTextField(
                value = solicitudViewModel.fecha,
                onValueChange = { solicitudViewModel.fecha = it },
                label = { Text("Fecha (AAAA-MM-DD) *") },
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )
            OutlinedTextField(
                value = solicitudViewModel.hora,
                onValueChange = { solicitudViewModel.hora = it },
                label = { Text("Hora (HH:mm) *") },
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )
            OutlinedTextField(
                value = solicitudViewModel.origen,
                onValueChange = { solicitudViewModel.origen = it },
                label = { Text("Origen *") },
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )
            OutlinedTextField(
                value = solicitudViewModel.destino,
                onValueChange = { solicitudViewModel.destino = it },
                label = { Text("Destino *") },
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )
            OutlinedTextField(
                value = solicitudViewModel.numeroVuelo,
                onValueChange = { solicitudViewModel.numeroVuelo = it },
                label = { Text("Número de vuelo (opcional)") },
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )

            Button(
                onClick = {
                    solicitudViewModel.registrarSolicitud(
                        usuarioId = usuarioId,
                        onSuccess = {
                            Toast.makeText(context, "Solicitud registrada", Toast.LENGTH_SHORT).show()
                            navController.popBackStack()
                        },
                        onError = { mensaje ->
                            Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show()
                        }
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Enviar solicitud")
            }
            TextButton(onClick = { navController.popBackStack() }) {
                Text("Volver sin guardar")
            }
        }
    }
}