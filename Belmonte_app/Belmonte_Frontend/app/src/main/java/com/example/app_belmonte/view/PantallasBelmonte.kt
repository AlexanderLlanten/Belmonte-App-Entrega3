package com.example.app_belmonte.view

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.app_belmonte.data.model.SolicitudDto
import com.example.app_belmonte.data.model.SolicitudRequest
import com.example.app_belmonte.view.BotonEscanearQr
import com.example.app_belmonte.view.QrTraslado
import com.example.app_belmonte.viewmodel.BelmonteViewModel
import com.example.app_belmonte.util.coordenadasValidas
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

private val Verde = Color(0xFF416B55)
private val VerdeOscuro = Color(0xFF1B4032)
private val VerdePalido = Color(0xFFE8F1EB)
private val Arena = Color(0xFFF6F7F3)
private val Tinta = Color(0xFF1D3028)
private val Secundario = Color(0xFF62736A)
private val Borde = Color(0xFFDDE5DD)
private val Alerta = Color(0xFFAE4039)
private val AlertaFondo = Color(0xFFFFF0EE)
private val Dorado = Color(0xFFE2C693)

fun navegarGoogleMaps(context: Context, lat: Double?, lon: Double?) {
    if (lat == null || lon == null || lat !in -90.0..90.0 || lon !in -180.0..180.0) {
        Toast.makeText(context, "Este viaje no tiene una ubicación disponible.", Toast.LENGTH_LONG).show()
        return
    }
    val destino = "$lat,$lon"
    val app = Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q=$destino")).apply {
        setPackage("com.google.android.apps.maps")
    }
    val web = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/dir/?api=1&destination=$destino"))
    try {
        context.startActivity(app)
    } catch (_: ActivityNotFoundException) {
        try { context.startActivity(web) }
        catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "No se encontró una aplicación de mapas disponible.", Toast.LENGTH_LONG).show()
        }
    }
}

@Composable
private fun Marca(compacta: Boolean = false, clara: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
            modifier = Modifier.size(if (compacta) 31.dp else 54.dp)
                .clip(RoundedCornerShape(if (compacta) 10.dp else 16.dp))
                .background(if (clara) Color.White else Verde),
            contentAlignment = Alignment.Center
        ) {
            Text("B", color = if (clara) VerdeOscuro else Color.White,
                fontWeight = FontWeight.Black, fontSize = if (compacta) 20.sp else 33.sp)
        }
        Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
            Text("BELMONTE", color = if (clara) Color.White else VerdeOscuro,
                fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp,
                fontSize = if (compacta) 16.sp else 24.sp)
            if (!compacta) Text("MOVILIDAD CORPORATIVA", color = if (clara) Color.White.copy(alpha = .84f) else Secundario,
                fontSize = 10.sp, letterSpacing = 1.7.sp)
        }
    }
}

@Composable
private fun MensajeSistema(vm: BelmonteViewModel) {
    if (vm.cargando) LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = Verde)
    vm.error?.let { texto ->
        Surface(color = AlertaFondo, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(13.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                Text("!", color = Alerta, fontWeight = FontWeight.Bold)
                Text(texto, color = Alerta, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                TextButton(onClick = vm::limpiarError, contentPadding = PaddingValues(0.dp)) {
                    Text("Cerrar", color = Alerta, fontSize = 11.sp)
                }
            }
        }
    }
    vm.mensaje?.let { texto ->
        Surface(color = VerdePalido, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
            Text(texto, color = VerdeOscuro, modifier = Modifier.padding(14.dp), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Pantalla(
    titulo: String,
    vm: BelmonteViewModel,
    volver: (() -> Unit)? = null,
    salir: (() -> Unit)? = null,
    contenido: @Composable ColumnScope.() -> Unit
) {
    Scaffold(
        containerColor = Arena,
        topBar = {
            TopAppBar(
                title = { Marca(compacta = true) },
                navigationIcon = {
                    if (volver != null) TextButton(onClick = volver) { Text("‹ Volver", color = VerdeOscuro) }
                },
                actions = {
                    if (salir != null) TextButton(onClick = salir) { Text("Salir", color = VerdeOscuro) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { pad ->
        Column(
            modifier = Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            if (titulo.isNotBlank()) {
                Text(titulo, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Tinta, lineHeight = 29.sp)
            }
            MensajeSistema(vm)
            contenido()
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun Nota(texto: String) {
    Text(texto, color = Secundario, style = MaterialTheme.typography.bodyMedium)
}

@Composable
private fun BotonPrincipal(titulo: String, habilitado: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick, enabled = habilitado, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Verde, contentColor = Color.White)
    ) { Text(titulo, fontWeight = FontWeight.SemiBold, fontSize = 15.sp) }
}

@Composable
private fun CampoTexto(
    valor: String,
    cambiar: (String) -> Unit,
    etiqueta: String,
    tipo: KeyboardType = KeyboardType.Text,
    ayuda: String? = null
) {
    OutlinedTextField(
        value = valor, onValueChange = cambiar, modifier = Modifier.fillMaxWidth(),
        label = { Text(etiqueta) }, singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = tipo, imeAction = ImeAction.Next),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Verde, focusedLabelColor = Verde,
            unfocusedBorderColor = Borde, focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White
        )
    )
    if (ayuda != null) Text(ayuda, color = Secundario, fontSize = 12.sp)
}

@Composable
private fun CampoClave(valor: String, cambiar: (String) -> Unit, etiqueta: String = "Contraseña") {
    var visible by rememberSaveable { mutableStateOf(false) }
    OutlinedTextField(
        value = valor, onValueChange = cambiar, label = { Text(etiqueta) },
        modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp),
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
        trailingIcon = { TextButton(onClick = { visible = !visible }) { Text(if (visible) "Ocultar" else "Ver", color = Verde) } },
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Verde, focusedLabelColor = Verde,
            unfocusedBorderColor = Borde, focusedContainerColor = Color.White, unfocusedContainerColor = Color.White)
    )
}

@Composable
fun LoginBelmonteScreen(vm: BelmonteViewModel, ingresar: () -> Unit, registro: () -> Unit) {
    var correo by rememberSaveable { mutableStateOf("") }
    var clave by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(Unit) { vm.limpiarError() }
    Pantalla("", vm) {
        Surface(shape = RoundedCornerShape(22.dp), color = VerdeOscuro, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(23.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Marca(clara = true)
                HorizontalDivider(color = Color.White.copy(alpha = .20f))
                Text("Tus traslados, bajo control.", fontWeight = FontWeight.SemiBold,
                    color = Color.White, style = MaterialTheme.typography.titleLarge)
                Text("Una forma simple de organizar cada viaje de tu empresa.",
                    color = Color.White.copy(alpha = .85f), style = MaterialTheme.typography.bodyMedium)
            }
        }
        Spacer(Modifier.height(5.dp))
        Text("Bienvenido", fontWeight = FontWeight.Bold, fontSize = 26.sp, color = Tinta)
        Nota("Ingresa a tu cuenta para continuar.")
        CampoTexto(correo, { correo = it }, "Correo electrónico", KeyboardType.Email)
        CampoClave(clave, { clave = it })
        BotonPrincipal("Ingresar", habilitado = !vm.cargando && !vm.restaurando) {
            vm.iniciarSesion(correo, clave, ingresar)
        }
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center) {
            Text("¿Aún no tienes cuenta?", color = Secundario)
            TextButton(onClick = { vm.limpiarAvisos(); registro() }) { Text("Regístrate", color = VerdeOscuro, fontWeight = FontWeight.Bold) }
        }
        vm.sesion?.let { guardada ->
            HorizontalDivider(color = Borde)
            Surface(color = VerdePalido, shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Sesión disponible", fontWeight = FontWeight.SemiBold, color = VerdeOscuro)
                    Nota("${guardada.nombre} · ${guardada.correo}")
                    BotonPrincipal("Continuar", habilitado = !vm.restaurando) { ingresar() }
                    TextButton(onClick = { vm.cerrarSesion {} }) { Text("Usar otra cuenta") }
                }
            }
        }
    }
}

@Composable
fun RegistroBelmonteScreen(vm: BelmonteViewModel, volver: () -> Unit) {
    val context = LocalContext.current
    var nombre by rememberSaveable { mutableStateOf("") }
    var correo by rememberSaveable { mutableStateOf("") }
    var clave by rememberSaveable { mutableStateOf("") }
    var confirmar by rememberSaveable { mutableStateOf("") }
    var validacion by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) { vm.limpiarAvisos() }
    Pantalla("Crea tu cuenta", vm, volver = volver) {
        Nota("Regístrate para solicitar traslados corporativos y consultar su estado en todo momento.")
        Surface(color = VerdePalido, shape = RoundedCornerShape(12.dp)) {
            Text("Tu cuenta se creará con el perfil de solicitante.", color = VerdeOscuro,
                style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(14.dp))
        }
        CampoTexto(nombre, { nombre = it }, "Nombre completo")
        CampoTexto(correo, { correo = it }, "Correo electrónico", KeyboardType.Email)
        CampoClave(clave, { clave = it }, "Contraseña (mínimo 8 caracteres)")
        CampoClave(confirmar, { confirmar = it }, "Confirmar contraseña")
        validacion?.let { Text(it, color = Alerta, style = MaterialTheme.typography.bodyMedium) }
        BotonPrincipal("Crear cuenta", habilitado = !vm.cargando) {
            if (clave != confirmar) {
                validacion = "Las contraseñas no coinciden."
            } else {
                validacion = null
                vm.crearCuenta(nombre, correo, clave) {
                    Toast.makeText(context, "Cuenta creada. Inicia sesión para continuar.", Toast.LENGTH_LONG).show()
                    volver()
                }
            }
        }
        Nota("Si ya tienes cuenta, vuelve e ingresa con tu correo y contraseña.")
    }
}

@Composable
private fun TarjetaViaje(v: SolicitudDto, contenido: @Composable ColumnScope.() -> Unit = {}) {
    ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = Color.White), elevation = CardDefaults.elevatedCardElevation(1.dp)) {
        Column(modifier = Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("TRASLADO #${v.id}", color = Secundario, letterSpacing = 1.sp,
                    fontWeight = FontWeight.SemiBold, fontSize = 11.sp, modifier = Modifier.weight(1f))
                EtiquetaEstado(v.estado)
            }
            Text(v.pasajero, color = Tinta, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Text("${v.fecha} · ${v.hora.take(5)}", color = Secundario, fontSize = 13.sp)
            HorizontalDivider(color = Borde)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(10.dp).background(Verde, CircleShape))
                    Box(Modifier.height(23.dp).width(1.dp).background(Borde))
                    Box(Modifier.size(10.dp).border(2.dp, Verde, CircleShape))
                }
                Column(verticalArrangement = Arrangement.spacedBy(15.dp)) {
                    Column { Text("ORIGEN", fontSize = 10.sp, letterSpacing = .8.sp, color = Secundario)
                        Text(v.origen, color = Tinta, style = MaterialTheme.typography.bodyMedium) }
                    Column { Text("DESTINO", fontSize = 10.sp, letterSpacing = .8.sp, color = Secundario)
                        Text(v.destino, color = Tinta, style = MaterialTheme.typography.bodyMedium) }
                }
            }
            if (!v.numeroVuelo.isNullOrBlank()) Nota("Vuelo: ${v.numeroVuelo}")
            contenido()
        }
    }
}

@Composable
private fun SinResultados(titulo: String, descripcion: String) {
    Surface(shape = RoundedCornerShape(18.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("◌", color = Verde, fontSize = 36.sp)
            Text(titulo, fontWeight = FontWeight.Bold, color = Tinta, textAlign = TextAlign.Center)
            Text(descripcion, color = Secundario, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun PanelSolicitanteScreen(vm: BelmonteViewModel, nueva: () -> Unit, salir: () -> Unit) {
    val clipboard = LocalClipboardManager.current
    LaunchedEffect(Unit) { vm.cargarViajes() }
    Pantalla("Mis traslados", vm, salir = salir) {
        Text("Hola, ${vm.sesion?.nombre?.substringBefore(' ') ?: "bienvenido"}",
            style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, color = VerdeOscuro)
        Nota("Solicita nuevos viajes y sigue cada traslado desde aquí.")
        BotonPrincipal("+ Solicitar traslado") { nueva() }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Solicitudes", color = Tinta, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            TextButton(onClick = { vm.cargarViajes() }, enabled = !vm.cargando) { Text("Actualizar", color = Verde) }
        }
        if (vm.viajes.isEmpty() && !vm.cargando && vm.error == null) {
            SinResultados("Aún no tienes solicitudes", "Crea tu primer traslado para comenzar.")
        }
        vm.viajes.forEach { viaje ->
            var mostrarPase by rememberSaveable(viaje.id) { mutableStateOf(false) }
            TarjetaViaje(viaje) {
                if (viaje.estado in listOf("ASIGNADO", "EN_CURSO")) {
                    OutlinedButton(onClick = { mostrarPase = !mostrarPase }, modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)) {
                        Text(if (mostrarPase) "Ocultar pase de viaje" else "Mostrar pase de viaje", color = VerdeOscuro)
                    }
                    if (mostrarPase) {
                        vm.qrPorViaje[viaje.id]?.let { codigo ->
                            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                QrTraslado(codigo)
                                Nota("Código de confirmación del viaje")
                                Text(codigo, fontFamily = FontFamily.Monospace, fontSize = 11.sp,
                                    color = VerdeOscuro, modifier = Modifier.padding(horizontal = 8.dp),
                                    textAlign = TextAlign.Center)
                                TextButton(onClick = { clipboard.setText(AnnotatedString(codigo)) }) {
                                    Text("Copiar código", color = Verde)
                                }
                                Nota("Muestra este pase al conductor cuando termine el viaje.")
                            }
                        } ?: Nota("No pudimos recuperar el pase. Actualiza la lista e inténtalo nuevamente.")
                    }
                } else if (viaje.estado == "PENDIENTE") {
                    Nota("Te informaremos cuando se asigne un conductor.")
                }
            }
        }
    }
}

private data class Lugar(val nombre: String, val direccion: String, val lat: Double, val lon: Double)
private val lugares = listOf(
    Lugar("Santiago Centro", "Santiago Centro, Región Metropolitana", -33.4489, -70.6693),
    Lugar("Aeropuerto de Santiago", "Aeropuerto Arturo Merino Benítez, Pudahuel", -33.3930, -70.7858)
)

@Composable
private fun SelectorLugar(
    titulo: String,
    seleccionado: Int,
    alCambiar: (Int) -> Unit,
    direccionLibre: String,
    cambiarDireccion: (String) -> Unit,
    latitud: String,
    cambiarLatitud: (String) -> Unit,
    longitud: String,
    cambiarLongitud: (String) -> Unit
) {
    var mostrar by remember { mutableStateOf(false) }
    Surface(color = Color.White, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(titulo, color = Tinta, fontWeight = FontWeight.SemiBold)
            Box {
                OutlinedButton(onClick = { mostrar = true }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                    Text(if (seleccionado == -1) "Otra dirección  ▾" else "${lugares[seleccionado].nombre}  ▾", color = VerdeOscuro)
                }
                DropdownMenu(expanded = mostrar, onDismissRequest = { mostrar = false }) {
                    lugares.forEachIndexed { index, lugar ->
                        DropdownMenuItem(text = { Text(lugar.nombre) }, onClick = { alCambiar(index); mostrar = false })
                    }
                    DropdownMenuItem(text = { Text("Otra dirección") }, onClick = { alCambiar(-1); mostrar = false })
                }
            }
            if (seleccionado == -1) {
                CampoTexto(direccionLibre, cambiarDireccion, "Dirección completa")
                Nota("Indica la ubicación exacta para que el conductor pueda abrirla en el mapa.")
                CampoTexto(latitud, cambiarLatitud, "Latitud", KeyboardType.Decimal)
                CampoTexto(longitud, cambiarLongitud, "Longitud", KeyboardType.Decimal)
            } else {
                Nota(lugares[seleccionado].direccion)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NuevaSolicitudBelmonteScreen(vm: BelmonteViewModel, volver: () -> Unit) {
    val context = LocalContext.current
    var pasajero by rememberSaveable { mutableStateOf("") }
    var fecha by rememberSaveable { mutableStateOf("") }
    var hora by rememberSaveable { mutableStateOf("") }
    var vuelo by rememberSaveable { mutableStateOf("") }
    var origenIdx by rememberSaveable { mutableIntStateOf(0) }
    var destinoIdx by rememberSaveable { mutableIntStateOf(1) }
    var origen by rememberSaveable { mutableStateOf("") }
    var destino by rememberSaveable { mutableStateOf("") }
    var latOri by rememberSaveable { mutableStateOf("") }
    var lonOri by rememberSaveable { mutableStateOf("") }
    var latDes by rememberSaveable { mutableStateOf("") }
    var lonDes by rememberSaveable { mutableStateOf("") }
    var errorLocal by remember { mutableStateOf<String?>(null) }
    var verCalendario by remember { mutableStateOf(false) }
    val picker = rememberDatePickerState()
    if (verCalendario) {
        DatePickerDialog(onDismissRequest = { verCalendario = false }, confirmButton = {
            TextButton(onClick = {
                picker.selectedDateMillis?.let { fecha = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toString() }
                verCalendario = false
            }) { Text("Seleccionar") }
        }, dismissButton = { TextButton(onClick = { verCalendario = false }) { Text("Cancelar") } }) {
            DatePicker(state = picker)
        }
    }
    LaunchedEffect(Unit) { vm.limpiarAvisos() }
    Pantalla("Nuevo traslado", vm, volver = volver) {
        Nota("Completa la información del servicio para solicitar un conductor.")
        Text("DATOS DEL VIAJE", color = Verde, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.sp)
        CampoTexto(pasajero, { pasajero = it }, "Nombre del pasajero")
        OutlinedButton(onClick = { verCalendario = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 51.dp),
            shape = RoundedCornerShape(12.dp)) { Text(if (fecha.isBlank()) "Seleccionar fecha" else "Fecha: $fecha", color = VerdeOscuro) }
        CampoTexto(hora, { hora = it }, "Hora de recogida (HH:mm)", ayuda = "Ejemplo: 09:30")
        CampoTexto(vuelo, { vuelo = it }, "Número de vuelo (opcional)")
        Spacer(Modifier.height(2.dp))
        Text("RECORRIDO", color = Verde, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.sp)
        SelectorLugar("Origen", origenIdx, { origenIdx = it }, origen, { origen = it }, latOri, { latOri = it }, lonOri, { lonOri = it })
        SelectorLugar("Destino", destinoIdx, { destinoIdx = it }, destino, { destino = it }, latDes, { latDes = it }, lonDes, { lonDes = it })
        errorLocal?.let { Text(it, color = Alerta) }
        BotonPrincipal("Confirmar solicitud", habilitado = !vm.cargando) {
            fun valorLugar(idx: Int, entrada: String, lat: String, lon: String): Triple<String, Double?, Double?> =
                if (idx >= 0) Triple(lugares[idx].direccion, lugares[idx].lat, lugares[idx].lon)
                else Triple(entrada.trim(), lat.replace(',', '.').toDoubleOrNull(), lon.replace(',', '.').toDoubleOrNull())
            val (ori, a, b) = valorLugar(origenIdx, origen, latOri, lonOri)
            val (des, c, d) = valorLugar(destinoIdx, destino, latDes, lonDes)
            if (ori.isBlank() || des.isBlank() || !coordenadasValidas(a, b, c, d)) {
                errorLocal = "Completa las direcciones y sus ubicaciones correctamente."
            } else if (ori == des && a == c && b == d) {
                errorLocal = "El origen y el destino deben ser diferentes."
            } else {
                errorLocal = null
                vm.crearSolicitud(SolicitudRequest(pasajero.trim(), fecha.trim(), hora.trim(), ori, des,
                    vuelo.trim().ifBlank { null }, a!!, b!!, c!!, d!!)) {
                    Toast.makeText(context, "Solicitud registrada correctamente", Toast.LENGTH_LONG).show()
                    volver()
                }
            }
        }
    }
}

@Composable
fun PanelAdministradorScreen(vm: BelmonteViewModel, detalle: (Long) -> Unit, gestionar: () -> Unit, salir: () -> Unit) {
    var filtro by rememberSaveable { mutableStateOf("TODAS") }
    var fecha by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(Unit) { vm.cargarViajes() }
    Pantalla("Gestión de traslados", vm, salir = salir) {
        Nota("Controla las solicitudes y coordina los viajes corporativos.")
        BotonPrincipal("Gestionar equipo y perfiles") { gestionar() }
        Surface(color = VerdePalido, shape = RoundedCornerShape(16.dp)) {
            Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${vm.viajes.count { it.estado == "PENDIENTE" }}", fontSize = 24.sp, color = VerdeOscuro, fontWeight = FontWeight.Bold)
                    Text("Pendientes", color = Secundario, fontSize = 12.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${vm.viajes.count { it.estado == "EN_CURSO" }}", fontSize = 24.sp, color = VerdeOscuro, fontWeight = FontWeight.Bold)
                    Text("En curso", color = Secundario, fontSize = 12.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${vm.viajes.count { it.estado == "FINALIZADO" }}", fontSize = 24.sp, color = VerdeOscuro, fontWeight = FontWeight.Bold)
                    Text("Finalizados", color = Secundario, fontSize = 12.sp)
                }
            }
        }
        Text("Solicitudes", color = Tinta, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        CampoTexto(fecha, { fecha = it }, "Buscar por fecha (AAAA-MM-DD)")
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            listOf("TODAS", "PENDIENTE", "ASIGNADO", "EN_CURSO", "FINALIZADO").forEach { estado ->
                FilterChip(selected = estado == filtro, onClick = { filtro = estado },
                    label = { Text(estado.replace('_', ' ')) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = VerdePalido, selectedLabelColor = VerdeOscuro))
            }
        }
        OutlinedButton(onClick = { vm.cargarViajes(fecha = fecha.trim().takeIf { it.isNotBlank() }) },
            enabled = !vm.cargando, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
            Text("Aplicar filtro / actualizar", color = VerdeOscuro)
        }
        val mostrados = vm.viajes.filter { filtro == "TODAS" || it.estado == filtro }
        Nota("${mostrados.size} ${if (mostrados.size == 1) "solicitud" else "solicitudes"}")
        if (mostrados.isEmpty() && !vm.cargando && vm.error == null) SinResultados("No hay viajes para mostrar", "Prueba otro estado o actualiza el listado.")
        mostrados.forEach { v ->
            TarjetaViaje(v) {
                Nota(if (v.conductorId != null) "Conductor asignado" else "Sin conductor asignado")
                OutlinedButton(onClick = { detalle(v.id) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                    Text("Ver detalle y gestionar", color = VerdeOscuro)
                }
            }
        }
    }
}

@Composable
fun DetalleAdministradorScreen(vm: BelmonteViewModel, id: Long, volver: () -> Unit) {
    var seleccionado by rememberSaveable(id) { mutableStateOf<Long?>(null) }
    LaunchedEffect(id) { vm.cargarDatosDetalleAdmin(id) }
    val viaje = vm.detalleActual?.takeIf { it.id == id }
    Pantalla("Detalle del traslado", vm, volver = volver) {
        if (viaje == null) {
            if (!vm.cargando && vm.error == null) SinResultados("Traslado no disponible", "Vuelve a las solicitudes y actualiza el listado.")
        } else {
            TarjetaViaje(viaje)
            if (viaje.estado in listOf("PENDIENTE", "ASIGNADO")) {
                Text("Asignación de conductor", color = Tinta, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Nota("Selecciona a la persona que realizará el traslado.")
                if (vm.conductores.isEmpty()) SinResultados("No hay conductores", "Asigna el perfil de conductor desde Gestión de equipo.")
                vm.conductores.forEach { u ->
                    Surface(color = Color.White, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = seleccionado == u.id, onClick = { seleccionado = u.id },
                                colors = RadioButtonDefaults.colors(selectedColor = Verde))
                            Column {
                                Text(u.nombre, color = Tinta, fontWeight = FontWeight.Medium)
                                Text(u.correo, color = Secundario, fontSize = 12.sp)
                            }
                        }
                    }
                }
                BotonPrincipal(if (viaje.conductorId == null) "Asignar conductor" else "Cambiar conductor",
                    habilitado = !vm.cargando && seleccionado != null && seleccionado != viaje.conductorId) {
                    seleccionado?.let { vm.asignar(id, it) }
                }
            } else Nota("Este viaje ya no permite cambios de conductor.")
            Text("Historial del servicio", color = Tinta, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            if (vm.historial.isEmpty()) Nota("Aún no hay movimientos para mostrar.")
            vm.historial.forEach { h ->
                Surface(color = Color.White, shape = RoundedCornerShape(11.dp)) {
                    Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(h.estadoNuevo.replace('_', ' '), color = VerdeOscuro, fontWeight = FontWeight.SemiBold)
                        Nota(h.fechaCambio.replace('T', ' ').take(16))
                    }
                }
            }
        }
    }
}

@Composable
fun GestionEquipoScreen(vm: BelmonteViewModel, volver: () -> Unit) {
    var buscar by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(Unit) { vm.cargarUsuarios() }
    Pantalla("Equipo y perfiles", vm, volver = volver) {
        Nota("Administra los permisos de solicitantes y conductores.")
        CampoTexto(buscar, { buscar = it }, "Buscar por nombre o correo")
        val encontrados = vm.usuarios.filter { buscar.isBlank() || it.nombre.contains(buscar, true) || it.correo.contains(buscar, true) }
        if (encontrados.isEmpty() && !vm.cargando && vm.error == null) SinResultados("Sin coincidencias", "Prueba otro nombre o correo.")
        encontrados.forEach { u ->
            Surface(color = Color.White, shape = RoundedCornerShape(15.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text(u.nombre, color = Tinta, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Nota(u.correo)
                    Text("Perfil: ${u.rol.lowercase().replaceFirstChar { it.uppercase() }}", color = VerdeOscuro)
                    if (u.rol != "ADMINISTRADOR") {
                        val nuevoRol = if (u.rol == "SOLICITANTE") "CONDUCTOR" else "SOLICITANTE"
                        OutlinedButton(onClick = { vm.cambiarRol(u.id, nuevoRol) }, enabled = !vm.cargando,
                            shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Text(if (nuevoRol == "CONDUCTOR") "Habilitar como conductor" else "Cambiar a solicitante", color = VerdeOscuro)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PanelConductorScreen(vm: BelmonteViewModel, detalle: (Long) -> Unit, salir: () -> Unit) {
    var soloHoy by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(soloHoy) { vm.cargarViajes(soloHoy = soloHoy) }
    Pantalla("Mis viajes", vm, salir = salir) {
        Text("Hola, ${vm.sesion?.nombre?.substringBefore(' ') ?: "conductor"}",
            style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, color = VerdeOscuro)
        Nota("Consulta tus asignaciones y gestiona cada servicio.")
        Surface(color = VerdePalido, shape = RoundedCornerShape(13.dp)) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = soloHoy, onCheckedChange = { soloHoy = it },
                    colors = CheckboxDefaults.colors(checkedColor = Verde))
                Text("Mostrar solo los viajes de hoy", color = VerdeOscuro, modifier = Modifier.weight(1f))
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Viajes asignados", color = Tinta, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            TextButton(onClick = { vm.cargarViajes(soloHoy = soloHoy) }, enabled = !vm.cargando) { Text("Actualizar", color = Verde) }
        }
        if (vm.viajes.isEmpty() && !vm.cargando && vm.error == null) SinResultados("No tienes viajes asignados", "Los nuevos servicios aparecerán aquí cuando sean asignados.")
        vm.viajes.forEach { v ->
            TarjetaViaje(v) {
                OutlinedButton(onClick = { detalle(v.id) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                    Text("Ver servicio", color = VerdeOscuro)
                }
            }
        }
    }
}

@Composable
fun DetalleConductorBelmonteScreen(vm: BelmonteViewModel, id: Long, volver: () -> Unit) {
    val context = LocalContext.current
    var codigo by rememberSaveable(id) { mutableStateOf("") }
    LaunchedEffect(id) { vm.cargarDetalleConductor(id) }
    val viaje = vm.detalleActual?.takeIf { it.id == id }
    Pantalla("Servicio #$id", vm, volver = volver) {
        if (viaje == null) {
            if (!vm.cargando && vm.error == null) SinResultados("No encontramos el servicio", "Vuelve al listado e inténtalo nuevamente.")
        } else {
            TarjetaViaje(viaje)
            Text("Indicaciones de ruta", fontSize = 18.sp, color = Tinta, fontWeight = FontWeight.Bold)
            Nota("Abre la navegación hasta el punto de recogida o el destino.")
            OutlinedButton(onClick = { navegarGoogleMaps(context, viaje.latitudOrigen, viaje.longitudOrigen) },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                enabled = viaje.latitudOrigen != null && viaje.longitudOrigen != null) {
                Text("Cómo llegar al origen", color = VerdeOscuro)
            }
            OutlinedButton(onClick = { navegarGoogleMaps(context, viaje.latitudDestino, viaje.longitudDestino) },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                enabled = viaje.latitudDestino != null && viaje.longitudDestino != null) {
                Text("Cómo llegar al destino", color = VerdeOscuro)
            }
            HorizontalDivider(color = Borde)
            when (viaje.estado) {
                "ASIGNADO" -> {
                    Text("Iniciar servicio", fontWeight = FontWeight.Bold, color = Tinta, fontSize = 18.sp)
                    Nota("Confirma el inicio cuando estés listo para realizar el traslado.")
                    BotonPrincipal("Iniciar traslado", habilitado = !vm.cargando) { vm.iniciarTraslado(id) }
                }
                "EN_CURSO" -> {
                    Text("Finalizar servicio", fontWeight = FontWeight.Bold, color = Tinta, fontSize = 18.sp)
                    Nota("Solicita al pasajero su pase para confirmar la finalización.")
                    BotonEscanearQr(onCodigoLeido = { codigo = it }, habilitado = !vm.cargando)
                    CampoTexto(codigo, { codigo = it }, "Código del pasajero")
                    BotonPrincipal("Confirmar finalización", habilitado = !vm.cargando && codigo.isNotBlank()) {
                        vm.validarYFinalizar(id, codigo)
                    }
                }
                "FINALIZADO" -> {
                    Surface(color = VerdePalido, shape = RoundedCornerShape(14.dp)) {
                        Text("Servicio finalizado correctamente.", color = VerdeOscuro,
                            modifier = Modifier.fillMaxWidth().padding(16.dp), fontWeight = FontWeight.SemiBold)
                    }
                }
                else -> Nota("Este servicio estará disponible cuando se asigne un conductor.")
            }
        }
    }
}
