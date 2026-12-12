package cl.belmonte.traslados.service;

import cl.belmonte.traslados.client.*;
import cl.belmonte.traslados.dao.TrasladoDao;
import cl.belmonte.traslados.dto.*;
import cl.belmonte.traslados.model.*;
import cl.belmonte.traslados.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.*;

@Service
public class SolicitudService {
  private final SolicitudRepository solicitudes;
  private final AsignacionRepository asignaciones;
  private final HistorialEstadoRepository historial;
  private final TrasladoDao dao;
  private final UsuarioClient usuarioClient;
  private final QrClient qrClient;
  private static final SecureRandom RANDOM = new SecureRandom();

  public SolicitudService(SolicitudRepository solicitudes, AsignacionRepository asignaciones,
      HistorialEstadoRepository historial,
      TrasladoDao dao, UsuarioClient usuarioClient, QrClient qrClient) {
    this.solicitudes = solicitudes;
    this.asignaciones = asignaciones;
    this.historial = historial;
    this.dao = dao;
    this.usuarioClient = usuarioClient;
    this.qrClient = qrClient;
  }

  private String nuevoCodigo() {
    byte[] bytes = new byte[24];
    RANDOM.nextBytes(bytes);
    return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
  }

  @Transactional
  public SolicitudResponse crear(Long user, SolicitudRequest d) {
    SolicitudTraslado s = solicitudes.save(new SolicitudTraslado(user, d.pasajero().trim(), d.fecha(), d.hora(),
        d.origen().trim(), d.destino().trim(), d.numeroVuelo(), nuevoCodigo(), d.latitudOrigen(), d.longitudOrigen(),
        d.latitudDestino(), d.longitudDestino()));
    historial.save(new HistorialEstado(s, null, EstadoViaje.PENDIENTE, user));
    return SolicitudResponse.of(s);
  }

  @Transactional(readOnly = true)
  public SolicitudTraslado obtener(Long id) {
    return solicitudes.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Traslado no encontrado"));
  }

  public void exigirAcceso(SolicitudTraslado s, Long user, boolean admin) {
    if (!admin && !user.equals(s.getSolicitanteId()) && !user.equals(s.getConductorId()))
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Traslado ajeno");
  }

  @Transactional(readOnly = true)
  public SolicitudResponse detalle(Long id, Long user, boolean admin) {
    SolicitudTraslado s = obtener(id);
    exigirAcceso(s, user, admin);
    return SolicitudResponse.of(s);
  }

  @Transactional(readOnly = true)
  public List<SolicitudResponse> listar(Long user, String rol, LocalDate fecha, boolean pendientes) {
    List<SolicitudTraslado> r;
    if ("ADMINISTRADOR".equals(rol))
      r = pendientes ? dao.pendientes()
          : (fecha == null ? solicitudes.findAllByOrderByFechaDescHoraDesc()
              : solicitudes.findByFechaOrderByHoraAsc(fecha));
    else if ("CONDUCTOR".equals(rol))
      r = fecha == null ? solicitudes.findByConductorIdOrderByFechaDescHoraDesc(user)
          : solicitudes.findByConductorIdAndFechaOrderByHoraAsc(user, fecha);
    else
      r = solicitudes.findBySolicitanteIdOrderByFechaDescHoraDesc(user).stream()
          .filter(s -> fecha == null || fecha.equals(s.getFecha())).toList();
    return r.stream().map(SolicitudResponse::of).toList();
  }

  @Transactional
  public SolicitudResponse asignar(Long solicitudId, Long conductorId, Long administrador, String bearer) {
    usuarioClient.verificarConductor(conductorId, bearer);
    SolicitudTraslado s = obtener(solicitudId);
    if (s.getEstado() != EstadoViaje.PENDIENTE && s.getEstado() != EstadoViaje.ASIGNADO)
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Solo puede asignarse un traslado pendiente o asignado");
    if (conductorId.equals(s.getConductorId()))
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya tiene ese conductor");
    asignaciones.findFirstBySolicitudIdAndFechaFinIsNullOrderByIdDesc(solicitudId).ifPresent(a -> {
      a.cerrar();
      asignaciones.save(a);
    });
    EstadoViaje anterior = s.getEstado();
    s.setConductorId(conductorId);
    s.setEstado(EstadoViaje.ASIGNADO);
    asignaciones.save(new AsignacionViaje(s, conductorId, administrador));
    if (anterior != EstadoViaje.ASIGNADO)
      historial.save(new HistorialEstado(s, anterior, EstadoViaje.ASIGNADO, administrador));
    return SolicitudResponse.of(s);
  }

  @Transactional
  public SolicitudResponse iniciar(Long id, Long conductor) {
    SolicitudTraslado s = obtener(id);
    if (!conductor.equals(s.getConductorId()))
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No es el conductor asignado");
    if (s.getEstado() != EstadoViaje.ASIGNADO)
      throw new ResponseStatusException(HttpStatus.CONFLICT, "El viaje debe estar ASIGNADO");
    s.setEstado(EstadoViaje.EN_CURSO);
    historial.save(new HistorialEstado(s, EstadoViaje.ASIGNADO, EstadoViaje.EN_CURSO, conductor));
    return SolicitudResponse.of(s);
  }

  @Transactional
  public SolicitudResponse finalizar(Long id, Long conductor, String bearer) {
    SolicitudTraslado s = obtener(id);
    if (!conductor.equals(s.getConductorId()))
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No es el conductor asignado");
    if (s.getEstado() != EstadoViaje.EN_CURSO)
      throw new ResponseStatusException(HttpStatus.CONFLICT, "El viaje debe estar EN_CURSO");
    if (!qrClient.estaValidado(id, conductor, bearer))
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Debe validar el QR antes de finalizar");
    s.setEstado(EstadoViaje.FINALIZADO);
    historial.save(new HistorialEstado(s, EstadoViaje.EN_CURSO, EstadoViaje.FINALIZADO, conductor));
    return SolicitudResponse.of(s);
  }

  @Transactional(readOnly = true)
  public CodigoQrResponse codigo(Long id, Long user, boolean admin) {
    SolicitudTraslado s = obtener(id);
    if (!admin && !user.equals(s.getSolicitanteId()))
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo solicitante o administrador puede ver el QR");
    return new CodigoQrResponse(id, s.getCodigoQr());
  }

  @Transactional(readOnly = true)
  public boolean validarCodigo(Long id, Long conductor, String codigo) {
    SolicitudTraslado s = obtener(id);
    return conductor.equals(s.getConductorId()) && s.getEstado() == EstadoViaje.EN_CURSO
        && java.security.MessageDigest.isEqual(s.getCodigoQr().getBytes(java.nio.charset.StandardCharsets.UTF_8),
            codigo.getBytes(java.nio.charset.StandardCharsets.UTF_8));
  }

  @Transactional(readOnly = true)
  public List<AsignacionResponse> asignaciones(Long id, Long user, boolean admin) {
    exigirAcceso(obtener(id), user, admin);
    return asignaciones.findBySolicitudIdOrderByIdDesc(id).stream().map(AsignacionResponse::of).toList();
  }

  @Transactional(readOnly = true)
  public List<HistorialResponse> historial(Long id, Long user, boolean admin) {
    exigirAcceso(obtener(id), user, admin);
    return historial.findBySolicitudIdOrderByIdDesc(id).stream().map(HistorialResponse::of).toList();
  }
}
