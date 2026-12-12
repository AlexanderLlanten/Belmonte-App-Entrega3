package cl.belmonte.qr.controller;

import cl.belmonte.qr.dto.*;
import cl.belmonte.qr.service.QrService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/qr")
public class QrController {
  private final QrService service;

  public QrController(QrService service) {
    this.service = service;
  }

  @PostMapping("/validaciones")
  @PreAuthorize("hasRole('CONDUCTOR')")
  public ResponseEntity<ValidacionQrResponse> validar(@Valid @RequestBody ValidarQrRequest r, JwtAuthenticationToken a,
      @RequestHeader(HttpHeaders.AUTHORIZATION) String bearer) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(service.validar(Long.valueOf(a.getToken().getSubject()), r, bearer));
  }

  @GetMapping("/validaciones/viaje/{id}")
  @PreAuthorize("hasAnyRole('CONDUCTOR','ADMINISTRADOR')")
  public EstadoValidacionResponse estado(@PathVariable Long id, JwtAuthenticationToken a) {
    return service.estado(id, Long.valueOf(a.getToken().getSubject()),
        a.getAuthorities().stream().anyMatch(x -> x.getAuthority().equals("ROLE_ADMINISTRADOR")));
  }

  @GetMapping("/mis-validaciones/total")
  @PreAuthorize("hasRole('CONDUCTOR')")
  public java.util.Map<String, Long> total(JwtAuthenticationToken a) {
    return java.util.Map.of("total", service.total(Long.valueOf(a.getToken().getSubject())));
  }
}
