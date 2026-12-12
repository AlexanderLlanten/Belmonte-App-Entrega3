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
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.app_belmonte.viewmodel.AdministradorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GestionUsuariosScreen(
    navController: NavHostController,
    administradorId: Int,
    administradorViewModel: AdministradorViewModel = viewModel()
) {
    val context = LocalContext.current
    LaunchedEffect(administradorId) {
        administradorViewModel.validarAdministrador(administradorId)
    }
    val usuarios by administradorViewModel.usuarios.collectAsState(initial = emptyList())

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Gestión de usuarios") },
                navigationIcon = { BotonVolver(onClick = { navController.popBackStack() }) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when {
                !administradorViewModel.accesoValidado -> Text("Validando perfil...")
                !administradorViewModel.esAdministrador -> Text("Acceso denegado")
                else -> {
                    Text("Usuarios: ${usuarios.size}")
                    Text("Solo puede alternarse entre SOLICITANTE y CONDUCTOR.")
                    usuarios.forEach { usuario ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(usuario.nombre, style = MaterialTheme.typography.titleMedium)
                                Text(usuario.mail)
                                Text("Rol: ${usuario.rol}")
                                if (usuario.rol == "ADMINISTRADOR") {
                                    Text("Rol administrativo protegido")
                                } else if (usuario.rol == "SOLICITANTE" || usuario.rol == "CONDUCTOR") {
                                    val nuevoRol = if (usuario.rol == "SOLICITANTE") {
                                        "CONDUCTOR"
                                    } else {
                                        "SOLICITANTE"
                                    }
                                    Button(
                                        onClick = {
                                            administradorViewModel.cambiarRolUsuario(
                                                administradorId = administradorId,
                                                usuarioId = usuario.id,
                                                nuevoRol = nuevoRol,
                                                onSuccess = {
                                                    Toast.makeText(context, "Rol actualizado", Toast.LENGTH_SHORT).show()
                                                },
                                                onError = { mensaje ->
                                                    Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show()
                                                }
                                            )
                                        },
                                        enabled = !administradorViewModel.cambiandoRol,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Cambiar a $nuevoRol")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}