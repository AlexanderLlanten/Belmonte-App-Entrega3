package cl.belmonte.traslados.controller;

import cl.belmonte.traslados.dto.SolicitudResponse;
import cl.belmonte.traslados.service.SolicitudService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/viajes")
public class ViajeController {
    private final SolicitudService service;

    public ViajeController(SolicitudService service) {
        this.service = service;
    }

    @GetMapping("/hoy")
    @PreAuthorize("hasRole('CONDUCTOR')")
    public List<SolicitudResponse> hoy(JwtAuthenticationToken a) {
        return service.listar(Long.valueOf(a.getToken().getSubject()), "CONDUCTOR", LocalDate.now(), false);
    }
}
