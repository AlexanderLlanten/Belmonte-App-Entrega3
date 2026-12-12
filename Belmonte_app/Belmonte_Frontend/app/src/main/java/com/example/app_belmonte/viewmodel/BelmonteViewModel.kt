package com.example.app_belmonte.viewmodel

import android.app.Application
import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.app_belmonte.data.model.*
import com.example.app_belmonte.data.remote.RetrofitClient
import com.example.app_belmonte.data.repository.BelmonteApiRepository
import com.example.app_belmonte.database.AppDataBase
import com.example.app_belmonte.model.SesionRemota
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

/** Gestiona el estado de las pantallas conectadas. El servidor conserva los viajes y roles. */
class BelmonteViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = BelmonteApiRepository()
    private val sesionDao = AppDataBase.getDatabase(application).sesionRemotaDao()

    var sesion by mutableStateOf<SesionRemota?>(null)
        private set
    var restaurando by mutableStateOf(true)
        private set
    var cargando by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var mensaje by mutableStateOf<String?>(null)
        private set
    var viajes by mutableStateOf<List<SolicitudDto>>(emptyList())
        private set
    var detalleActual by mutableStateOf<SolicitudDto?>(null)
        private set
    var usuarios by mutableStateOf<List<UsuarioDto>>(emptyList())
        private set
    var conductores by mutableStateOf<List<UsuarioDto>>(emptyList())
        private set
    var qrPorViaje by mutableStateOf<Map<Long, String>>(emptyMap())
        private set
    var historial by mutableStateOf<List<HistorialDto>>(emptyList())
        private set
    var asignaciones by mutableStateOf<List<AsignacionDto>>(emptyList())
        private set

    init {
        viewModelScope.launch {
            try {
                val anterior = sesionDao.obtener()
                if (anterior != null) {
                    RetrofitClient.actualizarToken(anterior.token)
                    val actual = repository.usuario(anterior.usuarioId)
                    if (actual.rol == anterior.rol) sesion = anterior else limpiarSesion()
                }
            } catch (_: Exception) {
                limpiarSesion()
            } finally {
                restaurando = false
            }
        }
    }

    private suspend fun limpiarSesion() {
        RetrofitClient.actualizarToken(null)
        sesionDao.cerrar()
        sesion = null
        viajes = emptyList()
        detalleActual = null
        usuarios = emptyList()
        conductores = emptyList()
        qrPorViaje = emptyMap()
        historial = emptyList()
        asignaciones = emptyList()
        error = null
        mensaje = null
    }

    private fun detalleServidor(e: HttpException): String? = try {
        val raw = e.response()?.errorBody()?.string()
        if (raw.isNullOrBlank()) null else {
            val json = JSONObject(raw)
            json.optString("error").takeIf { it.isNotBlank() }
                ?: json.optString("message").takeIf { it.isNotBlank() }
        }
    } catch (_: Exception) { null }

    private fun textoError(t: Throwable, accion: String): String = when (t) {
        is HttpException -> {
            val delServidor = detalleServidor(t)
            when (t.code()) {
                400 -> when (accion) {
                    "validar" -> "El código no corresponde a este traslado o el viaje no está disponible."
                    "registro" -> "Revisa los datos ingresados e inténtalo nuevamente."
                    else -> delServidor ?: "Revisa los datos e inténtalo nuevamente."
                }
                401 -> if (accion == "login") "Correo o contraseña incorrectos." else "Tu sesión ha expirado. Vuelve a iniciar sesión."
                403 -> "No tienes permisos para realizar esta acción."
                404 -> "No encontramos la información solicitada. Actualiza e inténtalo nuevamente."
                409 -> when (accion) {
                    "registro" -> "Este correo ya está registrado. Inicia sesión o utiliza otro correo."
                    "asignar" -> delServidor?.takeUnless { it.contains("restriccion", true) }
                        ?: "Este traslado ya tiene esa asignación o su estado no permite cambiarla."
                    "iniciar" -> "El traslado ya fue iniciado o todavía no ha sido asignado."
                    "finalizar" -> "El traslado no está en curso o todavía falta validar el código del pasajero."
                    "rol" -> delServidor ?: "No se puede cambiar el rol mientras existan operaciones pendientes."
                    else -> delServidor ?: "La operación no puede realizarse en el estado actual."
                }
                in 500..599 -> "El servicio presenta dificultades. Inténtalo nuevamente en unos minutos."
                else -> delServidor ?: "No pudimos completar la operación. Inténtalo nuevamente."
            }
        }
        is IOException -> "No pudimos conectar con el servicio. Revisa tu conexión e inténtalo nuevamente."
        else -> "Ocurrió un problema inesperado. Inténtalo nuevamente."
    }

    private fun ejecutar(accion: String, exito: () -> Unit = {}, bloque: suspend () -> Unit) {
        if (cargando) return
        cargando = true
        error = null
        mensaje = null
        viewModelScope.launch {
            var correcto = false
            try {
                bloque()
                correcto = true
            } catch (e: Exception) {
                error = textoError(e, accion)
            } finally {
                cargando = false
            }
            if (correcto) exito()
        }
    }

    fun limpiarAvisos() { error = null; mensaje = null }
    fun limpiarError() { error = null }

    fun iniciarSesion(correo: String, password: String, exito: () -> Unit) {
        if (!Patterns.EMAIL_ADDRESS.matcher(correo.trim()).matches() || password.isBlank()) {
            error = "Ingresa un correo válido y tu contraseña."
            return
        }
        ejecutar("login", exito) {
            val respuesta = repository.login(correo.trim().lowercase(Locale.ROOT), password)
            RetrofitClient.actualizarToken(respuesta.token)
            val nueva = SesionRemota(
                token = respuesta.token,
                usuarioId = respuesta.usuario.id,
                nombre = respuesta.usuario.nombre,
                correo = respuesta.usuario.correo,
                rol = respuesta.usuario.rol
            )
            try {
                sesionDao.guardar(nueva)
                sesion = nueva
            } catch (e: Exception) {
                RetrofitClient.actualizarToken(null)
                throw e
            }
        }
    }

    fun crearCuenta(nombre: String, correo: String, password: String, exito: () -> Unit) {
        if (nombre.trim().length < 2) { error = "Ingresa tu nombre completo."; return }
        if (!Patterns.EMAIL_ADDRESS.matcher(correo.trim()).matches()) { error = "Ingresa un correo electrónico válido."; return }
        if (password.length < 8) { error = "La contraseña debe tener al menos 8 caracteres."; return }
        ejecutar("registro", exito) {
            repository.registro(nombre.trim(), correo.trim().lowercase(Locale.ROOT), password)
            mensaje = "Cuenta creada correctamente. Ya puedes iniciar sesión."
        }
    }

    fun cerrarSesion(exito: () -> Unit) {
        viewModelScope.launch {
            try { limpiarSesion() } finally { exito() }
        }
    }

    fun cargarViajes(soloHoy: Boolean = false, fecha: String? = null, pendientes: Boolean = false) {
        ejecutar("consultar") {
            viajes = if (soloHoy) repository.viajesHoy()
                else repository.traslados(fecha = fecha?.takeIf { it.isNotBlank() }, pendientes = pendientes)
            if (sesion?.rol == "SOLICITANTE") {
                val codigos = mutableMapOf<Long, String>()
                viajes.filter { it.estado in listOf("ASIGNADO", "EN_CURSO") }.forEach { viaje ->
                    try { codigos[viaje.id] = repository.codigoQr(viaje.id).codigo } catch (_: Exception) { }
                }
                qrPorViaje = codigos
            }
        }
    }

    fun cargarDatosDetalleAdmin(solicitudId: Long) {
        detalleActual = null
        historial = emptyList()
        asignaciones = emptyList()
        ejecutar("consultar") {
            detalleActual = repository.detalle(solicitudId)
            conductores = repository.conductores()
            historial = repository.historial(solicitudId)
            asignaciones = repository.asignaciones(solicitudId)
        }
    }

    fun cargarDetalleConductor(solicitudId: Long) {
        detalleActual = null
        ejecutar("consultar") { detalleActual = repository.detalle(solicitudId) }
    }

    fun cargarUsuarios() {
        ejecutar("consultar") {
            usuarios = repository.usuarios()
            conductores = repository.conductores()
        }
    }

    fun crearSolicitud(request: SolicitudRequest, exito: () -> Unit) {
        if (sesion?.rol != "SOLICITANTE") { error = "No tienes permisos para solicitar traslados."; return }
        if (listOf(request.pasajero, request.fecha, request.hora, request.origen, request.destino).any { it.isBlank() }) {
            error = "Completa todos los campos obligatorios."; return
        }
        try { LocalDate.parse(request.fecha, DateTimeFormatter.ISO_LOCAL_DATE) }
        catch (_: DateTimeParseException) { error = "Selecciona una fecha válida."; return }
        if (!Regex("([01]\\d|2[0-3]):[0-5]\\d").matches(request.hora)) {
            error = "Ingresa una hora válida, por ejemplo 09:30."; return
        }
        ejecutar("crear", exito) {
            repository.crear(request)
            mensaje = "Solicitud registrada. Te avisaremos cuando tenga un conductor asignado."
        }
    }

    fun asignar(solicitudId: Long, conductorId: Long) {
        if (sesion?.rol != "ADMINISTRADOR") { error = "No tienes permisos para asignar viajes."; return }
        ejecutar("asignar") {
            detalleActual = repository.asignar(solicitudId, conductorId)
            historial = repository.historial(solicitudId)
            asignaciones = repository.asignaciones(solicitudId)
            mensaje = "Conductor asignado correctamente."
        }
    }

    fun cambiarRol(usuarioId: Long, nuevoRol: String) {
        if (sesion?.rol != "ADMINISTRADOR" || nuevoRol !in listOf("SOLICITANTE", "CONDUCTOR")) {
            error = "No puedes realizar este cambio de rol."; return
        }
        ejecutar("rol") {
            repository.cambiarRol(usuarioId, nuevoRol)
            usuarios = repository.usuarios()
            conductores = repository.conductores()
            mensaje = "Perfil actualizado correctamente."
        }
    }

    fun iniciarTraslado(id: Long) {
        if (sesion?.rol != "CONDUCTOR") { error = "No tienes permisos para iniciar viajes."; return }
        ejecutar("iniciar") {
            detalleActual = repository.iniciar(id)
            viajes = repository.traslados()
            mensaje = "El traslado está en curso."
        }
    }

    fun validarYFinalizar(id: Long, codigo: String) {
        if (sesion?.rol != "CONDUCTOR") { error = "No tienes permisos para finalizar viajes."; return }
        if (codigo.isBlank()) { error = "Escanea o introduce el código del pasajero."; return }
        ejecutar("validar") {
            repository.validarQr(id, codigo.trim())
            try {
                detalleActual = repository.finalizar(id)
            } catch (e: Exception) {
                throw e
            }
            viajes = repository.traslados()
            mensaje = "Traslado finalizado correctamente."
        }
    }
}
