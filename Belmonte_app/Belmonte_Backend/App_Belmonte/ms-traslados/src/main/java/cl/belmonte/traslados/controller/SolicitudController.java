package cl.belmonte.traslados.controller;

import cl.belmonte.traslados.dto.*;
import cl.belmonte.traslados.service.SolicitudService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/traslados")
public class SolicitudController {
  private final SolicitudService service;

  public SolicitudController(SolicitudService service) {
    this.service = service;
  }

  private static Long user(JwtAuthenticationToken a) {
    return Long.valueOf(a.getToken().getSubject());
  }

  private static String rol(JwtAuthenticationToken a) {
    return a.getAuthorities().stream().map(x -> x.getAuthority().replace("ROLE_", "")).findFirst().orElse("");
  }

  private static boolean admin(JwtAuthenticationToken a) {
    return "ADMINISTRADOR".equals(rol(a));
  }

  @PostMapping
  @PreAuthorize("hasAnyRole('SOLICITANTE','ADMINISTRADOR')")
  public ResponseEntity<SolicitudResponse> crear(@Valid @RequestBody SolicitudRequest r, JwtAuthenticationToken a) {
    return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(user(a), r));
  }

  @GetMapping
  public List<SolicitudResponse> listar(@RequestParam(required = false) LocalDate fecha,
      @RequestParam(defaultValue = "false") boolean pendientes, JwtAuthenticationToken a) {
    if (pendientes && !admin(a))
      throw new org.springframework.web.server.ResponseStatusException(HttpStatus.FORBIDDEN, "Solo administrador");
    return service.listar(user(a), rol(a), fecha, pendientes);
  }

  @GetMapping("/mios")
  public List<SolicitudResponse> mios(@RequestParam(required = false) LocalDate fecha, JwtAuthenticationToken a) {
    return service.listar(user(a), rol(a), fecha, false);
  }

  @GetMapping("/{id}")
  public SolicitudResponse detalle(@PathVariable Long id, JwtAuthenticationToken a) {
    return service.detalle(id, user(a), admin(a));
  }

  @PutMapping("/{id}/asignacion")
  @PreAuthorize("hasRole('ADMINISTRADOR')")
  public SolicitudResponse asignar(@PathVariable Long id, @Valid @RequestBody AsignacionRequest r,
      JwtAuthenticationToken a, @RequestHeader(HttpHeaders.AUTHORIZATION) String bearer) {
    return service.asignar(id, r.conductorId(), user(a), bearer);
  }

  @PostMapping("/{id}/iniciar")
  @PreAuthorize("hasRole('CONDUCTOR')")
  public SolicitudResponse iniciar(@PathVariable Long id, JwtAuthenticationToken a) {
    return service.iniciar(id, user(a));
  }

  @PostMapping("/{id}/finalizar")
  @PreAuthorize("hasRole('CONDUCTOR')")
  public SolicitudResponse finalizar(@PathVariable Long id, JwtAuthenticationToken a,
      @RequestHeader(HttpHeaders.AUTHORIZATION) String bearer) {
    return service.finalizar(id, user(a), bearer);
  }

  @GetMapping("/{id}/codigo-qr")
  @PreAuthorize("hasAnyRole('SOLICITANTE','ADMINISTRADOR')")
  public CodigoQrResponse codigo(@PathVariable Long id, JwtAuthenticationToken a) {
    return service.codigo(id, user(a), admin(a));
  }

  @PostMapping("/{id}/verificar-qr")
  @PreAuthorize("hasRole('CONDUCTOR')")
  public java.util.Map<String, Boolean> verificar(@PathVariable Long id, @Valid @RequestBody ValidarCodigoRequest r,
      JwtAuthenticationToken a) {
    return java.util.Map.of("valido", service.validarCodigo(id, user(a), r.codigo()));
  }

  @GetMapping("/{id}/asignaciones")
  public List<AsignacionResponse> asignaciones(@PathVariable Long id, JwtAuthenticationToken a) {
    return service.asignaciones(id, user(a), admin(a));
  }

  @GetMapping("/{id}/historial")
  public List<HistorialResponse> historial(@PathVariable Long id, JwtAuthenticationToken a) {
    return service.historial(id, user(a), admin(a));
  }
}
