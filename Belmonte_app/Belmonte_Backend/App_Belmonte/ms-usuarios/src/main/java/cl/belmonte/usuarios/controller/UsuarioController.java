package cl.belmonte.usuarios.controller;

import cl.belmonte.usuarios.dto.*;
import cl.belmonte.usuarios.model.Rol;
import cl.belmonte.usuarios.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

   private final UsuarioService usuarios;

   public UsuarioController(UsuarioService usuarios) {
      this.usuarios = usuarios;
   }

   @GetMapping
   @PreAuthorize("hasRole('ADMINISTRADOR')")
   public List<UsuarioResponse> listar() {
      return usuarios.listar();
   }

   @GetMapping("/conductores")
   @PreAuthorize("hasRole('ADMINISTRADOR')")
   public List<UsuarioResponse> conductores() {
      return usuarios.conductores();
   }

   @GetMapping("/{id}")
   public UsuarioResponse detalle(@PathVariable Long id, JwtAuthenticationToken a) {
      if (!a.getAuthorities().stream().anyMatch(x -> x.getAuthority().equals("ROLE_ADMINISTRADOR")) &&
            !a.getToken().getSubject().equals(id.toString()))
         throw new org.springframework.web.server.ResponseStatusException(HttpStatus.FORBIDDEN, "Usuario ajeno");
      return UsuarioResponse.of(usuarios.obtener(id));
   }

   @PostMapping
   @PreAuthorize("hasRole('ADMINISTRADOR')")
   public ResponseEntity<UsuarioResponse> crear(@Valid @RequestBody CrearUsuarioRequest dto) {
      return ResponseEntity.status(HttpStatus.CREATED)
            .body(usuarios.crear(dto.nombre(), dto.correo(), dto.password(), dto.rol()));
   }

   @PatchMapping("/{id}/rol")
   @PreAuthorize("hasRole('ADMINISTRADOR')")
   public UsuarioResponse cambiarRol(@PathVariable Long id, @Valid @RequestBody CambioRolRequest dto) {
      return usuarios.cambiarRol(id, dto.rol());
   }
}
